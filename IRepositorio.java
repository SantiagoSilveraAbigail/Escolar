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

/** Interfaz genérica de repositorio (diagrama: IRepositorio&lt;T&gt;). */
public interface IRepositorio<T> {
    void guardar(T elemento);

    T buscar(String codigo);

    List<T> listar();

    boolean eliminar(String codigo);
}