package cu_unirsepartida.vistas;

import cu_unirsepartida.controlador.ControladorUnirsePartida;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.dtos.EstadoSalaDTO;
import org.presentacion.mvc.paneles.PanelJugador;

/**
 * Sala de espera: los jugadores inscritos y los lugares libres.
 *
 * Abajo tiene los botones provisionales del CU Iniciar Partida (solicitar,
 * aceptar o rechazar el inicio); se quitan cuando ese caso de uso se conecte.
 *
 * @author Dario
 */
public class PanelSalaEspera extends PanelTarjeta {
    private final List<PanelJugador> panelesJugadores = new ArrayList<>();
    private final JPanel contenedorJugadores;
    private final JLabel lblEstado;
    private final JPanel panelInicio;
    private final JButton btnSolicitarInicio;
    private final JButton btnAceptarInicio;
    private final JButton btnRechazarInicio;
    private int idJugadorLocal;

    public PanelSalaEspera(ControladorUnirsePartida controlador) {
        lblEstado = crearTitulo(" ");
        contenedorJugadores = new JPanel(new GridLayout(0, 2, 32, 24));
        contenedorJugadores.setOpaque(false);
        JPanel panelCentrado = new JPanel(new GridBagLayout());
        panelCentrado.setOpaque(false);
        panelCentrado.add(contenedorJugadores);

        btnSolicitarInicio = new BotonRedondeado("Solicitar inicio", BotonRedondeado.VERDE, 170);
        btnSolicitarInicio.addActionListener(e -> controlador.solicitarInicio());
        btnAceptarInicio = new BotonRedondeado("Aceptar inicio", BotonRedondeado.VERDE, 160);
        btnAceptarInicio.addActionListener(e -> controlador.confirmarInicio(true));
        btnRechazarInicio = new BotonRedondeado("Rechazar", BotonRedondeado.GRIS, 120);
        btnRechazarInicio.addActionListener(e -> controlador.confirmarInicio(false));
        panelInicio = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelInicio.setOpaque(false);
        panelInicio.add(crearEtiqueta("Provisional (CU Iniciar Partida):"));
        panelInicio.add(btnSolicitarInicio);
        panelInicio.add(btnAceptarInicio);
        panelInicio.add(btnRechazarInicio);

        setLayout(new BorderLayout(0, 14));
        add(lblEstado, BorderLayout.NORTH);
        add(panelCentrado, BorderLayout.CENTER);
        add(panelInicio, BorderLayout.SOUTH);
    }

    public void mostrarJugadores(EstadoSalaDTO sala, int idJugadorLocal) {
        this.idJugadorLocal = idJugadorLocal;
        panelesJugadores.clear();
        contenedorJugadores.removeAll();
        String[] nombres = sala.getNombres();
        int[] avatares = sala.getAvatares();
        int[] colores = sala.getColores();
        for (int i = 0; i < sala.getCapacidad(); i++) {
            PanelJugador panel = nombres[i] == null
                    ? new PanelJugador(i + 1, "Lugar libre", RecursosVista.imagen("/nofoto.jpg"),
                            RecursosVista.colorLugarLibre())
                    : crearPanel(i + 1, nombres[i], avatares[i], colores[i], sala.getIdAnfitrion());
            panelesJugadores.add(panel);
            contenedorJugadores.add(panel);
        }
        contenedorJugadores.revalidate();
        contenedorJugadores.repaint();
    }

    private PanelJugador crearPanel(int idJugador, String nombre, int avatar, int color, int idAnfitrion) {
        String texto = nombre;
        if (idJugador == idAnfitrion) {
            texto += " (anfitrión)";
        }
        if (idJugador == idJugadorLocal) {
            texto += " (tú)";
        }
        PanelJugador panel = new PanelJugador(idJugador, texto, RecursosVista.avatar(avatar), RecursosVista.color(color));
        panel.setEsTurnoActivo(idJugador == idJugadorLocal);
        return panel;
    }

    public void setMensajeEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    // Provisional, del CU Iniciar Partida.
    public void setAccionesInicio(boolean puedeSolicitar, boolean puedeConfirmar) {
        btnSolicitarInicio.setVisible(puedeSolicitar);
        btnAceptarInicio.setVisible(puedeConfirmar);
        btnRechazarInicio.setVisible(puedeConfirmar);
        panelInicio.setVisible(puedeSolicitar || puedeConfirmar);
    }
}
