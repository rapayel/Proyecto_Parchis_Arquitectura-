package org.dtos;

public final class ResultadoSolicitudUnionDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int idJugador;
    private final boolean aceptada;

    public ResultadoSolicitudUnionDTO(int idJugador, boolean aceptada) {
        this.idJugador = idJugador;
        this.aceptada = aceptada;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public boolean isAceptada() {
        return aceptada;
    }
}
