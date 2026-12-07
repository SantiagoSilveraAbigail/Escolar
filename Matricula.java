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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Une un Alumno con un Curso y contiene sus Notas y Asistencias (composición). */
public class Matricula implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final LocalDate fecha = LocalDate.now();
    private String estado = "ACTIVA";
    private final int anio;
    private final Alumno alumno;
    private final Curso curso;
    private final List<Asistencia> asistencias = new ArrayList<>();
    private final List<Nota> notas = new ArrayList<>();

    public Matricula(String codigo, Alumno alumno, Curso curso, int anio) {
        if (alumno == null || curso == null) {
            throw new IllegalArgumentException("Alumno y curso son obligatorios");
        }
        if (anio < 2000 || anio > 2100) {
            throw new IllegalArgumentException("Año no válido");
        }
        this.codigo = codigo;
        this.alumno = alumno;
        this.curso = curso;
        this.anio = anio;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }

    public int getAnio() {
        return anio;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public Curso getCurso() {
        return curso;
    }

    public List<Asistencia> getAsistencias() {
        return Collections.unmodifiableList(asistencias);
    }

    public List<Nota> getNotas() {
        return Collections.unmodifiableList(notas);
    }

    public void agregarNota(Nota n) {
        notas.add(n);
    }

    public void agregarAsistencia(Asistencia a) {
        for (Asistencia x : asistencias) {
            if (x.getFecha().equals(a.getFecha())) {
                throw new IllegalArgumentException("Ya hay una asistencia registrada para esa fecha");
            }
        }
        asistencias.add(a);
    }

    /** Promedio de las notas, o null si todavía no hay notas. */
    public Double getPromedio() {
        if (notas.isEmpty()) {
            return null;
        }
        double suma = 0;
        for (Nota n : notas) {
            suma += n.getValor();
        }
        return suma / notas.size();
    }
}