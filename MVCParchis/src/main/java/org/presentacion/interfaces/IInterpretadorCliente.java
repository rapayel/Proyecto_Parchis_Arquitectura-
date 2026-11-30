package org.presentacion.interfaces;

public interface IInterpretadorCliente {
    void conectar(String host, int puerto);
    void solicitarUnirse(String nombre, String avatar);
    void cancelar();
    void solicitarLanzarDado();
    void solicitarSeleccionarFicha(int idFicha);
}
