package org.interpretar;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.atomic.AtomicReference;
import org.dominio.entidades.ConfiguracionPartida;
import org.dominio.entidades.Partida;
import org.dominio.fachada.FachadaPartida;
import org.entrada.Receptor;
import org.entrada.ServidorTCP;

public final class InterpretadorServidor {
    private static final int PUERTO_PREDETERMINADO = 5000;
    private static final int NUMERO_PARA_SACAR_FICHA = 5;
    private static final int CASILLAS_SEGURAS_POR_ALA = 1;
    private static final int NUMERO_JUGADORES_PREDETERMINADO = 4;
    private static final int FICHAS_POR_JUGADOR = 4;

    private InterpretadorServidor() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 2) {
            throw new IllegalArgumentException("Uso: InterpretadorServidor [jugadores 2-4] [puerto].");
        }
        int numeroJugadores = args.length == 0
                ? NUMERO_JUGADORES_PREDETERMINADO
                : Integer.parseInt(args[0]);
        int puerto = args.length < 2 ? PUERTO_PREDETERMINADO : Integer.parseInt(args[1]);
        if (numeroJugadores < 2 || numeroJugadores > 4) {
            throw new IllegalArgumentException("La partida requiere entre 2 y 4 jugadores.");
        }

        // El intérprete y el servidor se necesitan uno al otro: la referencia
        // permite crear primero el intérprete y darle después el servidor.
        AtomicReference<ServidorTCP> referenciaServidor = new AtomicReference<>();
        Interpretador interpretador = new Interpretador(
                new FachadaPartida(crearPartida(numeroJugadores)),
                bytes -> referenciaServidor.get().enviarATodos(bytes),
                (idJugador, bytes) -> {
                    try {
                        referenciaServidor.get().enviarAJugador(idJugador, bytes);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
        );
        ServidorTCP servidor = new ServidorTCP(
                puerto,
                numeroJugadores,
                interpretador::crearBienvenida,
                interpretador::crearRechazo
        );
        referenciaServidor.set(servidor);
        servidor.addObserver(new Receptor(interpretador::procesarEntrada));
        servidor.setManejadorDesconexion(interpretador::procesarDesconexion);
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "Detener-ServidorTCP"));

        servidor.iniciar();
        System.out.println("[InterpretadorServidor] Partida lista en el puerto "
                + servidor.getPuertoEscucha() + " para " + numeroJugadores + " jugadores.");
    }

    private static Partida crearPartida(int numeroJugadores) {
        ConfiguracionPartida configuracion = new ConfiguracionPartida(
                FICHAS_POR_JUGADOR, CASILLAS_SEGURAS_POR_ALA, NUMERO_PARA_SACAR_FICHA);
        return new Partida(configuracion, numeroJugadores);
    }
}
