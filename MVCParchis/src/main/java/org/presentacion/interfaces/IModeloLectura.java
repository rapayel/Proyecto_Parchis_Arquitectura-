/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package org.presentacion.interfaces;

/**
 *
 * @author Equipo 1
 */
public interface IModeloLectura {
    void registrarObservador(Observador o);
    void removerObservador(Observador o);
    void notificarObservadores();
    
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
    int[] getIdsClasificacionFinal();
    int[] getPuntosClasificacionFinal();
    int getIdJugadorLocal();
    int getNumeroJugadores();
    int getFichasPorJugador();
    int getCasillasSegurasPorAla();
    int getNumeroSalidaDado();
    boolean isPartidaIniciada();
    boolean isConexionActiva();
    boolean isSolicitudPendiente();
    String getMensajeEstado();
    String getMensajeError();
    long getVersionMensajeError();
    boolean isJugadorRegistrado();
    boolean isJugadorRegistrado(int idJugador);
    boolean isSolicitudUnionEnviada();
    boolean isConfigurada();
    int getIdAnfitrion();
    boolean isSolicitudUnionPendiente();
    int getIdSolicitudUnion();
    String getNombreSolicitudUnion();
    int getAvatarSolicitudUnion();
    int getColorSolicitudUnion();
    boolean isInicioPendiente();
    int getSolicitanteInicio();
    boolean isConfirmacionPendienteLocal();
    boolean puedeCrearPartida();
    boolean puedeSolicitarUnion();
    boolean puedeSolicitarInicio();
    String getNombreJugador(int idJugador);
    int getAvatarJugador(int idJugador);
    int getColorJugador(int idJugador);

    /** Versión de la solicitud de confirmación del CU Iniciar Partida. */
    int getVersionSolicitudConfirmacion();
}