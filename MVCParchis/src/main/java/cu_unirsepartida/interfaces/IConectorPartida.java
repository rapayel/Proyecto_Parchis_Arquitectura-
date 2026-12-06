package cu_unirsepartida.interfaces;

import java.io.IOException;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ModeloJuego;

/**
 * Abre y cierra la conexión con el servidor.
 *
 * MVCParchis no puede depender del módulo InterpretadorCliente (ese módulo ya
 * depende de MVCParchis), así que la implementación vive allá y se encuentra
 * en tiempo de ejecución con ServiceLoader.
 *
 * @author Dario
 */
public interface IConectorPartida {
    IInterpretadorCliente conectar(String host, int puerto, ModeloJuego modelo) throws IOException;

    void desconectar(IInterpretadorCliente interpretador);
}
