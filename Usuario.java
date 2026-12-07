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
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ADMIN = "ADMIN";
    public static final String DOCENTE = "DOCENTE";
    public static final String ALUMNO = "ALUMNO";
    public static final String PADRE = "PADRE";

    private static final int ITERACIONES = 120_000;

    private final String nombreUsuario;
    private final String contrasenaHash; // "salt:hash" en Base64 (PBKDF2-HMAC-SHA256)
    private final String rol;
    private final String referencia; // código de Alumno/Docente/Padre asociado (null para ADMIN)
    private boolean activo = true;

    public Usuario(String nombreUsuario, String clave, String rol, String referencia) {
        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }
        if (clave == null || clave.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        this.nombreUsuario = nombreUsuario.trim().toLowerCase();
        this.contrasenaHash = hashear(clave);
        this.rol = rol;
        this.referencia = referencia;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getRol() {
        return rol;
    }

    public String getReferencia() {
        return referencia;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean verificar(String clave) {
        try {
            String[] partes = contrasenaHash.split(":");
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            return MessageDigest.isEqual(esperado, pbkdf2(clave, salt));
        } catch (Exception e) {
            return false;
        }
    }

    private static String hashear(String clave) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(clave, salt));
    }

    private static byte[] pbkdf2(String clave, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), salt, ITERACIONES, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }
}
