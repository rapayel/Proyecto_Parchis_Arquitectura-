package org.dominio.red;

import java.util.List;
import org.dominio.entidades.Jugador;
import org.dtos.resIniciarPartidaDTO;

/**
 * Contrato de red para el CU Iniciar Partida (según diagrama).
 * La implementación real del proyecto usa ServidorTCP + InterpretadorServidor.
 */
public interface RedPartida {
    void solicitarConfirmacion(List<Jugador> jugadores);

    void enviarRespuesta(boolean respuesta);

    void sincronizarInicioPartida(resIniciarPartidaDTO dto);

    void cancelarPartidaActLobby();
}
