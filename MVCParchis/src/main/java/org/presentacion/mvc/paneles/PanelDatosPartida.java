package org.presentacion.mvc.paneles;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.dtos.DatosPartidaDTO;
import org.dtos.JugadorSalaDTO;
import org.presentacion.mvc.ControladorUnirsePartida;
import org.presentacion.mvc.FrmConfigDatosJugador;

/**
 * Zona derecha de Unirse a Partida: datos de la partida encontrada.
 *
 * @author Equipo 1
 */
public class PanelDatosPartida extends PanelTarjeta {
    private final JLabel lblTitulo;
    private final JLabel lblConfiguracion;
    private final JList<JugadorSalaDTO> listaJugadores;
    private final DefaultListModel<JugadorSalaDTO> jugadores = new DefaultListModel<>();
    private final JButton btnSolicitarUnirse;
    private final ControladorUnirsePartida controlador;
    private DatosPartidaDTO datos;

    public PanelDatosPartida(ControladorUnirsePartida controlador) {
        this.controlador = controlador;

        lblTitulo = crearTitulo(" ");
        lblConfiguracion = crearEtiqueta(" ");
        listaJugadores = new JList<>(jugadores);
        listaJugadores.setOpaque(false);
        listaJugadores.setFocusable(false);
        listaJugadores.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        // 0 filas: acomoda en cada renglón los jugadores que quepan a lo ancho.
        listaJugadores.setVisibleRowCount(0);
        listaJugadores.setFixedCellWidth(255);
        listaJugadores.setFixedCellHeight(84);
        listaJugadores.setCellRenderer((lista, jugador, indice, seleccionado, conFoco) ->
                new PanelJugador(
                        jugador.getIdJugador(),
                        jugador.getNombre(),
                        RecursosVista.cargarAvatar(jugador.getAvatar()),
                        RecursosVista.getColorJugador(jugador.getIdJugador())));
        btnSolicitarUnirse = new BotonRedondeado("Solicitar unirse", BotonRedondeado.NARANJA, 190);
        btnSolicitarUnirse.addActionListener(e -> abrirConfigurarPerfil());

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1;
        add(lblTitulo, gbc);
        gbc.insets = new Insets(10, 0, 0, 0);
        add(lblConfiguracion, gbc);
        gbc.insets = new Insets(14, 0, 0, 0);
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        add(listaJugadores, gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        add(btnSolicitarUnirse, gbc);

        mostrarDatos(null);
        setHabilitarSolicitar(false);
    }

    public void mostrarDatos(DatosPartidaDTO datos) {
        this.datos = datos;
        jugadores.clear();
        if (datos == null) {
            lblTitulo.setText("Datos de la partida");
            lblConfiguracion.setText("Busca una partida para ver sus datos.");
            return;
        }

        jugadores.addAll(datos.getJugadores());
        lblTitulo.setText("Partida encontrada");
        lblConfiguracion.setText("<html>Estado: " + describirEstado(datos)
                + " &nbsp;·&nbsp; Jugadores: " + datos.getJugadores().size()
                + "/" + datos.getMaxJugadores()
                + "<br>Configuración: " + datos.getFichasPorJugador() + " fichas · "
                + datos.getCasillasSegurasPorAla() + " casilla(s) segura(s) por ala · se sale con "
                + datos.getNumeroParaSacarFicha() + "</html>");
    }

    private static String describirEstado(DatosPartidaDTO datos) {
        if (!"EN_ESPERA".equals(datos.getEstado())) {
            return "la partida ya inició";
        }
        return datos.tieneCupo() ? "en espera" : "la partida está llena";
    }

    public void setHabilitarSolicitar(boolean habilitar) {
        btnSolicitarUnirse.setEnabled(habilitar);
    }

    private void abrirConfigurarPerfil() {
        FrmConfigDatosJugador perfil = new FrmConfigDatosJugador(SwingUtilities.getWindowAncestor(this));
        if (perfil.mostrarModal(datos.getAvataresOcupados())) {
            controlador.solicitarUnirse(perfil.getNombre(), perfil.getAvatar());
        }
    }
}
