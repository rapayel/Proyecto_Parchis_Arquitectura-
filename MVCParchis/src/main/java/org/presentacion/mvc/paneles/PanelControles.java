/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc.paneles;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.DatosCreacionPartida;
import org.presentacion.mvc.FrmCrearPartida;
import org.presentacion.mvc.FrmPerfilJugador;
import org.presentacion.mvc.PerfilJugador;
import org.presentacion.interfaces.IModeloLectura;

/**
 * 
 * @author Equipo 1
 */
public class PanelControles extends JPanel {
    private JButton btnLanzarDado;
    private JButton btnIniciarPartida;
    private ControladorJuego controlador;
    private ComponenteDado componenteDado;
    private final JLabel etiquetaEstado;
    private final JButton btnUnirse = new JButton("Unirse a la sala");
    private final JButton btnCrear = new JButton("Crear partida");
    private final JButton btnSolicitarInicio = new JButton("Solicitar inicio");
    private final JButton btnAceptarInicio = new JButton("Aceptar inicio");
    private final JButton btnRechazarInicio = new JButton("Rechazar");
    private final JButton btnAceptarUnion = new JButton("Aceptar solicitud");
    private final JButton btnRechazarUnion = new JButton("Rechazar solicitud");
    private final JPanel panelAccionesSala = new JPanel(new GridLayout(0, 1, 4, 4));
    private IModeloLectura modeloActual;

