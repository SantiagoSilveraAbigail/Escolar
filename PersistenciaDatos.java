/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Guarda y carga todo el SistemaEscolar en un archivo (serialización Java). */
public class PersistenciaDatos {
    private final String rutaArchivo;

    public PersistenciaDatos(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void guardar(SistemaEscolar sistema) {
        try {
            Path destino = Path.of(rutaArchivo).toAbsolutePath();
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            Path tmp = destino.resolveSibling(destino.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
                out.writeObject(sistema);
            }
            Files.move(tmp, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("No se pudo guardar los datos: " + e.getMessage());
        }
    }

    /** Devuelve el sistema guardado, o null si no hay archivo o no se puede leer. */
    public SistemaEscolar cargar() {
        Path p = Path.of(rutaArchivo);
        if (!Files.exists(p)) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(p))) {
            return (SistemaEscolar) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("No se pudo leer " + rutaArchivo + ": " + e.getMessage());
            return null;
        }
    }
}
