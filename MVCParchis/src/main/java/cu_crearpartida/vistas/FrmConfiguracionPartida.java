package cu_crearpartida.vistas;

import cu_crearpartida.controlador.ControladorCrearPartida;
import cu_crearpartida.interfaces.IModeloLecturaCrearPartida;
import cu_crearpartida.interfaces.ObservadorCrearPartida;
import cu_crearpartida.modelo.DatosConfiguracionPartida;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Ventana de configuración de la partida.
 *
 * Esta iteración se centra en la estructura del frame: cabecera, panel con las
 * reglas y acciones. El tablero y la sala de espera se dejan a los casos de uso
 * que corresponden.
 *
 * @author Equipo 1
 */
public final class FrmConfiguracionPartida extends JFrame implements ObservadorCrearPartida {

    private static final Color NAVY = new Color(14, 18, 38);
    private static final Color ROJO = new Color(231, 76, 47);
    private static final Color VERDE = new Color(27, 163, 74);

    private final ControladorCrearPartida controlador;
    private final PanelConfiguracionFichas panelFichas = new PanelConfiguracionFichas();
    private boolean salaAbierta;

    public FrmConfiguracionPartida(
            IModeloLecturaCrearPartida modelo, ControladorCrearPartida controlador) {
        if (modelo == null || controlador == null) {
            throw new IllegalArgumentException("El modelo y el controlador son obligatorios.");
        }
        this.controlador = controlador;

        setTitle("Configuración de partida");
        PanelFondoCrearPartida contenido = new PanelFondoCrearPartida();
        contenido.setPreferredSize(new Dimension(632, 424));
        contenido.setLayout(null);
        setContentPane(contenido);

        contenido.add(crearCabecera());
        panelFichas.setBounds(23, 104, 168, 268);
        contenido.add(panelFichas);
        contenido.add(crearEspacioTablero());

        BotonRedondeado cancelar = new BotonRedondeado("←  Cancelar", ROJO);
        cancelar.setBounds(23, 378, 96, 34);
        cancelar.addActionListener(e -> controlador.cancelar());
        contenido.add(cancelar);

        BotonRedondeado aceptar = new BotonRedondeado("→ Abrir sala de espera", VERDE);
        aceptar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        aceptar.setBounds(454, 378, 155, 34);
        aceptar.addActionListener(e -> controlador.crearPartida(obtenerDatosConfiguracion()));
        contenido.add(aceptar);

        modelo.registrarObservador(this);
        if (modelo.isPartidaCreada()) {
            update(modelo);
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(null);
        cabecera.setBackground(NAVY);
        cabecera.setBounds(0, 0, 632, 90);

        JLabel titulo = new JLabel("Configuración de partida");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 38));
        titulo.setForeground(Color.WHITE);
        titulo.setBounds(24, 20, 580, 50);
        cabecera.add(titulo);
        return cabecera;
    }

    /** Espacio reservado para la vista previa del tablero (otro caso de uso). */
    private JPanel crearEspacioTablero() {
        JPanel espacio = new JPanel(null);
        espacio.setOpaque(false);
        espacio.setBounds(262, 140, 349, 200);
        JLabel texto = new JLabel("Vista previa del tablero", SwingConstants.CENTER);
        texto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        texto.setForeground(new Color(255, 255, 255, 140));
        texto.setBounds(0, 0, 349, 200);
        espacio.add(texto);
        return espacio;
    }

    public DatosConfiguracionPartida obtenerDatosConfiguracion() {
        return new DatosConfiguracionPartida(
                panelFichas.getFichasPorJugador(),
                panelFichas.getCasillasSegurasPorAla(),
                panelFichas.getNumeroSalidaDado());
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Configuración de partida", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void update(IModeloLecturaCrearPartida modelo) {
        if (modelo.isPartidaCreada() && !salaAbierta) {
            salaAbierta = true;
            controlador.abrirSalaEspera();
            dispose();
        }
    }
}
