package escolarr;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class WebServer {

    private final SistemaEscolar sistema;
    private final PersistenciaDatos persistencia;
    private final String host;

    private final Map<String, Long> sesiones = new ConcurrentHashMap<>();
    private final Map<String, String> rolesSesion = new ConcurrentHashMap<>();

    private static final String USUARIO = "admin";
    private static final String CLAVE = "admin123";

    private static final long TTL =
            2L * 60 * 60 * 1000;

    public WebServer(SistemaEscolar sistema,
                     PersistenciaDatos persistencia,
                     String host) {

        this.sistema = sistema;
        this.persistencia = persistencia;
        this.host = host;
    }

    public void iniciar(int puerto) throws IOException {

        HttpServer servidor = HttpServer.create(
                new InetSocketAddress(puerto), 0);

        servidor.createContext("/", this::procesar);

        servidor.setExecutor(
                Executors.newCachedThreadPool());

        servidor.start();

        System.out.println(
                "Sistema Escolar iniciado en http://localhost:" + puerto);
    }

    private void procesar(HttpExchange ex) throws IOException {

        try {

            String ruta = ex.getRequestURI().getPath();
            String metodo = ex.getRequestMethod();

            Map<String, String> datos = new HashMap<>();

            if ("POST".equals(metodo)) {
                datos = leerFormulario(ex);
            }

            String token = obtenerCookie(ex, "ESCOLAR");

            boolean autenticado = false;

            if (token != null && sesiones.containsKey(token)) {

                long tiempo = sesiones.get(token);

                if (System.currentTimeMillis() - tiempo < TTL) {
                    sesiones.put(token, System.currentTimeMillis());
                    autenticado = true;
                } else {
                    sesiones.remove(token);
                }
            }

            // LOGIN
            if (ruta.equals("/login") && metodo.equals("POST")) {

                String usuario = datos.get("usuario");
                String clave = datos.get("clave");

                String rol = validarAcceso(usuario, clave);
                if (rol != null) {
                    String nuevoToken = UUID.randomUUID().toString();
                    sesiones.put(nuevoToken, System.currentTimeMillis());
                    rolesSesion.put(nuevoToken, rol);

                    ex.getResponseHeaders().add(
                            "Set-Cookie",
                            "ESCOLAR=" + nuevoToken
                            + "; Path=/; HttpOnly; SameSite=Lax");

                    redirigir(ex, "/panel");
                    return;
                }

                enviar(ex, 401,
                        login("Usuario o contraseña incorrectos"));
                return;
            }

            // CERRAR SESIÓN
            if (ruta.equals("/salir")) {

                if (token != null) {
                    sesiones.remove(token);
                    rolesSesion.remove(token);
                }

                ex.getResponseHeaders().add(
                        "Set-Cookie",
                        "ESCOLAR=; Path=/; Max-Age=0; HttpOnly");

                redirigir(ex, "/");
                return;
            }

            // PROTEGER EL SISTEMA
            if (!autenticado) {
                enviar(ex, 200, login(""));
                return;
            }

            String rolActual = token == null ? "" : rolesSesion.getOrDefault(token, "ADMIN");
            if ((ruta.equals("/agregar-alumno") || ruta.equals("/eliminar-alumno")) && !"ADMIN".equals(rolActual)) {
                enviar(ex, 403, paginaSimple("Acceso denegado", "Solo el administrador puede modificar los registros."));
                return;
            }

            // AGREGAR DOCENTE
            if (ruta.equals("/agregar-docente") && metodo.equals("POST")) {
                if (!"ADMIN".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Solo administrador.")); return; }
                try {
                    String codigo = datos.get("codigo");
                    Docente d = new Docente(codigo, datos.get("nombre"), datos.get("dni"), Integer.parseInt(datos.get("edad")), datos.get("especialidad"));
                    if (sistema.getDocentes().buscar(codigo) != null) throw new IllegalArgumentException("El código ya existe");
                    sistema.getDocentes().guardar(d); guardarDatos(); redirigir(ex,"/panel"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al registrar docente",e.getMessage())); return; }
            }

            // AGREGAR CURSO
            if (ruta.equals("/agregar-curso") && metodo.equals("POST")) {
                if (!"ADMIN".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Solo administrador.")); return; }
                try {
                    Docente d = sistema.getDocentes().buscar(datos.get("docente"));
                    Curso c = new Curso(datos.get("codigo"), datos.get("nombre"), Integer.parseInt(datos.get("horas")), d);
                    if (sistema.getCursos().buscar(c.getCodigo()) != null) throw new IllegalArgumentException("El código ya existe");
                    sistema.getCursos().guardar(c); guardarDatos(); redirigir(ex,"/panel"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al registrar curso",e.getMessage())); return; }
            }

            // MATRICULAR ALUMNO EN CURSO
            if (ruta.equals("/agregar-matricula") && metodo.equals("POST")) {
                if (!"ADMIN".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Solo administrador.")); return; }
                try {
                    Alumno a = sistema.buscarAlumno(datos.get("alumno"));
                    Curso c = sistema.getCursos().buscar(datos.get("curso"));
                    Matricula m = new Matricula(datos.get("codigo"), a, c, Integer.parseInt(datos.get("anio")));
                    if (sistema.getMatriculas().buscar(m.getCodigo()) != null) throw new IllegalArgumentException("El código ya existe");
                    sistema.getMatriculas().guardar(m); a.agregarMatricula(m); c.agregarMatricula(m); guardarDatos(); redirigir(ex,"/panel"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al matricular",e.getMessage())); return; }
            }

            // REGISTRAR NOTA (DOCENTE)
            if (ruta.equals("/registrar-nota") && metodo.equals("POST")) {
                if (!"DOCENTE".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Función exclusiva del docente.")); return; }
                try {
                    Matricula m = sistema.getMatriculas().buscar(datos.get("matricula"));
                    if (m == null) throw new IllegalArgumentException("Matrícula no encontrada");
                    m.agregarNota(new Nota(Double.parseDouble(datos.get("valor")), datos.get("periodo"), datos.get("tipo")));
                    guardarDatos(); redirigir(ex,"/panel#notas"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al registrar nota",e.getMessage())); return; }
            }

            // REGISTRAR ASISTENCIA (DOCENTE)
            if (ruta.equals("/registrar-asistencia") && metodo.equals("POST")) {
                if (!"DOCENTE".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Función exclusiva del docente.")); return; }
                try {
                    Matricula m = sistema.getMatriculas().buscar(datos.get("matricula"));
                    if (m == null) throw new IllegalArgumentException("Matrícula no encontrada");
                    m.agregarAsistencia(new Asistencia(java.time.LocalDate.parse(datos.get("fecha")), datos.get("estado")));
                    guardarDatos(); redirigir(ex,"/panel#asistencia"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al registrar asistencia",e.getMessage())); return; }
            }

            // CREAR PENSION (ADMIN)
            if (ruta.equals("/agregar-pension") && metodo.equals("POST")) {
                if (!"ADMIN".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Solo administrador.")); return; }
                try {
                    Alumno a = sistema.buscarAlumno(datos.get("alumno"));
                    Pension p = new Pension(datos.get("codigo"), a, datos.get("concepto"), Double.parseDouble(datos.get("monto")), java.time.LocalDate.parse(datos.get("vencimiento")));
                    if (sistema.getPensiones().buscar(p.getCodigo()) != null) throw new IllegalArgumentException("El código ya existe");
                    sistema.getPensiones().guardar(p); guardarDatos(); redirigir(ex,"/panel#pensiones"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al crear pensión",e.getMessage())); return; }
            }

            // REGISTRAR PAGO (ADMIN)
            if (ruta.equals("/registrar-pago") && metodo.equals("POST")) {
                if (!"ADMIN".equals(rolActual)) { enviar(ex,403,paginaSimple("Acceso denegado","Solo administrador.")); return; }
                try {
                    Pension p = sistema.getPensiones().buscar(datos.get("pension"));
                    if (p == null) throw new IllegalArgumentException("Pensión no encontrada");
                    p.agregarPago(new Pago("PAG" + System.currentTimeMillis(), Double.parseDouble(datos.get("monto")), TipoPago.valueOf(datos.get("metodo"))));
                    guardarDatos(); redirigir(ex,"/panel#pensiones"); return;
                } catch (Exception e) { enviar(ex,400,paginaSimple("Error al registrar pago",e.getMessage())); return; }
            }

            // AGREGAR ALUMNO
            if (ruta.equals("/agregar-alumno")
                    && metodo.equals("POST")) {

                try {

                    String nombre = datos.get("nombre");
                    String dni = datos.get("dni");
                    int edad = Integer.parseInt(datos.get("edad"));
                    String grado = datos.get("grado");
                    String seccion = datos.get("seccion");

                    if (nombre == null || nombre.isBlank()
                            || dni == null || dni.isBlank()
                            || grado == null || grado.isBlank()
                            || seccion == null || seccion.isBlank()) {

                        throw new IllegalArgumentException(
                                "Completa todos los campos");
                    }

                    if (edad < 3 || edad > 100) {
                        throw new IllegalArgumentException(
                                "Edad no válida");
                    }

                    if (sistema.buscarAlumno(dni) != null) {
                        throw new IllegalArgumentException(
                                "El DNI ya está registrado");
                    }

                    Alumno alumno = new Alumno(
                            dni, nombre, dni,
                            edad, grado, seccion);

                    sistema.getAlumnos().guardar(alumno);

                    guardarDatos();

                    redirigir(ex, "/panel?mensaje=agregado");
                    return;

                } catch (Exception e) {

                    enviar(ex, 400,
                            panel("Error: " + e.getMessage()));
                    return;
                }
            }

            // ELIMINAR ALUMNO
            if (ruta.equals("/eliminar-alumno")
                    && metodo.equals("POST")) {

                String codigo = datos.get("codigo");

                if (codigo != null) {
                    sistema.getAlumnos().eliminar(codigo);
                    guardarDatos();
                }

                redirigir(ex, "/panel?mensaje=eliminado");
                return;
            }

            // PANEL PRINCIPAL
            if (ruta.equals("/") || ruta.equals("/panel")) {

                String mensaje = ex.getRequestURI().getQuery();

                if ("mensaje=agregado".equals(mensaje)) {
                    mensaje = "Alumno agregado correctamente.";
                } else if ("mensaje=eliminado".equals(mensaje)) {
                    mensaje = "Alumno eliminado correctamente.";
                } else {
                    mensaje = "";
                }

                enviar(ex, 200, panel(mensaje));
                return;
            }

            enviar(ex, 404, "<h1>Página no encontrada</h1>");

        } catch (Exception e) {

            enviar(ex, 500,
                    "<h1>Error del servidor</h1><p>"
                    + esc(e.getMessage()) + "</p>");
        }
    }

    private void guardarDatos() {

        if (persistencia != null) {
            persistencia.guardar(sistema);
        }
    }

    private String validarAcceso(String usuario, String clave) {
        if ("admin".equals(usuario) && "admin123".equals(clave)) return "ADMIN";
        if ("docente".equals(usuario) && "docente123".equals(clave)) return "DOCENTE";
        if ("alumno".equals(usuario) && "alumno123".equals(clave)) return "ALUMNO";
        if ("padre".equals(usuario) && "padre123".equals(clave)) return "PADRE";
        return null;
    }

    private String paginaSimple(String titulo, String contenido) {
        return "<!doctype html><html lang='es'><meta charset='UTF-8'><body style='font-family:Arial;padding:40px;background:#f1f5f9'>"
                + "<h1>" + esc(titulo) + "</h1><p>" + esc(contenido) + "</p><a href='/panel'>Volver</a></body></html>";
    }

    // FORMULARIO DE LOGIN
    private String login(String error) {

        return """
        <!DOCTYPE html>
        <html lang="es">
        <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Login - Sistema Escolar</title>

        <style>
        * { box-sizing: border-box; }

        body {
            margin: 0;
            font-family: Arial;
            background: linear-gradient(135deg,#142d50,#2874b9);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }

        .login {
            background: white;
            padding: 40px;
            width: 100%;
            max-width: 420px;
            border-radius: 15px;
            box-shadow: 0 10px 35px #0004;
        }

        h1 {
            text-align: center;
            color: #17365d;
        }

        p {
            text-align: center;
            color: #64748b;
        }

        input {
            width: 100%;
            padding: 13px;
            margin: 9px 0 18px;
            border: 1px solid #ccd5e0;
            border-radius: 7px;
        }

        button {
            width: 100%;
            padding: 14px;
            background: #2563eb;
            color: white;
            border: 0;
            border-radius: 7px;
            cursor: pointer;
            font-weight: bold;
        }

        .error {
            color: #dc2626;
            text-align: center;
        }
        </style>
        </head>

        <body>
        <div class="login">

            <h1>🎓 Sistema Escolar</h1>

            <p>Plataforma de gestión académica</p>

            <div class="error">
        """ + esc(error) + """
            </div>
            <p style="font-size:13px;line-height:1.7;text-align:left;background:#eff6ff;padding:12px;border-radius:8px">
              <b>Cuentas de prueba</b><br>Administrador: admin / admin123<br>Docente: docente / docente123<br>Alumno: alumno / alumno123<br>Padre: padre / padre123
            </p>

            <form method="POST" action="/login">

                <label>Usuario</label>
                <input name="usuario"
                       placeholder="Usuario" required>

                <label>Contraseña</label>
                <input type="password"
                       name="clave"
                       placeholder="Contraseña" required>

                <button type="submit">
                    INICIAR SESIÓN
                </button>

            </form>

        </div>
        </body>
        </html>
        """;
    }
    // PANEL PRINCIPAL
    private String panel(String mensaje) {

        StringBuilder filas = new StringBuilder();
        int contador = 0;

        for (Alumno a : sistema.getAlumnos().listar()) {

            contador++;

            filas.append("<tr>")
                .append("<td>").append(contador).append("</td>")
                .append("<td>").append(esc(a.getCodigo())).append("</td>")
                .append("<td>").append(esc(a.getNombre())).append("</td>")
                .append("<td>").append(esc(a.getDni())).append("</td>")
                .append("<td>").append(a.getEdad()).append("</td>")
                .append("<td>").append(esc(a.getGrado())).append("</td>")
                .append("<td>").append(esc(a.getSeccion())).append("</td>")
                .append("<td>")
                .append("<form method='POST' action='/eliminar-alumno'>")
                .append("<input type='hidden' name='codigo' value='")
                .append(esc(a.getCodigo())).append("'>")
                .append("<button class='eliminar'>Eliminar</button>")
                .append("</form></td></tr>");
        }

        if (contador == 0) {
            filas.append(
                "<tr><td colspan='8'>No hay alumnos registrados</td></tr>"
            );
        }

        return """
        <!DOCTYPE html>
        <html lang="es">
        <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>Panel Sistema Escolar</title>

        <style>
        * { box-sizing: border-box; }

        body {
            margin: 0;
            font-family: Arial;
            background: #f1f5f9;
            color: #24344d;
        }

        header {
            background: #17365d;
            color: white;
            padding: 22px 5%;
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
        }

        header a {
            color: white;
            background: #dc3545;
            padding: 10px 16px;
            border-radius: 6px;
            text-decoration: none;
        }

        main {
            max-width: 1200px;
            margin: 30px auto;
            padding: 0 20px;
        }

        .contenido, .bienvenida {
            background: white;
            padding: 25px;
            border-radius: 12px;
            margin-bottom: 25px;
        }

        .tarjetas {
            display: grid;
            grid-template-columns: repeat(auto-fit,minmax(190px,1fr));
            gap: 15px;
            margin-bottom: 25px;
        }

        .tarjeta {
            background: white;
            padding: 22px;
            border-left: 5px solid #2874b9;
            border-radius: 12px;
        }

        .tarjeta strong {
            display: block;
            font-size: 30px;
            margin-top: 10px;
        }

        .formulario {
            display: grid;
            grid-template-columns: repeat(auto-fit,minmax(200px,1fr));
            gap: 15px;
        }

        input {
            width: 100%;
            padding: 12px;
            margin-top: 7px;
            border: 1px solid #ccd5e0;
            border-radius: 6px;
        }

        label {
            font-weight: bold;
        }

        button {
            padding: 12px 18px;
            border: 0;
            border-radius: 6px;
            background: #2563eb;
            color: white;
            cursor: pointer;
        }

        .guardar {
            grid-column: 1 / -1;
            font-weight: bold;
        }

        .eliminar {
            background: #dc3545;
        }

        .scroll {
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            min-width: 750px;
        }

        th, td {
            padding: 13px;
            border-bottom: 1px solid #e2e8f0;
            text-align: left;
        }

        th {
            background: #17365d;
            color: white;
        }

        .mensaje {
            background: #dcfce7;
            color: #166534;
            padding: 14px;
            border-radius: 7px;
            margin-bottom: 20px;
        }

        .menu { display:flex; flex-wrap:wrap; gap:10px; margin:18px 0; }
        .menu a { display:inline-block; padding:11px 15px; border-radius:7px; background:#e8f1ff; color:#17365d; text-decoration:none; font-weight:bold; }
        footer {
            text-align: center;
            padding: 25px;
            color: #64748b;
        }
        </style>
        </head>

        <body>

        <header>
            <h2>🎓 SISTEMA ESCOLAR</h2>
            <a href="/salir">Cerrar sesión</a>
        </header>

        <main>

            <section class="bienvenida">
                <h1>Panel del Sistema Escolar</h1>
                <p>Bienvenido. Selecciona el módulo al que deseas ingresar.</p>
                <nav class="menu">
                  <a href="#alumnos">Alumnos</a><a href="#docentes">Docentes</a>
                  <a href="#cursos">Cursos</a><a href="#matriculas">Matrículas</a>
                  <a href="#notas">Notas</a><a href="#asistencia">Asistencia</a>
                  <a href="#pensiones">Pensiones y pagos</a><a href="#notificaciones">Notificaciones</a>
                </nav>
            </section>
            <section class="contenido" id="docentes"><h2>👩‍🏫 Docentes</h2>
              <form method="POST" action="/agregar-docente" class="formulario">
                <div><label>Código</label><input name="codigo" required></div><div><label>Nombre</label><input name="nombre" required></div><div><label>DNI</label><input name="dni" required></div><div><label>Edad</label><input name="edad" type="number" min="18" required></div><div><label>Especialidad</label><input name="especialidad" required></div><button type="submit">Registrar docente</button>
              </form><p>Registra docentes para asignarlos a cursos.</p></section>
            <section class="contenido" id="cursos"><h2>📚 Cursos</h2>
              <form method="POST" action="/agregar-curso" class="formulario">
                <div><label>Código</label><input name="codigo" required></div><div><label>Nombre del curso</label><input name="nombre" required></div><div><label>Horas</label><input name="horas" type="number" min="1" max="60" required></div><div><label>Código del docente</label><input name="docente" required></div><button type="submit">Crear curso</button>
              </form><p>El docente debe estar registrado previamente.</p></section>
            <section class="contenido" id="matriculas"><h2>🗂️ Matrículas</h2>
              <form method="POST" action="/agregar-matricula" class="formulario">
                <div><label>Código matrícula</label><input name="codigo" required></div><div><label>Código alumno</label><input name="alumno" required></div><div><label>Código curso</label><input name="curso" required></div><div><label>Año</label><input name="anio" type="number" min="2000" max="2100" value="2026" required></div><button type="submit">Registrar matrícula</button>
              </form><p>Vincula un alumno existente con un curso existente.</p></section>
            <section class="contenido" id="notas"><h2>📝 Notas</h2><form method="POST" action="/registrar-nota" class="formulario"><div><label>Código de matrícula</label><input name="matricula" required></div><div><label>Nota (0 a 20)</label><input name="valor" type="number" min="0" max="20" step="0.01" required></div><div><label>Periodo</label><input name="periodo" placeholder="Bimestre 1" required></div><div><label>Evaluación</label><input name="tipo" placeholder="Práctica" required></div><button>Registrar nota (docente)</button></form></section>
            <section class="contenido" id="asistencia"><h2>📅 Asistencia</h2><form method="POST" action="/registrar-asistencia" class="formulario"><div><label>Código de matrícula</label><input name="matricula" required></div><div><label>Fecha</label><input name="fecha" type="date" required></div><div><label>Estado</label><select name="estado"><option>PRESENTE</option><option>TARDANZA</option><option>FALTA</option></select></div><button>Registrar asistencia (docente)</button></form></section>
            <section class="contenido" id="pensiones"><h2>💳 Pensiones y pagos</h2><h3>Crear pensión</h3><form method="POST" action="/agregar-pension" class="formulario"><div><label>Código</label><input name="codigo" required></div><div><label>Código alumno</label><input name="alumno" required></div><div><label>Concepto</label><input name="concepto" required></div><div><label>Monto (S/)</label><input name="monto" type="number" min="0.01" step="0.01" required></div><div><label>Vencimiento</label><input name="vencimiento" type="date" required></div><button>Crear pensión</button></form><h3>Registrar pago</h3><form method="POST" action="/registrar-pago" class="formulario"><div><label>Código pensión</label><input name="pension" required></div><div><label>Monto (S/)</label><input name="monto" type="number" min="0.01" step="0.01" required></div><div><label>Método</label><select name="metodo"><option>EFECTIVO</option><option>TRANSFERENCIA</option><option>TARJETA</option><option>YAPE</option><option>PLIN</option></select></div><button>Registrar pago</button></form></section>
            <section class="contenido" id="notificaciones"><h2>🔔 Notificaciones</h2><p>Centro de avisos para alumnos y padres de familia.</p></section>

        """ + (mensaje == null || mensaje.isBlank()
                ? "" : "<div class='mensaje'>" + esc(mensaje) + "</div>") + """

            <section class="tarjetas">

                <div class="tarjeta">
                    Total de alumnos
                    <strong>
        """ + contador + """
                    </strong>
                </div>

                <div class="tarjeta">
                    Gestión académica
                    <strong>Alumnos</strong>
                </div>

            </section>

            <section class="contenido">

                <h2 id="alumnos">➕ Agregar alumno</h2>

                <form method="POST"
                      action="/agregar-alumno"
                      class="formulario">

                    <div>
                        <label>Nombre completo</label>
                        <input name="nombre" required>
                    </div>

                    <div>
                        <label>DNI</label>
                        <input name="dni" required>
                    </div>

                    <div>
                        <label>Edad</label>
                        <input name="edad"
                               type="number"
                               min="3"
                               max="100"
                               required>
                    </div>

                    <div>
                        <label>Grado</label>
                        <input name="grado" required>
                    </div>

                    <div>
                        <label>Sección</label>
                        <input name="seccion" required>
                    </div>

                    <button class="guardar" type="submit">
                        GUARDAR ALUMNO
                    </button>

                </form>

            </section>

            <section class="contenido">

                <h2>📚 Alumnos registrados</h2>

                <div class="scroll">

                    <table>

                        <thead>
                            <tr>
                                <th>N°</th>
                                <th>Código</th>
                                <th>Nombre</th>
                                <th>DNI</th>
                                <th>Edad</th>
                                <th>Grado</th>
                                <th>Sección</th>
                                <th>Acción</th>
                            </tr>
                        </thead>

                        <tbody>
        """ + filas + """
                        </tbody>

                    </table>

                </div>

            </section>

        </main>

        <footer>
            Sistema Escolar - Gestión Académica
        </footer>

        </body>
        </html>
        """;
    }

    // LEER FORMULARIOS
    private Map<String, String> leerFormulario(
            HttpExchange ex) throws IOException {

        String texto = new String(
                ex.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> datos = new HashMap<>();

        for (String parte : texto.split("&")) {

            String[] p = parte.split("=", 2);

            String clave = URLDecoder.decode(
                    p[0], StandardCharsets.UTF_8);

            String valor = p.length > 1
                    ? URLDecoder.decode(
                            p[1], StandardCharsets.UTF_8)
                    : "";

            datos.put(clave, valor);
        }

        return datos;
    }

    // OBTENER COOKIE
    private String obtenerCookie(
            HttpExchange ex, String nombre) {

        String cookie = ex.getRequestHeaders()
                .getFirst("Cookie");

        if (cookie == null) {
            return null;
        }

        for (String parte : cookie.split(";")) {

            String[] p = parte.trim().split("=", 2);

            if (p.length == 2 && p[0].equals(nombre)) {
                return p[1];
            }
        }

        return null;
    }

    // REDIRECCIONAR
    private void redirigir(
            HttpExchange ex, String destino) throws IOException {

        ex.getResponseHeaders().set("Location", destino);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    // ENVIAR HTML
    private void enviar(
            HttpExchange ex,
            int estado,
            String html) throws IOException {

        byte[] respuesta = html.getBytes(
                StandardCharsets.UTF_8);

        ex.getResponseHeaders().set(
                "Content-Type",
                "text/html; charset=UTF-8");

        ex.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff");

        ex.sendResponseHeaders(
                estado, respuesta.length);

        try (OutputStream salida = ex.getResponseBody()) {
            salida.write(respuesta);
        }
    }

    // PROTEGER TEXTO HTML
    private static String esc(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

}