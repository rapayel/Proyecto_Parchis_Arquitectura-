package cu_crearpartida.interfaces;

import java.io.IOException;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ModeloJuego;

/**
 * Abre y cierra la conexión con el servidor para este caso de uso.
 *
 * La implementación vive en el módulo InterpretadorCliente y se localiza con
 * ServiceLoader, para que MVCParchis no dependa de ese módulo.
 */
public interface IConectorCrearPartida {

    IInterpretadorCliente conectar(String host, int puerto, ModeloJuego modelo) throws IOException;

    void desconectar(IInterpretadorCliente interpretador);
}
