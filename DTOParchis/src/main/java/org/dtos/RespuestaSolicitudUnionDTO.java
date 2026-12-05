package org.dtos;

public final class RespuestaSolicitudUnionDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int idJugador;
    private final boolean aceptar;

    public RespuestaSolicitudUnionDTO(int idJugador, boolean aceptar) {
        this.idJugador = idJugador;
        this.aceptar = aceptar;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public boolean isAceptar() {
        return aceptar;
    }
}
