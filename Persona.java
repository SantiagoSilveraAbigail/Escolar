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

/** Clase abstracta base de Docente, Alumno y PadreDeFamilia. */
public abstract class Persona implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String dni;
    private final int edad;

    protected Persona(String nombre, String dni, int edad) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
        }
        if (edad < 3 || edad > 100) {
            throw new IllegalArgumentException("La edad debe estar entre 3 y 100");
        }
        this.nombre = nombre.trim();
        this.dni = dni;
        this.edad = edad;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDni() {
        return dni;
    }

    public int getEdad() {
        return edad;
    }
}