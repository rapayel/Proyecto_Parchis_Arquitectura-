package cu_unirsepartida.vistas;

import cu_unirsepartida.controlador.ControladorUnirsePartida;
import cu_unirsepartida.interfaces.EstadoUnion;
import cu_unirsepartida.interfaces.IModeloLecturaUnirse;
import cu_unirsepartida.interfaces.ObservadorUnirse;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import org.dtos.EstadoSalaDTO;
import org.presentacion.mvc.MainJuego;

/**
 * Primera ventana del CU Unirse a Partida. Observa al modelo y muestra la
 * búsqueda de la partida o la sala de espera; cuando la partida inicia abre el
 * tablero del equipo.
 *
 * @author Dario
 */
public class FrmUnirsePartida extends JFrame implements ObservadorUnirse {
    private static final String TARJETA_CONEXION = "conexion";
    private static final String TARJETA_SALA = "sala";
    private static final Color COLOR_TITULO = new Color(0xFFAA00);
    private static final Color COLOR_ERROR = new Color(0xFFD54F);

    private final ControladorUnirsePartida controlador;
    private final IModeloLecturaUnirse modelo;
    private final PanelConexion panelConexion;
    private final PanelDatosPartida panelDatosPartida;
    private final PanelSalaEspera panelSalaEspera;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel panelCentro = new JPanel(tarjetas);
    private final JLabel lblTitulo = new JLabel("Unirse a partida");
    private final JLabel lblMensaje = new JLabel(" ");
    private final JButton btnCancelar;
    private EstadoUnion estadoMostrado;
    private String mensajeEstadoMostrado = "";
    private long versionMensajeErrorMostrada;
    private int versionSolicitudConfirmacionMostrada;
    private boolean tableroAbierto;

