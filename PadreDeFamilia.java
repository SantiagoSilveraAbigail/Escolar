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

public class PadreDeFamilia extends Persona implements IConsultable, INotificable, Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigoPadre;
    private final String telefono;
    private final String correo;
    private final List<Alumno> hijos = new ArrayList<>(); // el padre "supervisa" a sus hijos

    public PadreDeFamilia(String codigoPadre, String nombre, String dni, int edad, String telefono, String correo) {
        super(nombre, dni, edad);
        if (telefono == null || !telefono.matches("[0-9+ ]{6,15}")) {
            throw new IllegalArgumentException("Teléfono no válido");
        }
        if (correo == null || !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Correo no válido");
        }
        this.codigoPadre = codigoPadre;
        this.telefono = telefono.trim();
        this.correo = correo.trim();
    }

    @Override
    public String getCodigo() {
        return codigoPadre;
    }

    public String getCodigoPadre() {
        return codigoPadre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public List<Alumno> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    public void agregarHijo(Alumno a) {
        if (a != null && !hijos.contains(a)) {
            hijos.add(a);
        }
    }

    public void quitarHijo(Alumno a) {
        hijos.remove(a);
    }

    public boolean esHijo(Alumno a) {
        return hijos.contains(a);
    }

    @Override
    public List<Nota> consultarNotas() {
        List<Nota> r = new ArrayList<>();
        for (Alumno h : hijos) {
            r.addAll(h.consultarNotas());
        }
        return r;
    }

    @Override
    public List<Asistencia> consultarAsistencias() {
        List<Asistencia> r = new ArrayList<>();
        for (Alumno h : hijos) {
            r.addAll(h.consultarAsistencias());
        }
        return r;
    }

    @Override
    public List<Notificacion> consultarNotificaciones() {
        List<Notificacion> r = new ArrayList<>();
        for (Alumno h : hijos) {
            r.addAll(h.consultarNotificaciones());
        }
        return r;
    }

    @Override
    public boolean marcarComoLeida() {
        boolean cambio = false;
        for (Alumno h : hijos) {
            cambio |= h.marcarComoLeida();
        }
        return cambio;
    }

  /** Solo se pueden justificar asistencias de los propios hijos. */
public Justificacion justificarFalta(Asistencia asistencia, String motivo) {
    if (asistencia == null || !consultarAsistencias().contains(asistencia)) {
        throw new IllegalArgumentException("Esa asistencia no corresponde a tus hijos");
    }

    if (motivo == null || motivo.trim().isEmpty()) {
        throw new IllegalArgumentException("Debe ingresar un motivo");
    }

    return new Justificacion(motivo);
}
}
