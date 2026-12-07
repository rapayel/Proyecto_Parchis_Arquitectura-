package org.presentacion.mvc;

import entidades.Avatar;
import entidades.CatalogoAvatares;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * Única fuente de imágenes de avatar para toda la aplicación.
 *
 * Delega en {@link CatalogoAvatares} (del caso de uso Configurar Perfil), de
 * modo que el catálogo, la sala de espera y el tablero muestran exactamente
 * las mismas imágenes para un mismo id de avatar.
 */
public final class AvataresCompartidos {

    private static final List<Avatar> CATALOGO = new CatalogoAvatares().obtenerAvatares();
    private static final ConcurrentHashMap<Integer, BufferedImage> IMAGENES = new ConcurrentHashMap<>();
    private static final int LADO = 96;

    private AvataresCompartidos() {
    }

    public static int cantidad() {
        return CATALOGO.size();
    }

    public static String nombre(int avatarId) {
        Avatar avatar = obtenerAvatar(avatarId);
        return avatar == null || avatar.getNombreAvatar() == null ? "" : avatar.getNombreAvatar();
    }

    public static BufferedImage obtener(int avatarId) {
        Avatar avatar = obtenerAvatar(avatarId);
        if (avatar == null) {
            return null;
        }
        return IMAGENES.computeIfAbsent(avatarId, id -> cargar(avatar));
    }

    private static Avatar obtenerAvatar(int avatarId) {
        if (avatarId < 1 || avatarId > CATALOGO.size()) {
            return null;
        }
        return CATALOGO.get(avatarId - 1);
    }

    private static BufferedImage cargar(Avatar avatar) {
        String urlAvatar = avatar.getUrlAvatar();
        if (urlAvatar != null && !urlAvatar.isBlank()) {
            try {
                BufferedImage imagen = ImageIO.read(new URL(urlAvatar));
                if (imagen != null) {
                    return imagen;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("No se pudo cargar el avatar "
                        + avatar.getIdAvatar() + ": " + e.getMessage());
            }
        }
        return crearAvatar(avatar.getIdAvatar());
    }

    /** Imagen de respaldo si el recurso del catálogo no está disponible. */
    private static BufferedImage crearAvatar(int id) {
        BufferedImage imagen = new BufferedImage(LADO, LADO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setColor(ColoresPerfil.obtener((id - 1) % 12 + 1));
        g.fillOval(3, 3, LADO - 6, LADO - 6);
        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 30));
        String texto = String.valueOf(id);
        int x = (LADO - g.getFontMetrics().stringWidth(texto)) / 2;
        int y = (LADO + g.getFontMetrics().getAscent()) / 2 - 4;
        g.drawString(texto, x, y);
        g.dispose();
        return imagen;
    }
}
