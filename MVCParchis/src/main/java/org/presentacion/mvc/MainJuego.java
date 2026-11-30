package org.presentacion.mvc;

import javax.swing.JFrame;
import org.dtos.DatosPartidaDTO;
import org.dtos.JugadorSalaDTO;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.mvc.paneles.PanelControles;
import org.presentacion.mvc.paneles.PanelJugador;
import org.presentacion.mvc.paneles.PanelTablero;
import org.presentacion.mvc.paneles.RecursosVista;

public final class MainJuego {
    private static final int MAX_JUGADORES = 4;

    private MainJuego() {
    }

    public static JFrame crearVentana(ControladorJuego controlador, IModeloLectura modelo) {
        DatosPartidaDTO datos = modelo.getDatosPartida();
        PanelControles panelControles = new PanelControles(controlador);
        PanelTablero panelTablero = datos == null
                ? new PanelTablero(RecursosVista.getColoresJugadores(), 4, 1, 5)
                : new PanelTablero(
                        RecursosVista.getColoresJugadores(),
                        datos.getFichasPorJugador(),
                        datos.getCasillasSegurasPorAla(),
                        datos.getNumeroParaSacarFicha());
        PanelJugador[] panelesJugadores = new PanelJugador[MAX_JUGADORES];
        for (int i = 0; i < panelesJugadores.length; i++) {
            int idJugador = i + 1;
            panelesJugadores[i] = new PanelJugador(
                    idJugador,
                    "Jugador " + idJugador,
                    RecursosVista.cargarAvatar("avatar" + idJugador),
                    RecursosVista.getColorJugador(idJugador));
        }
        if (datos != null) {
            for (JugadorSalaDTO jugador : datos.getJugadores()) {
                PanelJugador panel = panelesJugadores[jugador.getIdJugador() - 1];
                panel.setNombreJugador(jugador.getNombre());
                panel.setAvatar(RecursosVista.cargarAvatar(jugador.getAvatar()));
            }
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
}
