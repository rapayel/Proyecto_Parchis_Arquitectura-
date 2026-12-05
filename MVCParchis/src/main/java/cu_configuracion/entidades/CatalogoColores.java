/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Catalogo con los 16 colores disponibles en el juego.
 *
 * @author Edgar Urias
 */
public class CatalogoColores {

    private final List<Color> colores;

    public CatalogoColores() {
        this.colores = new ArrayList<>();
        colores.add(new Color(1, "E8202F"));   // rojo
        colores.add(new Color(2, "FE6303"));   // naranja
        colores.add(new Color(3, "FEB403"));   // amarillo
        colores.add(new Color(4, "020202"));   // negro
        colores.add(new Color(5, "006D25"));   // verde oscuro
        colores.add(new Color(6, "1E9948"));   // verde
        colores.add(new Color(7, "21E114"));   // verde lima
        colores.add(new Color(8, "444444"));   // gris oscuro
        colores.add(new Color(9, "0E0EDD"));   // azul oscuro
        colores.add(new Color(10, "0E74DD"));  // azul
        colores.add(new Color(11, "20E8C0"));  // azul celeste
        colores.add(new Color(12, "6E6E6E"));  // gris claro
        colores.add(new Color(13, "551E99"));  // morado
        colores.add(new Color(14, "8D03FE"));  // magenta
        colores.add(new Color(15, "E820AF"));  // rosa
        colores.add(new Color(16, "B6B6B6"));  // blanco
    }

    public List<Color> obtenerPaletaColores() {
        return colores;
    }

    /** Los ids del catalogo empiezan en 1; las listas de Java en 0. */
    public Color obtenerColorPorId(int idColor) {
        int pos = idColor - 1;
        if (pos < 0 || pos >= colores.size()) {
            return null;
        }
        return colores.get(pos);
    }

    /** Alias del nombre anterior, conservado por compatibilidad. */
    public List<Color> getColores() {
        return obtenerPaletaColores();
    }

    /** Alias del nombre anterior, conservado por compatibilidad. */
    public Color getColor(int idColor) {
        return obtenerColorPorId(idColor);
    }
}
