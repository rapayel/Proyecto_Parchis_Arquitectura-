package org.interpretador.interpretadorcliente;

import cu_unirsepartida.interfaces.IConectorPartida;
import java.io.IOException;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ModeloJuego;

/**
 * Abre la conexión del CU Unirse a Partida con el InterpretadorCliente del
 * equipo. Se registra en META-INF/services para que la pantalla de inicio la
 * encuentre sin depender de este módulo.
 *
 * @author Dario
 */
public final class ConectorPartida implements IConectorPartida {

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
                System.err.println("[ConectorPartida] No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
