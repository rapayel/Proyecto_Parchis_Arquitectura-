package org.presentacion.interfaces;

public interface IInterpretadorCliente {
    void solicitarLanzarDado();
    void solicitarSeleccionarFicha(int idFicha);
    void solicitarUnirsePartida(String nombre, int avatarId, int colorId);
    void solicitarCrearPartida(
            String nombre,
            int avatarId,
            int colorId,
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroSalidaDado);
    void responderSolicitudUnion(int idJugador, boolean aceptar);
    void solicitarInicio();
    void confirmarInicio(boolean aceptar);

    /** CU Iniciar Partida: el administrador solicita el inicio. */
    void solicitarIniciarPartida();

    /** CU Iniciar Partida: un jugador responde "listo" a la confirmación. */
    void enviarRespuestaConfirmacion(boolean listo);
}
