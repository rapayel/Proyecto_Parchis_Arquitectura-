package org.dtos;

public final class ConfirmarInicioDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final boolean aceptar;

    public ConfirmarInicioDTO(boolean aceptar) {
        this.aceptar = aceptar;
    }

    public boolean isAceptar() {
        return aceptar;
    }
}
