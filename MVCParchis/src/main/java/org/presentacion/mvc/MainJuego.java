package org.presentacion.mvc;

import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import org.presentacion.mvc.paneles.PanelControles;
import org.presentacion.mvc.paneles.PanelJugador;
import org.presentacion.mvc.paneles.PanelTablero;

public final class MainJuego {
    private static final java.awt.Color[] COLORES_JUGADORES = {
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

    /** Las imágenes vienen del catálogo de Configurar Perfil, no de avatarN.jpg. */
    public static BufferedImage cargarAvatar(int avatarId) {
        return AvataresCompartidos.obtener(avatarId);
    }
}
