package org.interpretar;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import java.io.UncheckedIOException;
import org.code_desc.CodeDesc;
import org.dominio.fachada.IFachadaJuego;
import org.dominio.fachada.IFachadaPartida;
import org.dtos.AsignacionJugadorDTO;
import org.dtos.DatosPartidaDTO;
import org.dtos.ErrorJuegoDTO;
import org.dtos.IDTO;
import org.dtos.JugadorSalaDTO;
import org.dtos.LanzarDadoDTO;
import org.dtos.SeleccionarFichaDTO;
import org.dtos.SolicitudUnirseDTO;

public class Interpretador {
    private final IFachadaPartida fachadaPartida;
    private IFachadaJuego fachadaJuego;
    private final Consumer<byte[]> difusor;
    private final BiConsumer<Integer, byte[]> enviador;
    private final Set<Integer> conexionesInscritas = new HashSet<>();

    public Interpretador(
            IFachadaPartida fachadaPartida,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviador) {
        if (fachadaPartida == null || difusor == null || enviador == null) {
            throw new IllegalArgumentException("La fachada y los canales de respuesta son obligatorios.");
        }
        this.fachadaPartida = fachadaPartida;
        this.difusor = difusor;
        this.enviador = enviador;
    }

    /**
     * Mensaje que recibe un cliente al conectarse: los datos de la partida.
     * No es synchronized porque solo consulta a la fachada, que ya lo es.
     */
    public byte[] crearBienvenida(int idConexion) {
        return CodeDesc.objetoABytes(fachadaPartida.obtenerDatosPartida());
    }

    /**
     * Mensaje que recibe un cliente cuando ya no hay lugar para conectarse.
     */
    public byte[] crearRechazo() {
        String motivo = fachadaPartida.isPartidaIniciada()
                ? "La partida ya inició."
                : "La sala está llena.";
        return CodeDesc.objetoABytes(new ErrorJuegoDTO(motivo));
    }

    public synchronized void procesarEntrada(int idJugadorAsignado, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            enviarError(idJugadorAsignado, "La solicitud no contiene datos.");
            return;
        }

        IDTO solicitud;
        try {
            solicitud = CodeDesc.bytesAObjeto(bytes);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            enviarError(idJugadorAsignado, e.getMessage());
            return;
        }
        if (solicitud == null) {
            enviarError(idJugadorAsignado, "No se pudo reconstruir el DTO de la solicitud.");
            return;
        }

        try {
            if (solicitud instanceof SolicitudUnirseDTO solicitudUnirse) {
                atenderSolicitudUnirse(idJugadorAsignado, solicitudUnirse);
            } else {
                atenderJugada(idJugadorAsignado, solicitud);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            enviarError(idJugadorAsignado, e.getMessage());
        }
    }

    /**
     * Retira de la sala a un jugador que se desconectó y avisa a los demás.
     */
    public synchronized void procesarDesconexion(int idConexion) {
        conexionesInscritas.remove(idConexion);
        if (fachadaPartida.retirarJugador(idConexion)) {
            difundir(fachadaPartida.obtenerDatosPartida());
        }
    }

    private void atenderSolicitudUnirse(int idConexion, SolicitudUnirseDTO solicitud) {
        AsignacionJugadorDTO asignacion = fachadaPartida.unirsePartida(idConexion, solicitud);
        conexionesInscritas.add(idConexion);
        enviarA(idConexion, asignacion);

        DatosPartidaDTO sala = fachadaPartida.obtenerDatosPartida();
        difundir(sala);

        if (asignacion.isPartidaIniciada()) {
            fachadaJuego = fachadaPartida.obtenerFachadaJuego();
            for (JugadorSalaDTO jugador : sala.getJugadores()) {
                enviarA(jugador.getIdJugador(), new AsignacionJugadorDTO(
                        jugador.getIdJugador(), asignacion.getNumeroJugadores(), true));
            }
        }
    }

    private void atenderJugada(int idConexion, IDTO solicitud) {
        if (fachadaJuego == null) {
            throw new IllegalStateException("La partida todavía no inicia.");
        }
        if (!conexionesInscritas.contains(idConexion)) {
            throw new IllegalStateException("No estás inscrito en esta partida.");
        }

        if (solicitud instanceof LanzarDadoDTO lanzarDado) {
            validarJugadorAsignado(idConexion, lanzarDado.getIdJugador());
            difundir(fachadaJuego.lanzarDado(lanzarDado));
        } else if (solicitud instanceof SeleccionarFichaDTO seleccionarFicha) {
            validarJugadorAsignado(idConexion, seleccionarFicha.getIdJugador());
            difundir(fachadaJuego.seleccionarFicha(seleccionarFicha));
        } else {
            throw new IllegalArgumentException(
                    "Tipo de DTO de solicitud no soportado: " + solicitud.getClass().getName());
        }
    }

    private void difundir(IDTO dto) {
        byte[] bytes = CodeDesc.objetoABytes(dto);
        if (bytes == null) {
            throw new IllegalStateException("No se pudo crear la respuesta de la solicitud.");
        }
        difusor.accept(bytes);
    }

    private void enviarA(int idJugador, IDTO dto) {
        try {
            enviador.accept(idJugador, CodeDesc.objetoABytes(dto));
        } catch (UncheckedIOException e) {
            // Si ese cliente ya se fue, los demás deben recibir su aviso de todos modos.
            System.err.println("[Interpretador] No se pudo responder al jugador "
                    + idJugador + ": " + e.getMessage());
        }
    }

    private void enviarError(int idJugador, String mensaje) {
        enviarA(idJugador, new ErrorJuegoDTO(mensaje));
    }

    private void validarJugadorAsignado(int jugadorAsignado, int jugadorSolicitado) {
        if (jugadorAsignado != jugadorSolicitado) {
            throw new IllegalArgumentException(
                    "La conexión pertenece al jugador " + jugadorAsignado
                    + ", no al jugador " + jugadorSolicitado + ".");
        }
    }
}
