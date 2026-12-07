package cu_iniciarpartida.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;
import org.presentacion.mvc.AvataresCompartidos;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.MainJuego;
import org.presentacion.mvc.ModeloJuego;

/**
 * Sala de espera del anfitriÃ³n.
 * Se muestra despuÃ©s de crear la partida para que los jugadores se conecten
 * y el admin pueda iniciar (con 2 o 3 jugadores se pedirÃ¡ confirmaciÃ³n).
 */
public final class FrmSalaEspera extends JFrame implements Observador {

    private static final Color COLOR_TITULO = new Color(0xFFAA00);
    private static final Color COLOR_FONDO_1 = new Color(0xA04AD6);
    private static final Color COLOR_FONDO_2 = new Color(0x71187C);
    private static final Color VERDE = new Color(32, 140, 60);
    private static final Color ROJO = new Color(220, 60, 60);
    private static final Color GRIS = new Color(150, 150, 160);

    private final ModeloJuego modelo;
    private final ControladorJuego controlador;
    private final Runnable alVolverInicio;
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblJugadores = new JLabel("Jugadores conectados: 0/4", SwingConstants.CENTER);
    private final JPanel panelJugadores = new JPanel(new GridLayout(2, 2, 12, 12));
    private final JPanel panelSolicitud = new JPanel(new BorderLayout(10, 6));
    private final JLabel lblSolicitud = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnAceptar = crearBoton("Aceptar", VERDE);
    private final JButton btnRechazar = crearBoton("Rechazar", ROJO);
    private final JButton btnIniciar = crearBoton("Iniciar partida", VERDE);
    private final JButton btnSalir = crearBoton("Salir", GRIS);
    private boolean tableroAbierto;
    private long versionMensajeErrorMostrada;
    private int versionSolicitudConfirmacionMostrada;

    public FrmSalaEspera(ModeloJuego modelo, ControladorJuego controlador, Runnable alVolverInicio) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.alVolverInicio = alVolverInicio;

