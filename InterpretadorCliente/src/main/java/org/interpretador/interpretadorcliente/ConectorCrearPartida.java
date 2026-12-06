package org.interpretador.interpretadorcliente;

import cu_crearpartida.interfaces.IConectorCrearPartida;
import java.io.IOException;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ModeloJuego;

/**
 * Conector del CU Crear Partida.
 *
 * Se registra en META-INF/services para que MVCParchis pueda abrir la
 * conexión sin depender de este módulo.
 */
public final class ConectorCrearPartida implements IConectorCrearPartida {

    @Override
    public IInterpretadorCliente conectar(String host, int puerto, ModeloJuego modelo) throws IOException {
        return new InterpretadorCliente(modelo, host, puerto);
    }

    @Override
    public void desconectar(IInterpretadorCliente interpretador) {
        if (interpretador instanceof AutoCloseable conexion) {
            try {
                conexion.close();
            } catch (Exception e) {
                System.err.println("[ConectorCrearPartida] No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