    public FrmUnirsePartida(ControladorUnirsePartida controlador, IModeloLecturaUnirse modelo) {
        this.controlador = controlador;
        this.modelo = modelo;
        this.panelConexion = new PanelConexion(controlador);
        this.panelDatosPartida = new PanelDatosPartida(controlador);
        this.panelSalaEspera = new PanelSalaEspera(controlador);
        this.btnCancelar = new BotonRedondeado("Cancelar", BotonRedondeado.GRIS, 150);
        this.btnCancelar.addActionListener(e -> cerrar());

        setTitle("Parchís - Unirse a partida");
        construirVentana();
        modelo.registrarObservador(this);
        actualizarVistaPrivado(modelo);
        // Al volver de Configurar Perfil se muestra el perfil recién guardado.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                panelDatosPartida.mostrarPerfil(controlador.obtenerPerfil());
            }

            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
    }

    @Override
    public void update(IModeloLecturaUnirse modelo) {
        actualizarVistaPrivado(modelo);
    }

    private void actualizarVistaPrivado(IModeloLecturaUnirse modelo) {
        EstadoUnion estado = modelo.getEstadoUnion();
        EstadoSalaDTO sala = modelo.getSala();

        // Confirmación del CU Iniciar Partida: se responde con
        // respuestaConfirmacionDTO para que el servidor difunda el tablero.
        int versionConfirmacion = modelo.getVersionSolicitudConfirmacion();
        if (versionConfirmacion > versionSolicitudConfirmacionMostrada) {
            versionSolicitudConfirmacionMostrada = versionConfirmacion;
            if (modelo.getIdJugadorLocal() != 1 && estado == EstadoUnion.EN_SALA) {
                int respuesta = JOptionPane.showConfirmDialog(
                        this,
                        "El administrador quiere iniciar la partida. ¿Estás listo?",
                        "Confirmar inicio",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                controlador.confirmarInicio(respuesta == JOptionPane.YES_OPTION);
            }
        }

        if (estado == EstadoUnion.PARTIDA_INICIADA) {
            abrirTablero();
            return;
        }
        if (estado == EstadoUnion.EN_SALA && sala != null) {
            panelSalaEspera.mostrarJugadores(sala, modelo.getIdJugadorLocal());
            panelSalaEspera.setMensajeEstado("Te uniste a la partida. Jugadores inscritos: "
                    + modelo.getNombresOcupados().size() + "/" + sala.getCapacidad());
            panelSalaEspera.setAccionesInicio(modelo.puedeSolicitarInicio(), modelo.isConfirmacionInicioPendiente());
            mostrarSalaEspera();
        } else {
            panelDatosPartida.mostrarDatos(sala);
            panelDatosPartida.mostrarPerfil(controlador.obtenerPerfil());
            mostrarConexion();
        }

        boolean enProceso = estado == EstadoUnion.CONECTANDO || estado == EstadoUnion.SOLICITUD_ENVIADA;
        panelConexion.setHabilitado(!enProceso);
        panelDatosPartida.setHabilitarSolicitar(modelo.puedeSolicitarUnirse());
        // Ya en la sala no se ofrece salir: el servidor del equipo no libera el lugar.
        btnCancelar.setVisible(estado != EstadoUnion.EN_SALA);

        if (modelo.getVersionMensajeError() > versionMensajeErrorMostrada) {
            versionMensajeErrorMostrada = modelo.getVersionMensajeError();
            mostrarMensaje(modelo.getMensajeError());
        } else if (estado != estadoMostrado || !modelo.getMensajeEstado().equals(mensajeEstadoMostrado)) {
            lblMensaje.setForeground(Color.WHITE);
            lblMensaje.setText(modelo.getMensajeEstado());
        }
        estadoMostrado = estado;
        mensajeEstadoMostrado = modelo.getMensajeEstado();
    }

    private void mostrarConexion() {
        lblTitulo.setText("Unirse a partida");
        tarjetas.show(panelCentro, TARJETA_CONEXION);
    }

    private void mostrarSalaEspera() {
        lblTitulo.setText("Sala de espera");
        tarjetas.show(panelCentro, TARJETA_SALA);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setForeground(COLOR_ERROR);
        lblMensaje.setText(mensaje);
    }

    private void abrirTablero() {
        if (tableroAbierto) {
            return;
        }
        tableroAbierto = true;
        modelo.removerObservador(this);
        JFrame tablero = MainJuego.crearVentana(controlador.crearControladorJuego(), controlador.obtenerModeloJuego());
        tablero.setVisible(true);
        dispose();
    }

    /** Cancelar o cerrar la ventana: cierra la conexión y regresa a la pantalla de inicio. */
    private void cerrar() {
        if (tableroAbierto) {
            return;
        }
        modelo.removerObservador(this);
        dispose();
        controlador.cancelar();
    }

    private void construirVentana() {
        JPanel fondo = new PanelFondoDegradado();
        fondo.setLayout(new BorderLayout(0, 16));
        fondo.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setContentPane(fondo);

        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panelTitulo.setOpaque(false);
        BufferedImage logo = RecursosVista.imagen("/logo.png");
        if (logo != null) {
            panelTitulo.add(new JLabel(new ImageIcon(logo.getScaledInstance(230, 66, Image.SCALE_SMOOTH))));
        }
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TITULO);
        panelTitulo.add(lblTitulo);

        panelConexion.setPreferredSize(new Dimension(350, 380));
        JPanel panelBusqueda = new JPanel(new BorderLayout(20, 0));
        panelBusqueda.setOpaque(false);
        panelBusqueda.add(panelConexion, BorderLayout.WEST);
        panelBusqueda.add(panelDatosPartida, BorderLayout.CENTER);
        panelCentro.setOpaque(false);
        panelCentro.add(panelBusqueda, TARJETA_CONEXION);
        panelCentro.add(panelSalaEspera, TARJETA_SALA);

        JPanel panelInferior = new JPanel(new BorderLayout(16, 0));
        panelInferior.setOpaque(false);
        lblMensaje.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panelInferior.add(lblMensaje, BorderLayout.CENTER);
        panelInferior.add(btnCancelar, BorderLayout.EAST);

        fondo.add(panelTitulo, BorderLayout.NORTH);
        fondo.add(panelCentro, BorderLayout.CENTER);
        fondo.add(panelInferior, BorderLayout.SOUTH);

        setSize(1000, 620);
        setLocationRelativeTo(null);
        // Cerrar esta ventana regresa al inicio; no termina el programa.
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }

    private static class PanelFondoDegradado extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xA04AD6), 0, getHeight(), new Color(0x71187C)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
