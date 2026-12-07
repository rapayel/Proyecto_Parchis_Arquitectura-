package cu_iniciarpartida.vistas;

import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.ModeloJuego;

/**
 * Ensamblador simple de la sala de espera del CU Iniciar Partida.
 * Reutiliza el ModeloJuego/ControladorJuego reales para no duplicar lógica.
 */
public final class SalaEspera {

    private SalaEspera() {
    }

    public static FrmSalaEspera crear(
            ModeloJuego modelo,
            IInterpretadorCliente interpretadorCliente,
            Runnable alVolverInicio) {
        ControladorJuego controladorJuego = new ControladorJuego(interpretadorCliente);
        return new FrmSalaEspera(modelo, controladorJuego, alVolverInicio);
    }
}
