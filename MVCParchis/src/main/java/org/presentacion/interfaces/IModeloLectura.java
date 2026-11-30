/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.presentacion.interfaces;

import java.util.List;
import org.dtos.DatosPartidaDTO;

/**
 *
 * @author Equipo 1
 */
public interface IModeloLectura {
    void registrarObservador(Observador o);
    void removerObservador(Observador o);
    void notificarObservadores();

    EstadoUnion getEstadoUnion();
    DatosPartidaDTO getDatosPartida();
    List<String> getAvataresOcupados();
    
    int getValorDado();
    boolean puedeVolverATirar();
    boolean puedeSacarFicha();
    boolean tieneMovimientoValido();
    
    int getIdFichaSeleccionada();
    int getPosicionFicha();
    boolean isCapturo();
    boolean isLlegoAMeta();
    boolean isCambioTurno();

    int getIdJugadorTurnoActual();
    boolean isDadoLanzadoEnTurno();
    int getIdJugadorUltimaJugada();
    int getIdFichaRegresada();
    int getIdJugadorFichaCapturada();
    int getIdFichaCapturada();
    boolean isJuegoTerminado();
    int getIdJugadorGanador();
    int getIdJugadorLocal();
    int getNumeroJugadores();
    boolean isPartidaIniciada();
    boolean isConexionActiva();
    boolean isSolicitudPendiente();
    String getMensajeEstado();
    String getMensajeError();
    long getVersionMensajeError();
}