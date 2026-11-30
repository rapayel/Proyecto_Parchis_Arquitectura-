package org.presentacion.mvc.paneles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.dtos.JugadorSalaDTO;

/**
 * Sala de espera: los jugadores inscritos y los lugares libres.
 *
 * @author Equipo 1
 */
public class PanelSalaEspera extends PanelTarjeta {
    private static final Color COLOR_LUGAR_LIBRE = new Color(200, 200, 200);

    private final List<PanelJugador> panelesJugadores = new ArrayList<>();
    private final JPanel contenedorJugadores;
    private final JLabel lblEstado;
    private int maxJugadores;
    private int idJugadorLocal;

    public PanelSalaEspera() {
        lblEstado = crearTitulo(" ");
        contenedorJugadores = new JPanel(new GridLayout(0, 2, 32, 24));
        contenedorJugadores.setOpaque(false);
        // El GridBagLayout centra las tarjetas sin estirarlas.
        JPanel panelCentrado = new JPanel(new GridBagLayout());
        panelCentrado.setOpaque(false);
        panelCentrado.add(contenedorJugadores);

        setLayout(new BorderLayout(0, 14));
        add(lblEstado, BorderLayout.NORTH);
        add(panelCentrado, BorderLayout.CENTER);
        add(crearEtiqueta("La partida inicia automáticamente cuando se llenan todos los lugares."),
                BorderLayout.SOUTH);
    }

    public void configurar(int maxJugadores, int idJugadorLocal) {
        this.maxJugadores = maxJugadores;
        this.idJugadorLocal = idJugadorLocal;
    }

    public void mostrarJugadores(List<JugadorSalaDTO> jugadores) {
        panelesJugadores.clear();
        contenedorJugadores.removeAll();
        for (int idJugador = 1; idJugador <= maxJugadores; idJugador++) {
            PanelJugador panel = crearPanel(idJugador, buscarJugador(jugadores, idJugador));
            panelesJugadores.add(panel);
            contenedorJugadores.add(panel);
        }
        contenedorJugadores.revalidate();
        contenedorJugadores.repaint();
    }

    public void setMensajeEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private PanelJugador crearPanel(int idJugador, JugadorSalaDTO jugador) {
        if (jugador == null) {
            return new PanelJugador(
                    idJugador, "Lugar libre", RecursosVista.cargarImagen("/nofoto.jpg"), COLOR_LUGAR_LIBRE);
        }
        boolean esLocal = idJugador == idJugadorLocal;
        PanelJugador panel = new PanelJugador(
                idJugador,
                esLocal ? jugador.getNombre() + " (tú)" : jugador.getNombre(),
                RecursosVista.cargarAvatar(jugador.getAvatar()),
                RecursosVista.getColorJugador(idJugador));
        panel.setEsTurnoActivo(esLocal);
        return panel;
    }

    private static JugadorSalaDTO buscarJugador(List<JugadorSalaDTO> jugadores, int idJugador) {
        for (JugadorSalaDTO jugador : jugadores) {
            if (jugador.getIdJugador() == idJugador) {
                return jugador;
            }
        }
        return null;
    }
}