        setTitle("Sala de espera");
        construirVentana();
        modelo.registrarObservador(this);
        actualizar(modelo);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                salir();
            }
        });
    }

    private void construirVentana() {
        JPanel fondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, COLOR_FONDO_1, 0, getHeight(), COLOR_FONDO_2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        fondo.setLayout(new BorderLayout(16, 16));
        fondo.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setContentPane(fondo);

        JLabel titulo = new JLabel("Sala de espera", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(COLOR_TITULO);
        fondo.add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(12, 12));
        centro.setOpaque(false);

        lblJugadores.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJugadores.setForeground(Color.WHITE);

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.setOpaque(false);
        norte.add(lblJugadores, BorderLayout.NORTH);
        norte.add(crearPanelSolicitud(), BorderLayout.SOUTH);
        centro.add(norte, BorderLayout.NORTH);

        panelJugadores.setOpaque(false);
        centro.add(panelJugadores, BorderLayout.CENTER);

        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblEstado.setForeground(Color.WHITE);
        centro.add(lblEstado, BorderLayout.SOUTH);
        fondo.add(centro, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        acciones.setOpaque(false);
        btnIniciar.addActionListener(e -> controlador.iniciarPartida());
        btnSalir.addActionListener(e -> {
            dispose();
            salir();
        });
        acciones.add(btnIniciar);
        acciones.add(btnSalir);
        fondo.add(acciones, BorderLayout.SOUTH);

        setSize(760, 460);
        setLocationRelativeTo(null);
    }

    /** Panel que aparece solo cuando un jugador pide unirse y el admin debe responder. */
    private JPanel crearPanelSolicitud() {
        panelSolicitud.setOpaque(true);
        panelSolicitud.setBackground(new Color(20, 24, 48, 235));
        panelSolicitud.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        lblSolicitud.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSolicitud.setForeground(Color.WHITE);
        lblSolicitud.setHorizontalAlignment(SwingConstants.LEFT);
        panelSolicitud.add(lblSolicitud, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        btnAceptar.setPreferredSize(new Dimension(130, 38));
        btnRechazar.setPreferredSize(new Dimension(130, 38));
        btnAceptar.addActionListener(e -> responderSolicitud(true));
        btnRechazar.addActionListener(e -> responderSolicitud(false));
        botones.add(btnAceptar);
        botones.add(btnRechazar);
        panelSolicitud.add(botones, BorderLayout.EAST);

        panelSolicitud.setVisible(false);
        return panelSolicitud;
    }

    private void responderSolicitud(boolean aceptar) {
        controlador.responderSolicitudUnion(modelo.getIdSolicitudUnion(), aceptar);
    }

    private static JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(new Color(200, 200, 205));
                } else if (getModel().isPressed()) {
                    g2.setColor(color.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(color.brighter());
                } else {
                    g2.setColor(color);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        boton.setFont(new Font("SansSerif", Font.BOLD, 15));
        boton.setPreferredSize(new Dimension(180, 44));
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return boton;
    }

    @Override
    public void update(IModeloLectura m) {
        SwingUtilities.invokeLater(() -> actualizar(m));
    }

    private void actualizar(IModeloLectura m) {
        if (tableroAbierto) {
            return;
        }
        int conectados = Math.max(0, m.getNumeroJugadores());
        lblJugadores.setText("Jugadores conectados: " + conectados + "/4");
        reconstruirJugadores(m, conectados);

        boolean esAdmin = m.getIdJugadorLocal() == 1;
        boolean haySolicitud = esAdmin && m.isSolicitudUnionPendiente();
        panelSolicitud.setVisible(haySolicitud);
        if (haySolicitud) {
            lblSolicitud.setText("Solicitud de "
                    + m.getNombreSolicitudUnion()
                    + " (avatar " + m.getAvatarSolicitudUnion() + ") quiere unirse.");
            lblSolicitud.setIcon(iconoAvatar(m.getAvatarSolicitudUnion(), 40));
        }
        boolean puedeIniciar = esAdmin
                && !m.isPartidaIniciada()
                && !haySolicitud
                && m.isConexionActiva()
                && conectados >= 2
                && conectados <= 4;
        btnIniciar.setVisible(esAdmin);
        btnIniciar.setEnabled(puedeIniciar);

        String estado = m.getMensajeEstado();
        if (estado == null || estado.isBlank()) {
            estado = "Esperando jugadores...";
        }
        if (haySolicitud) {
            estado = "Hay una solicitud para unirse. Acepta o rechaza antes de iniciar.";
        } else if (esAdmin && !m.isPartidaIniciada() && conectados >= 2 && conectados < 4) {
            estado = "Hay " + conectados + " jugadores. Puedes iniciar la partida (se pedirÃ¡ confirmaciÃ³n).";
        } else if (esAdmin && !m.isPartidaIniciada() && conectados < 2) {
            estado = "Esperando a que se conecten mÃ¡s jugadores (mÃ­nimo 2)...";
        }
        lblEstado.setText(estado);

        if (m.getVersionMensajeError() > versionMensajeErrorMostrada) {
            versionMensajeErrorMostrada = m.getVersionMensajeError();
            JOptionPane.showMessageDialog(this, m.getMensajeError(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }

        // Si el servidor pide confirmaciÃ³n al admin (caso raro) o la partida inicia, abrir tablero.
        if (m.getVersionSolicitudConfirmacion() > versionSolicitudConfirmacionMostrada) {
            versionSolicitudConfirmacionMostrada = m.getVersionSolicitudConfirmacion();
        }

        if (m.isPartidaIniciada()) {
            abrirTablero();
        }
    }

    /** Avatar del catálogo, recortado en círculo y escalado. */
    private static ImageIcon iconoAvatar(int avatarId, int lado) {
        BufferedImage imagen = AvataresCompartidos.obtener(avatarId);
        if (imagen == null) {
            return null;
        }
        BufferedImage circular = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = circular.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setClip(new Ellipse2D.Float(0, 0, lado, lado));
        g.drawImage(imagen, 0, 0, lado, lado, null);
        g.dispose();
        return new ImageIcon(circular);
    }

    private void reconstruirJugadores(IModeloLectura m, int conectados) {
        panelJugadores.removeAll();
        for (int i = 1; i <= 4; i++) {
            boolean ocupado = i <= conectados;
            JLabel tarjeta = new JLabel(
                    ocupado ? ("Jugador " + i + (i == 1 ? " (admin)" : "")) : "Lugar libre",
                    SwingConstants.CENTER);
            if (ocupado) {
                tarjeta.setIcon(iconoAvatar(m.getAvatarJugador(i), 48));
                tarjeta.setHorizontalTextPosition(SwingConstants.RIGHT);
                tarjeta.setVerticalTextPosition(SwingConstants.CENTER);
                tarjeta.setIconTextGap(12);
            }
            tarjeta.setOpaque(true);
            tarjeta.setBackground(ocupado ? new Color(255, 255, 255, 235) : new Color(255, 255, 255, 120));
            tarjeta.setForeground(new Color(40, 40, 40));
            tarjeta.setFont(new Font("SansSerif", Font.BOLD, 16));
            tarjeta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    BorderFactory.createEmptyBorder(16, 12, 16, 12)));
            panelJugadores.add(tarjeta);
        }
        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    private void abrirTablero() {
        if (tableroAbierto) {
            return;
        }
        tableroAbierto = true;
        modelo.removerObservador(this);
        dispose();
        JFrame tablero = MainJuego.crearVentana(controlador, modelo);
        tablero.setVisible(true);
    }

    private void salir() {
        if (tableroAbierto) {
            return;
        }
        modelo.removerObservador(this);
        if (alVolverInicio != null) {
            alVolverInicio.run();
        }
    }
}

