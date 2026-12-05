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
        new Color(0xA1887F),
        new Color(0x9CCC65),
        new Color(0xA5D6A7),
        new Color(0x00A86B),
        new Color(0x827717),
        new Color(0x80CBC4),
        new Color(0x00BCD4),
        new Color(0x64B5F6),
        new Color(0x0D47A1),
        new Color(0x1A237E),
        new Color(0xB39DDB),
        new Color(0x673AB7),
        new Color(0xCE93D8),
        new Color(0xC2185B),
        new Color(0xAD1457),
        new Color(0xFF7043),
        new Color(0xFFAB91),
        new Color(0xFFC107),
        new Color(0xA67C00),
        new Color(0x455A64),
        new Color(0xCFD8DC)
    };

    private static final String[] NOMBRES = {
        "Marrón", "Azul gris", "Morado", "Rosa", "Rojo", "Naranja",
        "Amarillo", "Verde", "Turquesa", "Celeste", "Azul", "Café claro",
        "Verde lima", "Verde menta", "Verde esmeralda", "Verde oliva",
        "Turquesa claro", "Cian", "Azul cielo", "Azul marino",
        "Índigo oscuro", "Lavanda", "Violeta", "Lila", "Magenta",
        "Fucsia oscuro", "Coral", "Salmón", "Ámbar", "Oro viejo",
        "Gris grafito", "Gris perla"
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

    public static int cantidad() {
        return COLORES.length;
    }
}
