/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * escribe el nombre de usuario y el id del perfil en un archivo para persistir
 * 
 * no considera el nombre del avatar ya que solo es para la exhibición pero en el juego
 * no saldrá
 *
 * @author Edgar Urias
 */
public class RepositorioPerfil {

    private static final Path RUTA = Paths.get("datos", "perfil.properties");

    //datos del usuario
    public record DatosPerfil(String username, int idAvatar) {
    }

    public boolean guardar(String username, int idAvatar) {
        Properties propiedades = new Properties();
        propiedades.setProperty("username", username == null ? "" : username);
        propiedades.setProperty("idAvatar", String.valueOf(idAvatar));
        try {
            Files.createDirectories(RUTA.getParent());
            try (OutputStream salida = Files.newOutputStream(RUTA)) {
                propiedades.store(salida, "Configuracion del perfil");
            }
            return true;
        } catch (IOException e) {
            System.err.println("No se pudo guardar el perfil: " + e.getMessage());
            return false;
        }
    }

    //tura nulosi el archivo no existe
    public DatosPerfil cargar() {
        if (!Files.exists(RUTA)) {
            return null;
        }
        try (InputStream entrada = Files.newInputStream(RUTA)) {
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            String username = propiedades.getProperty("username", "");
            int idAvatar = numero(propiedades.getProperty("idAvatar"), 1);
            return new DatosPerfil(username, idAvatar);
        } catch (IOException e) {
            System.err.println("No se pudo leer el perfil: " + e.getMessage());
            return null;
        }
    }

    private static int numero(String texto, int valorPorDefecto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }
}
