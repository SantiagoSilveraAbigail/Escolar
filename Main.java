package escolarr;

public class Main {
    public static void main(String[] args) {
        try {
            int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
            PersistenciaDatos persistencia = new PersistenciaDatos("datos/sistema-escolar.dat");
            SistemaEscolar sistema = persistencia.cargar();
            if (sistema == null) sistema = new SistemaEscolar();

            WebServer servidor = new WebServer(
                    sistema,
                    persistencia,
                    "http://localhost:" + puerto
            );
            servidor.iniciar(puerto);

            System.out.println("================================");
            System.out.println("       SISTEMA ESCOLAR");
            System.out.println("================================");
            System.out.println("Servidor iniciado correctamente");
            System.out.println("http://localhost:" + puerto);
            System.out.println("Accesos: admin/admin123, docente/docente123, alumno/alumno123, padre/padre123");
        } catch (Exception e) {
            System.err.println("Error al iniciar el sistema:");
            e.printStackTrace();
        }
    }
}
