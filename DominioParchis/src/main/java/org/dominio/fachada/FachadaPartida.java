package org.dominio.fachada;

import java.util.ArrayList;
import java.util.List;
import org.dominio.entidades.EstadoPartida;
import org.dominio.entidades.Jugador;
import org.dominio.entidades.Partida;
import org.dominio.entidades.ResultadoUnirseDominio;
import org.dtos.AsignacionJugadorDTO;
import org.dtos.DatosPartidaDTO;
import org.dtos.JugadorSalaDTO;
import org.dtos.SolicitudUnirseDTO;

/**
 * Entrada al dominio antes de jugar: traduce entre los DTO y la Partida. Los
 * métodos son synchronized porque las conexiones y las solicitudes llegan de
 * hilos distintos.
 *
 * @author Equipo 1
 */
public class FachadaPartida implements IFachadaPartida {
    private final Partida partida;
    private IFachadaJuego fachadaJuego;

    public FachadaPartida(Partida partida) {
        if (partida == null) {
            throw new IllegalArgumentException("La partida es obligatoria.");
        }
        this.partida = partida;
    }

    @Override
    public synchronized DatosPartidaDTO obtenerDatosPartida() {
        return convertirADatosPartida();
    }

    @Override
    public synchronized AsignacionJugadorDTO unirsePartida(int idConexion, SolicitudUnirseDTO solicitud) {
        ResultadoUnirseDominio resultado = partida.agregarJugador(
                idConexion, solicitud.getNombre(), solicitud.getAvatar());
        if (resultado.partidaIniciada()) {
            fachadaJuego = new FachadaJuego(partida.getTablero());
        }
        return new AsignacionJugadorDTO(
                resultado.idJugador(),
                resultado.numeroJugadores(),
                resultado.partidaIniciada());
    }

    @Override
    public synchronized boolean retirarJugador(int idConexion) {
        return partida.retirarJugador(idConexion);
    }

    @Override
    public synchronized boolean isPartidaIniciada() {
        return partida.getEstado() == EstadoPartida.EN_CURSO;
    }

    @Override
    public synchronized IFachadaJuego obtenerFachadaJuego() {
        if (fachadaJuego == null) {
            throw new IllegalStateException("La partida todavía no inicia.");
        }
        return fachadaJuego;
    }

    private DatosPartidaDTO convertirADatosPartida() {
        List<JugadorSalaDTO> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugadores()) {
            jugadores.add(new JugadorSalaDTO(jugador.getId(), jugador.getNombre(), jugador.getAvatar()));
        }
        return new DatosPartidaDTO(
                partida.getEstado().name(),
                partida.getMaxJugadores(),
                partida.getConfiguracion().getFichasPorJugador(),
                partida.getConfiguracion().getCasillasSegurasPorAla(),
                partida.getConfiguracion().getNumeroParaSacarFicha(),
                jugadores);
    }
}
