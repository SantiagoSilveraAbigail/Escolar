/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.time.LocalDate;

public class Docente extends Persona implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigoDocente;
    private final String especialidad;

    public Docente(String codigoDocente, String nombre, String dni, int edad, String especialidad) {
        super(nombre, dni, edad);
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad es obligatoria");
        }
        this.codigoDocente = codigoDocente;
        this.especialidad = especialidad.trim();
    }

    @Override
    public String getCodigo() {
        return codigoDocente;
    }

    public String getCodigoDocente() {
        return codigoDocente;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void registrarNota(Matricula m, double valor, String periodo, String tipoEvaluacion) {
        verificarCurso(m);
        m.agregarNota(new Nota(valor, periodo, tipoEvaluacion));
    }

    public void registrarAsistencia(Matricula m, LocalDate fecha, String estado) {
        verificarCurso(m);
        m.agregarAsistencia(new Asistencia(fecha, estado));
    }

    public Tarea asignarTarea(Curso curso, String titulo, String descripcion, LocalDate entrega) {
        if (curso == null || !curso.getDocente().getCodigo().equals(codigoDocente)) {
            throw new IllegalArgumentException("Ese curso no es tuyo");
        }
        Tarea t = new Tarea(titulo, descripcion, entrega);
        curso.agregarTarea(t);
        return t;
    }

    public void resolverJustificacion(Asistencia a, boolean aprobar) {
        if (a == null || a.getJustificacion() == null) {
            throw new IllegalArgumentException("No hay justificación para resolver");
        }
        a.getJustificacion().setEstado(aprobar ? Justificacion.APROBADA : Justificacion.RECHAZADA);
    }

    private void verificarCurso(Matricula m) {
        if (m == null || !m.getCurso().getDocente().getCodigo().equals(codigoDocente)) {
            throw new IllegalArgumentException("Esa matrícula no pertenece a uno de tus cursos");
        }
    }
}