package org.dtos;

public final class SolicitudUnionDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int idJugador;
    private final String nombre;
    private final int avatarId;
    private final int colorId;

    public SolicitudUnionDTO(int idJugador, String nombre, int avatarId, int colorId) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.avatarId = avatarId;
        this.colorId = colorId;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAvatarId() {
        return avatarId;
    }

    public int getColorId() {
        return colorId;
    }
}
