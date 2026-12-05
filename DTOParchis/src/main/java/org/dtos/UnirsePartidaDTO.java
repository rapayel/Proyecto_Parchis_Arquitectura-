package org.dtos;

public final class UnirsePartidaDTO implements IDTO {
    private static final long serialVersionUID = 1L;
    public static final int MAX_COLOR_ID = 32;

    private final String nombre;
    private final int avatarId;
    private final int colorId;

    public UnirsePartidaDTO(String nombre, int avatarId, int colorId) {
        this.nombre = nombre;
        this.avatarId = avatarId;
        this.colorId = colorId;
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
