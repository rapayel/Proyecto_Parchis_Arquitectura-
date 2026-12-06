package cu_unirsepartida.vistas;

import cu_unirsepartida.controlador.ControladorUnirsePartida;
import cu_unirsepartida.modelo.PerfilUnion;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.dtos.EstadoSalaDTO;
import org.presentacion.mvc.paneles.PanelJugador;

/**
 * Zona derecha de Unirse a Partida: datos de la partida encontrada, el perfil
 * con el que se pedirá unirse y el botón Solicitar unirse.
 *
 * @author Dario
 */
public class PanelDatosPartida extends PanelTarjeta {
    private final JLabel lblTitulo;
    private final JLabel lblConfiguracion;
    private final JPanel panelJugadores;
    private final JLabel lblPerfil;
    private final JButton btnCambiarPerfil;
    private final JButton btnSolicitarUnirse;

    public PanelDatosPartida(ControladorUnirsePartida controlador) {
        lblTitulo = crearTitulo(" ");
        lblConfiguracion = crearEtiqueta(" ");
        panelJugadores = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelJugadores.setOpaque(false);
        lblPerfil = crearEtiqueta(" ");
        btnCambiarPerfil = new BotonRedondeado("Cambiar perfil", BotonRedondeado.GRIS, 150);
        btnCambiarPerfil.addActionListener(e -> controlador.configurarPerfil());
        btnSolicitarUnirse = new BotonRedondeado("Solicitar unirse", BotonRedondeado.NARANJA, 190);
        btnSolicitarUnirse.addActionListener(e -> controlador.solicitarUnirse());

        JPanel panelPerfil = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelPerfil.setOpaque(false);
        panelPerfil.add(lblPerfil);
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelBotones.setOpaque(false);
        panelBotones.add(btnSolicitarUnirse);
        panelBotones.add(new JLabel("    "));
        panelBotones.add(btnCambiarPerfil);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.weightx = 1;
        add(lblTitulo, gbc);
        gbc.insets = new Insets(10, 0, 0, 0);
        add(lblConfiguracion, gbc);
        gbc.insets = new Insets(8, 0, 0, 0);
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        add(panelJugadores, gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        add(panelPerfil, gbc);
        gbc.insets = new Insets(10, 0, 0, 0);
        add(panelBotones, gbc);

        mostrarDatos(null);
        setHabilitarSolicitar(false);
    }

    public void mostrarDatos(EstadoSalaDTO sala) {
        panelJugadores.removeAll();
        if (sala == null) {
            lblTitulo.setText("Datos de la partida");
            lblConfiguracion.setText("Busca una partida para ver sus datos.");
        } else {
            String[] nombres = sala.getNombres();
            int[] avatares = sala.getAvatares();
            int[] colores = sala.getColores();
            int inscritos = 0;
            for (int i = 0; i < nombres.length; i++) {
                if (nombres[i] != null) {
                    inscritos++;
                    PanelJugador tarjeta = new PanelJugador(i + 1, nombres[i],
                            RecursosVista.avatar(avatares[i]), RecursosVista.color(colores[i]));
                    tarjeta.setEsTurnoActivo(i + 1 == sala.getIdAnfitrion());
                    panelJugadores.add(tarjeta);
                }
            }
            lblTitulo.setText("Partida encontrada");
            String anfitrion = sala.getIdAnfitrion() > 0 ? nombres[sala.getIdAnfitrion() - 1] : "sin anfitrión";
            lblConfiguracion.setText("<html>Anfitrión: " + anfitrion
                    + " &nbsp;·&nbsp; Estado: " + describirEstado(sala, inscritos)
                    + " &nbsp;·&nbsp; Jugadores: " + inscritos + "/" + sala.getCapacidad()
                    + (sala.isConfigurada()
                            ? "<br>Configuración: " + sala.getFichasPorJugador() + " fichas · "
                                + sala.getCasillasSegurasPorAla() + " casilla(s) segura(s) por ala · se sale con "
                                + sala.getNumeroSalidaDado()
                            : "")
                    + "</html>");
        }
        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    private static String describirEstado(EstadoSalaDTO sala, int inscritos) {
        if (!sala.isConfigurada()) {
            return "esperando al anfitrión";
        }
        if (sala.isPartidaIniciada() || sala.getSolicitanteInicio() > 0) {
            return "ya no acepta jugadores";
        }
        return inscritos < sala.getCapacidad() ? "en espera" : "llena";
    }

    public void mostrarPerfil(PerfilUnion perfil) {
        lblPerfil.setText(perfil == null || !perfil.estaCompleto()
                ? "Aún no configuras tu perfil."
                : "Te unirás como " + perfil.nombre() + " (avatar " + perfil.avatarId() + ").");
    }

    public void setHabilitarSolicitar(boolean habilitar) {
        btnSolicitarUnirse.setEnabled(habilitar);
    }
}
