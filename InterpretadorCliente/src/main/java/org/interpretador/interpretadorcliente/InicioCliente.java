package org.interpretador.interpretadorcliente;

import inicio.InicioJuego;

/**
 * Ejecuta la pantalla de inicio desde este módulo.
 *
 * inicio.InicioJuego vive en MVCParchis, que no conoce a InterpretadorCliente.
 * Corriéndolo desde aquí, la conexión (ConectorPartida) queda disponible para
 * los casos de uso que necesitan red, como Unirse a Partida.
 *
 * @author Dario
 */
public final class InicioCliente {

    private InicioCliente() {
    }

    public static void main(String[] args) {
        InicioJuego.main(args);
    }
}
