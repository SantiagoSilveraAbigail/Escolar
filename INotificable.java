/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.util.List;

/** Interfaz del diagrama: quien recibe notificaciones. */
public interface INotificable {
    List<Notificacion> consultarNotificaciones();

    /** Marca todas las notificaciones como leídas. Devuelve true si cambió alguna. */
    boolean marcarComoLeida();
}