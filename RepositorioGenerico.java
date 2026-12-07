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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Implementación en memoria de IRepositorio, indexada por código. */
public class RepositorioGenerico<T extends Identificable> implements IRepositorio<T>, Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, T> elementos = new LinkedHashMap<>();

    @Override
    public void guardar(T elemento) {
        elementos.put(elemento.getCodigo(), elemento);
    }

    @Override
    public T buscar(String codigo) {
        return codigo == null ? null : elementos.get(codigo);
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(elementos.values());
    }

    @Override
    public boolean eliminar(String codigo) {
        return elementos.remove(codigo) != null;
    }
}