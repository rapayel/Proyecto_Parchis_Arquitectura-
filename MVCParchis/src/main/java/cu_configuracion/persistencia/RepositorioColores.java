/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package persistencia;

import entidades.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * escribe la configuración de colores en un archivo para persistir 
 * las configuraciones del usuario
 *
 * @author Edgar Urias
 */
public class RepositorioColores {

    private static final Path RUTA = Paths.get("datos", "colores.properties");
    private static final int CANTIDAD_JUGADORES = 4;

    public boolean guardar(List<Color> colores) {
        if (colores == null || colores.size() != CANTIDAD_JUGADORES) {
            return false;
        }
        Properties propiedades = new Properties();
        for (int i = 0; i < colores.size(); i++) {
            Color color = colores.get(i);
            propiedades.setProperty("jugador" + (i + 1) + ".id", String.valueOf(color.getIdColor()));
            propiedades.setProperty("jugador" + (i + 1) + ".hex", color.getCodHex());
        }
        try {
            Files.createDirectories(RUTA.getParent());
            try (OutputStream salida = Files.newOutputStream(RUTA)) {
                propiedades.store(salida, "Colores del juego");
            }
            return true;
        } catch (IOException e) {
            System.err.println("No se pudieron guardar los colores: " + e.getMessage());
            return false;
        }
    }

    //si el archivo está vacio o no existe retorna error
    public List<Color> cargar() {
        if (!Files.exists(RUTA)) {
            return null;
        }
        try (InputStream entrada = Files.newInputStream(RUTA)) {
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            List<Color> colores = new ArrayList<>();
            for (int i = 1; i <= CANTIDAD_JUGADORES; i++) {
                String prefijo = "jugador" + i + ".";
                String id = propiedades.getProperty(prefijo + "id");
                String hex = propiedades.getProperty(prefijo + "hex");
                if (id == null || hex == null || hex.isEmpty()) {
                    return null;
                }
                colores.add(new Color(numero(id, 0), hex));
            }
            return colores;
        } catch (IOException e) {
            System.err.println("No se pudieron leer los colores: " + e.getMessage());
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
