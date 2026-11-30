package org.presentacion.mvc.paneles;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Imágenes y colores que comparten las pantallas del juego.
 *
 * @author Equipo 1
 */
public final class RecursosVista {
    private static final List<String> AVATARES = List.of("avatar1", "avatar2", "avatar3", "avatar4");
    private static final Color[] COLORES_JUGADORES = {
        new Color(0x795548),
        new Color(0x78909C),
        new Color(0x8E24AA),
        new Color(0xEC407A)
    };

    private RecursosVista() {
    }

    public static List<String> getAvatares() {
        return AVATARES;
    }

    public static Color[] getColoresJugadores() {
        return COLORES_JUGADORES.clone();
    }

    public static Color getColorJugador(int idJugador) {
        return COLORES_JUGADORES[idJugador - 1];
    }

    /**
     * Solo carga avatares de la lista: el nombre llega del servidor y no debe
     * poder abrir otro archivo.
     */
    public static BufferedImage cargarAvatar(String avatar) {
        return AVATARES.contains(avatar) ? cargarImagen("/" + avatar + ".jpg") : null;
    }

    public static BufferedImage cargarImagen(String ruta) {
        try {
            return ImageIO.read(RecursosVista.class.getResource(ruta));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("No se pudo cargar la imagen: " + ruta);
            return null;
        }
    }
}
