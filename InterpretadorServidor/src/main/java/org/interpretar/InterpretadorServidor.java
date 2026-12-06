package org.interpretar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.UncheckedIOException;
import org.dominio.entidades.Ficha;
import org.dominio.entidades.Jugador;
import org.dominio.entidades.Sala;
import org.dominio.fachada.FachadaJuego;
import org.code_desc.CodeDesc;
import org.dtos.AsignacionJugadorDTO;
import org.dtos.resIniciarPartidaDTO;
import org.entrada.Receptor;
import org.entrada.ServidorTCP;

public final class InterpretadorServidor {
    private static final int PUERTO_PREDETERMINADO = 5000;
    private static final int CAPACIDAD_MAXIMA = 4;
    private static final int FICHAS_POR_JUGADOR = 4;

    private InterpretadorServidor() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 2) {
            throw new IllegalArgumentException("Uso: InterpretadorServidor [puerto].");
        }
        // Se acepta un solo argumento (puerto) o dos por compatibilidad,
        // usando siempre el último como puerto. El límite de conexiones es 4.
        int puerto = args.length == 0
                ? PUERTO_PREDETERMINADO
                : Integer.parseInt(args[args.length - 1]);

        Sala sala = new Sala("SALA-1");
        FachadaJuego fachada = new FachadaJuego(sala);
        int[] configuracion = {4, 1, 5};

        ServidorTCP servidor = new ServidorTCP(
                puerto,
                CAPACIDAD_MAXIMA,
                (idJugador, partidaIniciada) -> CodeDesc.objetoABytes(
                        new AsignacionJugadorDTO(
                                idJugador,
                                CAPACIDAD_MAXIMA,
                                partidaIniciada,
                                configuracion[0],
                                configuracion[1],
                                configuracion[2]))
        );

        Interpretador interpretador = new Interpretador(
                fachada,
                servidor::enviarATodos,
                (idJugador, bytes) -> {
                    try {
                        servidor.enviarAJugador(idJugador, bytes);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                },
                creada -> {
                    configuracion[0] = creada.getFichasPorJugador();
                    configuracion[1] = creada.getCasillasSegurasPorAla();
                    configuracion[2] = creada.getNumeroSalidaDado();
                },
                CAPACIDAD_MAXIMA,
                servidor::marcarPartidaIniciada
        );

        // La sala arranca vacía: cada jugador entra cuando su cliente se conecta.
        servidor.setAlConectarJugador(idJugador -> {
            sala.agregarJugador(crearJugador(idJugador));
            System.out.println("[InterpretadorServidor] Jugador " + idJugador
                    + " se unió a la sala. Total: " + sala.cantidadJugadores());
        });

        // Si un jugador se va, sale de la sala para no contarlo en el inicio.
        servidor.setAlDesconectarJugador(idJugador -> {
            sala.eliminarJugador(idJugador);
            System.out.println("[InterpretadorServidor] Jugador " + idJugador
                    + " salió de la sala. Total: " + sala.cantidadJugadores());
        });

        // Autoinicio del CU "Iniciar Partida" cuando la sala se llena con 4 jugadores.
        servidor.setAlLlenarseSala(() -> {
            resIniciarPartidaDTO inicio = fachada.iniciarPartidaAutomatica();
            if (!inicio.isExito()) {
                System.err.println("[InterpretadorServidor] No se pudo iniciar automáticamente: "
                        + inicio.getMensaje());
                return;
            }
            byte[] bytes = CodeDesc.objetoABytes(inicio);
            if (bytes != null) {
                servidor.enviarATodos(bytes);
            }
            servidor.marcarPartidaIniciada();
        });

        servidor.addObserver(new Receptor(interpretador::procesarEntrada));
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "Detener-ServidorTCP"));

        servidor.iniciar();
        System.out.println("[InterpretadorServidor] Partida lista en el puerto "
                + servidor.getPuertoEscucha() + ". Capacidad máxima: "
                + CAPACIDAD_MAXIMA + " jugadores.");
    }

    private static Jugador crearJugador(int idJugador) {
        List<Ficha> fichas = new ArrayList<>();
        for (int numeroFicha = 1; numeroFicha <= FICHAS_POR_JUGADOR; numeroFicha++) {
            fichas.add(new Ficha(idJugador * 10 + numeroFicha, null));
        }
        return new Jugador(idJugador, "Jugador " + idJugador, "Avatar" + idJugador, fichas);
    }
}
