/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.presentacion.mvc;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Image;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;
import org.presentacion.mvc.paneles.PanelControles;
import org.presentacion.mvc.paneles.PanelJugador;
import org.presentacion.mvc.paneles.PanelTablero;

/**
 * 
 * @author Equipo 1
 */
public class FrmTableroJuego extends JFrame implements Observador {
    private ControladorJuego controlador;
    private PanelTablero panelTablero;
    private PanelControles panelControles;
    private PanelJugador[] panelesJugadores;
    private int idJugadorHumano = -1;
    private boolean mensajeGanadorMostrado;
    private long versionMensajeErrorMostrada;

    public FrmTableroJuego(
            ControladorJuego controlador, 
            IModeloLectura modelo,
            PanelTablero panelTablero,
            PanelControles panelControles,
            PanelJugador[] panelesJugadores) {

        this.controlador = controlador;
        this.panelTablero = panelTablero;
        this.panelControles = panelControles;
        this.panelesJugadores = panelesJugadores;

        this.panelTablero.setControlador(controlador);

        modelo.registrarObservador(this);

        this.setTitle("Juego de Parchís");
        
        PanelFondo panelPrincipal = new PanelFondo("/fondoparchis.png");
        panelPrincipal.setLayout(new BorderLayout(5, 5));
        this.setContentPane(panelPrincipal);

        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelNorte.setOpaque(false);
        if (panelesJugadores.length > 0) panelNorte.add(this.panelesJugadores[0]);
        if (panelesJugadores.length > 1) panelNorte.add(this.panelesJugadores[1]);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelSur.setOpaque(false);
        if (panelesJugadores.length > 2) panelSur.add(this.panelesJugadores[2]);
        if (panelesJugadores.length > 3) panelSur.add(this.panelesJugadores[3]);

        JPanel panelEste = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        panelEste.setOpaque(false);
        panelEste.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        panelEste.add(this.panelControles);

        panelPrincipal.add(panelNorte, BorderLayout.NORTH);
        panelPrincipal.add(this.panelTablero, BorderLayout.CENTER);
        panelPrincipal.add(panelSur, BorderLayout.SOUTH);
        panelPrincipal.add(panelEste, BorderLayout.EAST);

        actualizarVistaPrivado(modelo);
    }

    @Override
    public void update(IModeloLectura modelo) {
        actualizarVistaPrivado(modelo);
    }

    private void actualizarVistaPrivado(IModeloLectura modelo) {
        if (modelo.getIdJugadorLocal() > 0) {
            idJugadorHumano = modelo.getIdJugadorLocal();
            panelTablero.setIdJugadorHumano(idJugadorHumano);
            setTitle("Juego de Parchís - Jugador " + idJugadorHumano);
        }
        if (modelo.getNumeroJugadores() > 0) {
            panelTablero.setNumeroJugadores(modelo.getNumeroJugadores());
            for (int i = 0; i < panelesJugadores.length; i++) {
                int idJugador = i + 1;
                panelesJugadores[i].setNombreJugador(modelo.getNombreJugador(idJugador));
                panelesJugadores[i].setAvatar(
                        MainJuego.cargarAvatar(modelo.getAvatarJugador(idJugador)));
                panelesJugadores[i].setColorJugador(
                        ColoresPerfil.obtener(modelo.getColorJugador(idJugador)));
                panelTablero.setColorJugador(
                        idJugador,
                        ColoresPerfil.obtener(modelo.getColorJugador(idJugador)));
                panelesJugadores[i].setVisible(i < modelo.getNumeroJugadores());
            }
        }
        panelTablero.configurarTablero(
                modelo.getFichasPorJugador(),
                modelo.getCasillasSegurasPorAla(),
                modelo.getNumeroSalidaDado());
        int turnoActual = modelo.getIdJugadorTurnoActual();

        for (PanelJugador pj : panelesJugadores) {
            pj.setEsTurnoActivo(pj.getIdJugador() == turnoActual);
        }

        int valorDado = modelo.getValorDado();
        if (valorDado >= 1 && valorDado <= 6) {
            panelControles.setCaraDado(valorDado);
        }
        
        boolean esTurnoJugadorHumano = idJugadorHumano > 0 && turnoActual == idJugadorHumano;
        boolean puedeLanzar = esTurnoJugadorHumano
                && !modelo.isDadoLanzadoEnTurno()
                && !modelo.isSolicitudPendiente()
                && modelo.isPartidaIniciada()
                && modelo.isConexionActiva()
                && !modelo.isJuegoTerminado();
        panelControles.setHabilitarBotonLanzar(puedeLanzar);
        panelControles.setEstado(modelo.getMensajeEstado());
        panelControles.actualizarAccionesSala(modelo);
        panelTablero.setAccionesHabilitadas(
                esTurnoJugadorHumano
                && modelo.isDadoLanzadoEnTurno()
                && !modelo.isSolicitudPendiente()
                && modelo.isConexionActiva()
                && !modelo.isJuegoTerminado());

        int idFichaRegresada = modelo.getIdFichaRegresada();
        if (idFichaRegresada != -1) {
            panelTablero.moverFicha(modelo.getIdJugadorUltimaJugada(), idFichaRegresada, -1);
        }
        int idFichaCapturada = modelo.getIdFichaCapturada();
        if (idFichaCapturada != -1) {
            panelTablero.moverFicha(modelo.getIdJugadorFichaCapturada(), idFichaCapturada, -1);
        }
        if (modelo.getIdFichaSeleccionada() != -1) {
            panelTablero.moverFicha(
                modelo.getIdJugadorUltimaJugada(),
                modelo.getIdFichaSeleccionada(),
                modelo.getPosicionFicha()
            );
        }
        panelTablero.setJuegoTerminado(modelo.isJuegoTerminado());
        int[] idsClasificacion = modelo.getIdsClasificacionFinal();
        int[] puntosClasificacion = modelo.getPuntosClasificacionFinal();
        if (modelo.isJuegoTerminado()
                && idsClasificacion.length > 0
                && !mensajeGanadorMostrado) {
            mensajeGanadorMostrado = true;
            StringBuilder mensajeFinal = new StringBuilder()
                    .append("¡")
                    .append(modelo.getNombreJugador(modelo.getIdJugadorGanador()))
                    .append(" ganó la partida!\n\nClasificación final:\n");
            for (int i = 0; i < idsClasificacion.length; i++) {
                mensajeFinal.append(i + 1)
                        .append(". ")
                        .append(modelo.getNombreJugador(idsClasificacion[i]))
                        .append(" — ")
                        .append(puntosClasificacion[i])
                        .append(" puntos\n");
            }
            JOptionPane.showMessageDialog(
                    this,
                    mensajeFinal.toString(),
                    "Fin de la partida",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        if (modelo.getVersionMensajeError() > versionMensajeErrorMostrada) {
            versionMensajeErrorMostrada = modelo.getVersionMensajeError();
            JOptionPane.showMessageDialog(
                    this,
                    modelo.getMensajeError(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
        panelTablero.repaint();
    }

    private class PanelFondo extends JPanel {
        private Image imagenFondo;

        public PanelFondo(String rutaImagen) {
            try {
                this.imagenFondo = ImageIO.read(getClass().getResource(rutaImagen));
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("No se pudo cargar la imagen de fondo: " + rutaImagen);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (imagenFondo != null) {
                g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}