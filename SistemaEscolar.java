/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.io.Serializable;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Núcleo del sistema: administra usuarios, alumnos, cursos, pensiones y notificaciones. */
public class SistemaEscolar implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String ALFABETO = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();
    private final RepositorioGenerico<Alumno> alumnos = new RepositorioGenerico<>();
    private final RepositorioGenerico<Docente> docentes = new RepositorioGenerico<>();
    private final RepositorioGenerico<PadreDeFamilia> padres = new RepositorioGenerico<>();
    private final RepositorioGenerico<Curso> cursos = new RepositorioGenerico<>();
    private final RepositorioGenerico<Matricula> matriculas = new RepositorioGenerico<>();
    private final RepositorioGenerico<Pension> pensiones = new RepositorioGenerico<>();
    private final List<Notificacion> notificaciones = new ArrayList<>();
    private final Map<String, Integer> contadores = new HashMap<>();

    // ---------- utilidades ----------

    private String siguiente(String prefijo) {
        int n = contadores.merge(prefijo, 1, Integer::sum);
        return prefijo + String.format("%03d", n);
    }

    public static String generarClave() {
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(ALFABETO.charAt(r.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    private void crearUsuario(String nombreUsuario, String clave, String rol, String referencia) {
        String clavePrimaria = nombreUsuario.trim().toLowerCase();
        if (usuarios.containsKey(clavePrimaria)) {
            throw new IllegalArgumentException("El usuario '" + clavePrimaria + "' ya existe");
        }
        usuarios.put(clavePrimaria, new Usuario(clavePrimaria, clave, rol, referencia));
    }

    // ---------- consultas ----------

    public Map<String, Usuario> getUsuarios() {
        return usuarios;
    }

    public RepositorioGenerico<Alumno> getAlumnos() {
        return alumnos;
    }

    public RepositorioGenerico<Docente> getDocentes() {
        return docentes;
    }

    public RepositorioGenerico<PadreDeFamilia> getPadres() {
        return padres;
    }

    public RepositorioGenerico<Curso> getCursos() {
        return cursos;
    }

    public RepositorioGenerico<Matricula> getMatriculas() {
        return matriculas;
    }

    public RepositorioGenerico<Pension> getPensiones() {
        return pensiones;
    }

    public List<Notificacion> getNotificaciones() {
        List<Notificacion> r = new ArrayList<>(notificaciones);
        Collections.reverse(r);
        return r;
    }
    public Alumno buscarAlumno(String codigo) {
    return alumnos.buscar(codigo);
}
    public void sembrarAdmin(String claveAdmin) {
    crearUsuario("admin", claveAdmin, "ADMIN", "");
}
}
