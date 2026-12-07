/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LAB-USR-LNORTE
 */
package escolarr;

import java.io.Serializable;
import java.time.LocalDate;

public class Tarea implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String titulo;
    private final String descripcion;
    private final LocalDate fechaEntrega;

    public Tarea(String titulo, String descripcion, LocalDate fechaEntrega) {
        if (titulo == null || titulo.isBlank() || fechaEntrega == null) {
            throw new IllegalArgumentException("Título y fecha de entrega son obligatorios");
        }
        this.titulo = titulo.trim();
        this.descripcion = descripcion == null ? "" : descripcion.trim();
        this.fechaEntrega = fechaEntrega;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }
}