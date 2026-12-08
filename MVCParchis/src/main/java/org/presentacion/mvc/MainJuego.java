package org.presentacion.mvc;

import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import org.presentacion.mvc.paneles.PanelControles;
import org.presentacion.mvc.paneles.PanelJugador;
import org.presentacion.mvc.paneles.PanelTablero;

public final class MainJuego {

    private MainJuego() {
    }
    
//    public static void main(String[] args){
//        ModeloJuego model = new ModeloJuego();
//        ControladorJuego control = new ControladorJuego();
//        JFrame frm = crearVentana()
//    }

    public static JFrame crearVentana(ControladorJuego controlador, ModeloJuego modelo) {
        ColoresCompartidos.recargar();
        java.awt.Color[] coloresJugadores = new java.awt.Color[4];
        for (int i = 0; i < coloresJugadores.length; i++) {
            coloresJugadores[i] = ColoresCompartidos.porPuesto(i + 1);
        }

        PanelControles panelControles = new PanelControles(controlador);
        PanelTablero panelTablero = new PanelTablero(coloresJugadores, 4, 1, 5);
        PanelJugador[] panelesJugadores = new PanelJugador[coloresJugadores.length];
        for (int i = 0; i < panelesJugadores.length; i++) {
            int numeroJugador = i + 1;
            panelesJugadores[i] = new PanelJugador(
                    numeroJugador,
                    "Jugador " + numeroJugador,
                    cargarAvatar(modelo.getAvatarJugador(numeroJugador)),
                    coloresJugadores[i]);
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
