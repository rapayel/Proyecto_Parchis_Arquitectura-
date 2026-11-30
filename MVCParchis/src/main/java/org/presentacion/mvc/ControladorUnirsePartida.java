package org.presentacion.mvc;

import org.presentacion.interfaces.IInterpretadorCliente;

/**
 *
 * @author Dario
 */
public class ControladorUnirsePartida {
    private final IInterpretadorCliente interpretador;

    public ControladorUnirsePartida(IInterpretadorCliente interpretador) {
        if (interpretador == null) {
            throw new IllegalArgumentException("El intérprete cliente es obligatorio.");
        }
        this.interpretador = interpretador;
    }

    public void buscarPartida(String host, int puerto) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Escribe la dirección del servidor.");
        }
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
        }
        interpretador.conectar(host.trim(), puerto);
    }

    public void solicitarUnirse(String nombre, String avatar) {
        interpretador.solicitarUnirse(nombre, avatar);
    }

    public void cancelar() {
        interpretador.cancelar();
    }

    /**
     * Crea el controlador del tablero, que usa la misma conexión.
     */
    ControladorJuego crearControladorJuego() {
        return new ControladorJuego(interpretador);
    }
}
