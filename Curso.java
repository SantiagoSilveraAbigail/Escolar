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

public class Curso implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String nombre;
    private final int horas;
    private final Docente docente; // el docente "imparte" 1..* cursos
    private final List<Tarea> tareas = new ArrayList<>(); // composición: Curso contiene 0..* Tareas
    private final List<Matricula> matriculas = new ArrayList<>(); // Curso "recibe" 0..* Matriculas

    public Curso(String codigo, String nombre, int horas, Docente docente) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio");
        }
        if (horas < 1 || horas > 60) {
            throw new IllegalArgumentException("Las horas deben estar entre 1 y 60");
        }
        if (docente == null) {
            throw new IllegalArgumentException("Docente no encontrado");
        }
        this.codigo = codigo;
        this.nombre = nombre.trim();
        this.horas = horas;
        this.docente = docente;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getHoras() {
        return horas;
    }

    public Docente getDocente() {
        return docente;
    }

    public List<Tarea> getTareas() {
        return Collections.unmodifiableList(tareas);
    }

    public List<Matricula> getMatriculas() {
        return Collections.unmodifiableList(matriculas);
    }

    public void agregarTarea(Tarea t) {
        tareas.add(t);
    }

    public void agregarMatricula(Matricula m) {
        matriculas.add(m);
    }

    public void quitarMatricula(Matricula m) {
        matriculas.remove(m);
    }
}