    public PanelControles(ControladorJuego controlador) {
        this.controlador = controlador;

        setLayout(new BorderLayout(15, 15));
        setOpaque(false);

        componenteDado = new ComponenteDado();
        this.add(componenteDado, BorderLayout.CENTER);

        btnLanzarDado = new JButton("Lanzar Dado") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(new Color(220, 100, 30));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 140, 0));
                } else if (!isEnabled()) {
                    g2.setColor(new Color(180, 180, 180));
                } else {
                    g2.setColor(new Color(245, 120, 20));
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                int anchoTexto = g2.getFontMetrics().stringWidth(getText());
                int altoTexto = g2.getFontMetrics().getAscent();
                g2.drawString(getText(), (getWidth() - anchoTexto) / 2, (getHeight() + altoTexto) / 2 - 3);

                g2.dispose();
            }
        };

        btnLanzarDado.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnLanzarDado.setPreferredSize(new Dimension(150, 45));
        btnLanzarDado.setContentAreaFilled(false);
        btnLanzarDado.setBorderPainted(false);
        btnLanzarDado.setFocusPainted(false);
        btnLanzarDado.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLanzarDado.setEnabled(false);

        btnLanzarDado.addActionListener(e -> {
            if (this.controlador != null) {
                this.controlador.lanzarDado();
            }
        });

        btnIniciarPartida = new JButton("Iniciar partida");
        btnIniciarPartida.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnIniciarPartida.setPreferredSize(new Dimension(150, 45));
        btnIniciarPartida.setFocusPainted(false);
        btnIniciarPartida.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIniciarPartida.setVisible(false);
        btnIniciarPartida.addActionListener(e -> {
            if (this.controlador != null) {
                this.controlador.iniciarPartida();
            }
        });

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelBoton.setOpaque(false);
        panelBoton.add(btnIniciarPartida);
        panelBoton.add(btnLanzarDado);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);
        etiquetaEstado = new JLabel("Conectando con el servidor...");
        etiquetaEstado.setHorizontalAlignment(JLabel.CENTER);
        panelInferior.add(etiquetaEstado, BorderLayout.NORTH);
        JPanel panelBotones = new JPanel(new BorderLayout(0, 5));
        panelBotones.setOpaque(false);
        panelBotones.add(panelAccionesSala, BorderLayout.NORTH);
        panelBotones.add(panelBoton, BorderLayout.SOUTH);
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        this.add(panelInferior, BorderLayout.SOUTH);

        panelAccionesSala.setOpaque(false);
        panelAccionesSala.add(btnUnirse);
        panelAccionesSala.add(btnCrear);
        panelAccionesSala.add(btnSolicitarInicio);
        panelAccionesSala.add(btnAceptarInicio);
        panelAccionesSala.add(btnRechazarInicio);
        panelAccionesSala.add(btnAceptarUnion);
        panelAccionesSala.add(btnRechazarUnion);
        btnUnirse.addActionListener(e -> {
            PerfilJugador perfil = FrmPerfilJugador.solicitarPerfil();
            if (perfil != null && controlador != null) {
                controlador.unirsePartida(perfil);
            }
        });
        btnCrear.addActionListener(e -> {
            DatosCreacionPartida datos = FrmCrearPartida.solicitarDatos();
            if (datos != null && controlador != null) {
                controlador.crearPartida(datos);
            }
        });
        btnSolicitarInicio.addActionListener(e -> {
            if (controlador != null) {
                controlador.solicitarInicio();
            }
        });
        btnAceptarInicio.addActionListener(e -> {
            if (controlador != null) {
                controlador.confirmarInicio(true);
            }
        });
        btnRechazarInicio.addActionListener(e -> {
            if (controlador != null) {
                controlador.confirmarInicio(false);
            }
        });
        btnAceptarUnion.addActionListener(e -> responderSolicitudUnion(true));
        btnRechazarUnion.addActionListener(e -> responderSolicitudUnion(false));
        actualizarAccionesSala(null);
    }

    public void setHabilitarBotonLanzar(boolean habilitar) {
        btnLanzarDado.setEnabled(habilitar);
    }

    public void setBotonIniciarVisible(boolean visible) {
        if (btnIniciarPartida.isVisible() != visible) {
            btnIniciarPartida.setVisible(visible);
            revalidate();
            repaint();
        }
    }

    public void setHabilitarBotonIniciar(boolean habilitar) {
        btnIniciarPartida.setEnabled(habilitar);
    }

    public void setCaraDado(int cara) {
        componenteDado.setCara(cara);
    }

    public void setEstado(String estado) {
        etiquetaEstado.setText(estado);
    }

    public void actualizarAccionesSala(IModeloLectura modelo) {
        modeloActual = modelo;
        boolean conectado = modelo != null && modelo.isConexionActiva();
        boolean registrado = modelo != null && modelo.isJugadorRegistrado();
        boolean solicitudEnviada = modelo != null && modelo.isSolicitudUnionEnviada();
        btnUnirse.setVisible(conectado && modelo.puedeSolicitarUnion());
        btnUnirse.setEnabled(!solicitudEnviada);
        btnUnirse.setText(solicitudEnviada ? "Solicitud enviada..." : "Solicitar unirse");
        btnCrear.setVisible(conectado && modelo.puedeCrearPartida());
        // En "Iniciar Partida" solo el administrador puede iniciar (botón Iniciar partida).
        btnSolicitarInicio.setVisible(false);
        boolean puedeConfirmar = conectado && registrado && modelo.isConfirmacionPendienteLocal();
        btnAceptarInicio.setVisible(puedeConfirmar);
        btnRechazarInicio.setVisible(puedeConfirmar);
        boolean puedeResolverUnion = conectado
                && modelo.isSolicitudUnionPendiente()
                && modelo.getIdJugadorLocal() == modelo.getIdAnfitrion();
        btnAceptarUnion.setVisible(puedeResolverUnion);
        btnRechazarUnion.setVisible(puedeResolverUnion);
        btnAceptarUnion.setText("Aceptar solicitud");
        panelAccionesSala.setVisible(
                btnUnirse.isVisible()
                || btnCrear.isVisible()
                || btnSolicitarInicio.isVisible()
                || puedeConfirmar
                || puedeResolverUnion);
        revalidate();
        repaint();
    }

    private void responderSolicitudUnion(boolean aceptar) {
        if (controlador != null && modeloActual != null) {
            controlador.responderSolicitudUnion(
                    modeloActual.getIdSolicitudUnion(),
                    aceptar);
        }
    }

    private class ComponenteDado extends JPanel {
        private int caraActual = 1;

        public ComponenteDado() {
            setOpaque(false);
            setPreferredSize(new Dimension(110, 110));
        }

        public void setCara(int cara) {
            if (cara >= 1 && cara <= 6) {
                this.caraActual = cara;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int ancho = getWidth();
            int alto = getHeight();
            int tamanoDado = Math.min(ancho, alto) - 20;

            if (tamanoDado <= 0) {
                g2.dispose();
                return;
            }

            int x = (ancho - tamanoDado) / 2;
            int y = (alto - tamanoDado) / 2;

            RoundRectangle2D dado = new RoundRectangle2D.Float(x, y, tamanoDado, tamanoDado, 20, 20);
            g2.setColor(Color.WHITE);
            g2.fill(dado);

            g2.setColor(new Color(180, 180, 180));
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(dado);

            g2.setColor(new Color(30, 30, 30));
            int radioPunto = tamanoDado / 8;

            int xIzq = x + tamanoDado / 4;
            int xCentro = x + tamanoDado / 2;
            int xDer = x + (tamanoDado * 3) / 4;

            int ySup = y + tamanoDado / 4;
            int yCentro = y + tamanoDado / 2;
            int yInf = y + (tamanoDado * 3) / 4;

            switch (caraActual) {
                case 1 -> dibujarPunto(g2, xCentro, yCentro, radioPunto);
                case 2 -> {
                    dibujarPunto(g2, xIzq, ySup, radioPunto);
                    dibujarPunto(g2, xDer, yInf, radioPunto);
                }
                case 3 -> {
                    dibujarPunto(g2, xIzq, ySup, radioPunto);
                    dibujarPunto(g2, xCentro, yCentro, radioPunto);
                    dibujarPunto(g2, xDer, yInf, radioPunto);
                }
                case 4 -> {
                    dibujarPunto(g2, xIzq, ySup, radioPunto);
                    dibujarPunto(g2, xDer, ySup, radioPunto);
                    dibujarPunto(g2, xIzq, yInf, radioPunto);
                    dibujarPunto(g2, xDer, yInf, radioPunto);
                }
                case 5 -> {
                    dibujarPunto(g2, xIzq, ySup, radioPunto);
                    dibujarPunto(g2, xDer, ySup, radioPunto);
                    dibujarPunto(g2, xCentro, yCentro, radioPunto);
                    dibujarPunto(g2, xIzq, yInf, radioPunto);
                    dibujarPunto(g2, xDer, yInf, radioPunto);
                }
                case 6 -> {
                    dibujarPunto(g2, xIzq, ySup, radioPunto);
                    dibujarPunto(g2, xDer, ySup, radioPunto);
                    dibujarPunto(g2, xIzq, yCentro, radioPunto);
                    dibujarPunto(g2, xDer, yCentro, radioPunto);
                    dibujarPunto(g2, xIzq, yInf, radioPunto);
                    dibujarPunto(g2, xDer, yInf, radioPunto);
                }
            }
            g2.dispose();
        }

        private void dibujarPunto(Graphics2D g2, int x, int y, int radio) {
            g2.fillOval(x - radio / 2, y - radio / 2, radio, radio);
        }
    }
}