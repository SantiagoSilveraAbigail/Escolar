/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.util.Map;

/** Maneja el inicio y cierre de sesión (una instancia por sesión web). */
public class Autenticacion {
    private final Map<String, Usuario> usuarios;
    private Usuario sesionActual;

    public Autenticacion(Map<String, Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    public boolean validarCredenciales(String nombreUsuario, String clave) {
        if (nombreUsuario == null || clave == null) {
            return false;
        }
        Usuario u = usuarios.get(nombreUsuario.trim().toLowerCase());
        return u != null && u.isActivo() && u.verificar(clave);
    }

    public Usuario iniciarSesion(String nombreUsuario, String clave) {
        if (!validarCredenciales(nombreUsuario, clave)) {
            throw new IllegalArgumentException("Usuario o contraseña incorrectos");
        }
        sesionActual = usuarios.get(nombreUsuario.trim().toLowerCase());
        return sesionActual;
    }

    public void cerrarSesion() {
        sesionActual = null;
    }

    public Usuario getSesionActual() {
        return sesionActual;
    }
}
