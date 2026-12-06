package cu_unirsepartida.vistas;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.presentacion.mvc.ColoresPerfil;
import org.presentacion.mvc.MainJuego;

/**
 * Imágenes y colores de Unirse a Partida. Usa los mismos avatares y colores
 * que el tablero del equipo, para que el jugador se vea igual en las dos
 * pantallas.
 *
 * @author Dario
 */
final class RecursosVista {
    private static final Color COLOR_LUGAR_LIBRE = new Color(200, 200, 200);

    private RecursosVista() {
    }

    static BufferedImage avatar(int avatarId) {
        return MainJuego.cargarAvatar(avatarId);
    }

    static Color color(int colorId) {
        return colorId >= 1 && colorId <= ColoresPerfil.cantidad() ? ColoresPerfil.obtener(colorId) : COLOR_LUGAR_LIBRE;
    }

    static Color colorLugarLibre() {
        return COLOR_LUGAR_LIBRE;
    }

    static BufferedImage imagen(String ruta) {
        try {
            return ImageIO.read(RecursosVista.class.getResource(ruta));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("No se pudo cargar la imagen: " + ruta);
            return null;
        }
    }
}
