package org.presentacion.mvc;

import java.awt.Color;

public final class ColoresPerfil {
    private static final Color[] COLORES = {
        new Color(0x795548),
        new Color(0x78909C),
        new Color(0x8E24AA),
        new Color(0xEC407A),
        new Color(0xE53935),
        new Color(0xFB8C00),
        new Color(0xFDD835),
        new Color(0x43A047),
        new Color(0x00897B),
        new Color(0x039BE5),
        new Color(0x3949AB),
        new Color(0xA1887F)
    };

    private static final String[] NOMBRES = {
        "Marrón", "Azul gris", "Morado", "Rosa", "Rojo", "Naranja",
        "Amarillo", "Verde", "Turquesa", "Celeste", "Azul", "Café claro"
    };

    private ColoresPerfil() {
    }

    public static Color obtener(int id) {
        if (id < 1 || id > COLORES.length) {
            throw new IllegalArgumentException("El identificador de color no es válido.");
        }
        return COLORES[id - 1];
    }

    public static String nombre(int id) {
        if (id < 1 || id > NOMBRES.length) {
            throw new IllegalArgumentException("El identificador de color no es válido.");
        }
        return NOMBRES[id - 1];
    }
}
