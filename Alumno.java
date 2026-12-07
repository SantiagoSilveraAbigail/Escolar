/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Alumno extends Persona implements IConsultable, INotificable, Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigoAlumno;
    private final String grado;
    private final String seccion;
    private final List<Matricula> matriculas = new ArrayList<>(); // el alumno "realiza" 0..* matrículas
    private final List<Notificacion> notificaciones = new ArrayList<>(); // 0..*

    public Alumno(String codigoAlumno, String nombre, String dni, int edad, String grado, String seccion) {
        super(nombre, dni, edad);
        if (grado == null || grado.isBlank() || seccion == null || seccion.isBlank()) {
            throw new IllegalArgumentException("Grado y sección son obligatorios");
        }
        this.codigoAlumno = codigoAlumno;
        this.grado = grado.trim();
        this.seccion = seccion.trim().toUpperCase();
    }

    @Override
    public String getCodigo() {
        return codigoAlumno;
    }

    public String getCodigoAlumno() {
        return codigoAlumno;
    }

    public String getGrado() {
        return grado;
    }

    public String getSeccion() {
        return seccion;
    }

    public List<Matricula> getMatriculas() {
        return Collections.unmodifiableList(matriculas);
    }

    public void agregarMatricula(Matricula m) {
        matriculas.add(m);
    }

    public void quitarMatricula(Matricula m) {
        matriculas.remove(m);
    }

    public void recibirNotificacion(Notificacion n) {
        notificaciones.add(n);
    }

    @Override
    public List<Nota> consultarNotas() {
        List<Nota> r = new ArrayList<>();
        for (Matricula m : matriculas) {
            r.addAll(m.getNotas());
        }
        return r;
    }

    @Override
    public List<Asistencia> consultarAsistencias() {
        List<Asistencia> r = new ArrayList<>();
        for (Matricula m : matriculas) {
            r.addAll(m.getAsistencias());
        }
        return r;
    }

    @Override
    public List<Notificacion> consultarNotificaciones() {
        List<Notificacion> r = new ArrayList<>(notificaciones);
        Collections.reverse(r); // las más recientes primero
        return r;
    }

    @Override
    public boolean marcarComoLeida() {
        boolean cambio = false;
        for (Notificacion n : notificaciones) {
            if (!n.isLeida()) {
                n.marcarLeida();
                cambio = true;
            }
        }
        return cambio;
    }

    public long notificacionesSinLeer() {
        return notificaciones.stream().filter(n -> !n.isLeida()).count();
    }
}
