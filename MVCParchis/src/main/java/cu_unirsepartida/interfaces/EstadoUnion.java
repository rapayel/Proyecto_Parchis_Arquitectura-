package cu_unirsepartida.interfaces;

/**
 * Etapas por las que pasa el cliente al unirse a una partida.
 *
 * @author Dario
 */
public enum EstadoUnion {
    SIN_CONEXION,
    CONECTANDO,
    PARTIDA_ENCONTRADA,
    SOLICITUD_ENVIADA,
    EN_SALA,
    RECHAZADA,
    PARTIDA_INICIADA,
    ERROR_CONEXION
}
