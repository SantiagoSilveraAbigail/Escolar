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

/** Entidad con un código único; permite usarla en el repositorio genérico. */
public interface Identificable extends Serializable {
    String getCodigo();
}