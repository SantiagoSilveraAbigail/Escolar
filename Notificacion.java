/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.time.LocalDateTime;

public class Notificacion implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String codigoAlumno;
    private final String titulo;
    private final String mensaje;
    private final LocalDateTime fecha = LocalDateTime.now();
    private boolean leida;

    public Notificacion(String codigo, String codigoAlumno, String titulo, String mensaje) {
        if (titulo == null || titulo.isBlank() || mensaje == null || mensaje.isBlank()) {
            throw new IllegalArgumentException("Título y mensaje son obligatorios");
        }
        this.codigo = codigo;
        this.codigoAlumno = codigoAlumno;
        this.titulo = titulo.trim();
        this.mensaje = mensaje.trim();
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public String getCodigoAlumno() {
        return codigoAlumno;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public boolean isLeida() {
        return leida;
    }

    public void marcarLeida() {
        this.leida = true;
    }
}
