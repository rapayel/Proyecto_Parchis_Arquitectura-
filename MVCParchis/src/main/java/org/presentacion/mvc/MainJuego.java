package org.presentacion.mvc;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import org.presentacion.mvc.paneles.PanelControles;
import org.presentacion.mvc.paneles.PanelJugador;
import org.presentacion.mvc.paneles.PanelTablero;

public final class MainJuego {
    private static final BufferedImage[] AVATARES = new BufferedImage[12];
    private static final boolean[] AVATAR_CARGADO = new boolean[12];
    private static final Color[] COLORES_JUGADORES = {
        ColoresPerfil.obtener(1),
        ColoresPerfil.obtener(2),
        ColoresPerfil.obtener(3),
        ColoresPerfil.obtener(4)
    };

    private MainJuego() {
    }
    
//    public static void main(String[] args){
//        ModeloJuego model = new ModeloJuego();
//        ControladorJuego control = new ControladorJuego();
//        JFrame frm = crearVentana()
//    }

    public static JFrame crearVentana(ControladorJuego controlador, ModeloJuego modelo) {
        PanelControles panelControles = new PanelControles(controlador);
        PanelTablero panelTablero = new PanelTablero(COLORES_JUGADORES, 4, 1, 5);
        PanelJugador[] panelesJugadores = new PanelJugador[COLORES_JUGADORES.length];
        for (int i = 0; i < panelesJugadores.length; i++) {
            int numeroJugador = i + 1;
            panelesJugadores[i] = new PanelJugador(
                    numeroJugador,
                    "Jugador " + numeroJugador,
                    cargarAvatar(numeroJugador),
                    COLORES_JUGADORES[i]);
        }

        JFrame ventana = new FrmTableroJuego(
                controlador,
                modelo,
                panelTablero,
                panelControles,
                panelesJugadores);
        ventana.setSize(1000, 750);
        ventana.setLocationRelativeTo(null);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        return ventana;
    }

    public static BufferedImage cargarAvatar(int avatarId) {
        if (avatarId < 1 || avatarId > AVATARES.length) {
            return null;
        }
        int indice = avatarId - 1;
        if (AVATAR_CARGADO[indice]) {
            return AVATARES[indice];
        }
        String ruta = "/avatar" + avatarId + ".jpg";
        try {
            AVATARES[indice] = ImageIO.read(MainJuego.class.getResource(ruta));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("No se pudo cargar " + ruta + "; se usará un avatar generado.");
        } finally {
            AVATAR_CARGADO[indice] = true;
        }
        if (AVATARES[indice] == null) {
            AVATARES[indice] = crearAvatar(avatarId);
        }
        return AVATARES[indice];
    }

    private static BufferedImage crearAvatar(int id) {
        BufferedImage imagen = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = imagen.createGraphics();
        g.setColor(ColoresPerfil.obtener((id - 1) % 12 + 1));
        g.fillOval(3, 3, 90, 90);
        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 30));
        String texto = String.valueOf(id);
        int x = (96 - g.getFontMetrics().stringWidth(texto)) / 2;
        int y = (96 + g.getFontMetrics().getAscent()) / 2 - 4;
        g.drawString(texto, x, y);
        g.dispose();
        return imagen;
    }
}
