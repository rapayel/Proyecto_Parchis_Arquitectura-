package cu_iniciarpartida.modelo;

import cu_iniciarpartida.interfaces.IModeloLecturaIniciarPartida;
import cu_iniciarpartida.interfaces.ObservadorIniciarPartida;
import org.presentacion.mvc.ModeloJuego;

/**
 * Modelo del caso de uso Iniciar Partida.
 *
 * Extiende ModeloJuego para reutilizar el mismo estado que ya recibe las
 * respuestas del servidor (solicitud de confirmación / partida iniciada) y
 * exponer solo la información que necesita este caso de uso.
 */
public final class ModeloIniciarPartida extends ModeloJuego implements IModeloLecturaIniciarPartida {

    @Override
    public int getIdJugadorTurnoAct() {
        return getIdJugadorTurnoActual();
    }

    @Override
    public void registrarObservador(ObservadorIniciarPartida observador) {
        if (observador != null) {
            super.registrarObservador(modelo -> observador.update(this));
        }
    }
}
