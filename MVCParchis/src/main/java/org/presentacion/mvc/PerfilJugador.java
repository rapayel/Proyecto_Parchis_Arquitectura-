package org.presentacion.mvc;

import org.dtos.UnirsePartidaDTO;

public final class PerfilJugador {
    private final String nombre;
    private final int avatarId;
    private final int colorId;

    public PerfilJugador(String nombre, int avatarId, int colorId) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.trim().length() > 24) {
            throw new IllegalArgumentException("El nombre debe contener entre 1 y 24 caracteres.");
        }
        if (avatarId < 1 || avatarId > AvataresCompartidos.cantidad()
                || colorId < 1 || colorId > UnirsePartidaDTO.MAX_COLOR_ID) {
            throw new IllegalArgumentException("El avatar o color seleccionado no es válido.");
        }
        this.nombre = nombre.trim();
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
