package org.dominio.fachada;

import org.dtos.AsignacionJugadorDTO;
import org.dtos.DatosPartidaDTO;
import org.dtos.SolicitudUnirseDTO;

/**
 *
 * @author Equipo 1
 */
public interface IFachadaPartida {
    DatosPartidaDTO obtenerDatosPartida();
    AsignacionJugadorDTO unirsePartida(int idConexion, SolicitudUnirseDTO solicitud);
    boolean retirarJugador(int idConexion);
    boolean isPartidaIniciada();
    IFachadaJuego obtenerFachadaJuego();
}
