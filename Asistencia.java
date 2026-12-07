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
import java.time.LocalDate;
import java.util.UUID;

public class Asistencia implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String PRESENTE = "PRESENTE";
    public static final String TARDE = "TARDE";
    public static final String FALTA = "FALTA";

    private final String codigo = UUID.randomUUID().toString().substring(0, 8);
    private final LocalDate fecha;
    private final String estado;
    private Justificacion justificacion; // 0..1 (diagrama: "admite 0..1")

    public Asistencia(LocalDate fecha, String estado) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (!PRESENTE.equals(estado) && !TARDE.equals(estado) && !FALTA.equals(estado)) {
            throw new IllegalArgumentException("Estado de asistencia no válido");
        }
        this.fecha = fecha;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getEstado() {
        return estado;
    }

    public Justificacion getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(Justificacion justificacion) {
        this.justificacion = justificacion;
    }
}
