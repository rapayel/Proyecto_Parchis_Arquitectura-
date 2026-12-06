package org.presentacion.interfaces;

public interface IInterpretadorCliente {
    void solicitarLanzarDado();
    void solicitarSeleccionarFicha(int idFicha);
    void solicitarIniciarPartida();
    void enviarRespuestaConfirmacion(boolean listo);
}
