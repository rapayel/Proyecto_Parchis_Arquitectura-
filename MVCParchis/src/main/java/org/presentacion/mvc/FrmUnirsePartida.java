package org.presentacion.mvc;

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
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.dtos.DatosPartidaDTO;
import org.presentacion.interfaces.EstadoUnion;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;
import org.presentacion.mvc.paneles.BotonRedondeado;
import org.presentacion.mvc.paneles.PanelConexion;
import org.presentacion.mvc.paneles.PanelDatosPartida;
import org.presentacion.mvc.paneles.PanelSalaEspera;
import org.presentacion.mvc.paneles.RecursosVista;

/**
 *
 * @author Dario
 */
public class FrmUnirsePartida extends JFrame implements Observador {
    private static final String TARJETA_CONEXION = "conexion";
    private static final String TARJETA_SALA = "sala";
    private static final Color COLOR_TITULO = new Color(0xFFAA00);
    private static final Color COLOR_ERROR = new Color(0xFFD54F);

    private final ControladorUnirsePartida controlador;
    private final IModeloLectura modelo;
    private final PanelConexion panelConexion;
    private final PanelDatosPartida panelDatosPartida;
    private final PanelSalaEspera panelSalaEspera;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel panelCentro = new JPanel(tarjetas);
    private final JLabel lblTitulo = new JLabel("Unirse a partida");
    private final JLabel lblMensaje = new JLabel(" ");
    private final JButton btnCancelar;
    private EstadoUnion estadoMostrado;
    private long versionMensajeErrorMostrada;
    private boolean tableroAbierto;

    public FrmUnirsePartida(ControladorUnirsePartida controlador, IModeloLectura modelo) {
        this.controlador = controlador;
        this.modelo = modelo;
        this.panelConexion = new PanelConexion(controlador);
        this.panelDatosPartida = new PanelDatosPartida(controlador);
        this.panelSalaEspera = new PanelSalaEspera();
        this.btnCancelar = new BotonRedondeado("Cancelar", BotonRedondeado.GRIS, 150);
        this.btnCancelar.addActionListener(e -> controlador.cancelar());

        setTitle("Parchís - Unirse a partida");
        construirVentana();
        modelo.registrarObservador(this);
        actualizarVistaPrivado(modelo);
    }

    public void setDireccion(String host, int puerto) {
        panelConexion.setDireccion(host, puerto);
    }

    @Override
    public void update(IModeloLectura modelo) {
        actualizarVistaPrivado(modelo);
    }

    private void actualizarVistaPrivado(IModeloLectura modelo) {
        EstadoUnion estado = modelo.getEstadoUnion();
        DatosPartidaDTO datos = modelo.getDatosPartida();

        if (estado == EstadoUnion.PARTIDA_INICIADA) {
            abrirTablero();
            return;
        }
        if (estado == EstadoUnion.EN_SALA && datos != null) {
            panelSalaEspera.configurar(datos.getMaxJugadores(), modelo.getIdJugadorLocal());
            panelSalaEspera.mostrarJugadores(datos.getJugadores());
            panelSalaEspera.setMensajeEstado("Te uniste a la partida. Jugadores inscritos: "
                    + datos.getJugadores().size() + "/" + datos.getMaxJugadores());
            mostrarSalaEspera();
        } else {
            panelDatosPartida.mostrarDatos(datos);
            mostrarConexion();
        }

        boolean enProceso = estado == EstadoUnion.CONECTANDO || estado == EstadoUnion.SOLICITUD_ENVIADA;
        boolean puedeSolicitar = estado == EstadoUnion.PARTIDA_ENCONTRADA || estado == EstadoUnion.RECHAZADA;
        panelConexion.setHabilitado(!enProceso);
        panelDatosPartida.setHabilitarSolicitar(puedeSolicitar
                && modelo.isConexionActiva()
                && datos != null
                && datos.tieneCupo()
                && "EN_ESPERA".equals(datos.getEstado()));
        btnCancelar.setEnabled(enProceso || modelo.isConexionActiva());

        if (modelo.getVersionMensajeError() > versionMensajeErrorMostrada) {
            versionMensajeErrorMostrada = modelo.getVersionMensajeError();
            mostrarMensaje(modelo.getMensajeError());
        } else if (estado != estadoMostrado) {
            lblMensaje.setForeground(Color.WHITE);
            lblMensaje.setText(modelo.getMensajeEstado());
        }
        estadoMostrado = estado;
    }

    private void mostrarConexion() {
        lblTitulo.setText("Unirse a partida");
        btnCancelar.setText("Cancelar");
        tarjetas.show(panelCentro, TARJETA_CONEXION);
    }

    private void mostrarSalaEspera() {
        lblTitulo.setText("Sala de espera");
        btnCancelar.setText("Salir de la sala");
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
        JFrame tablero = MainJuego.crearVentana(controlador.crearControladorJuego(), modelo);
        tablero.setVisible(true);
        dispose();
    }

    private void construirVentana() {
        JPanel fondo = new PanelFondoDegradado();
        fondo.setLayout(new BorderLayout(0, 16));
        fondo.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setContentPane(fondo);

        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panelTitulo.setOpaque(false);
        BufferedImage logo = RecursosVista.cargarImagen("/logo.png");
        if (logo != null) {
            panelTitulo.add(new JLabel(new ImageIcon(
                    logo.getScaledInstance(230, 66, Image.SCALE_SMOOTH))));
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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private static class PanelFondoDegradado extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(
                    0, 0, new Color(0xA04AD6), 0, getHeight(), new Color(0x71187C)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
