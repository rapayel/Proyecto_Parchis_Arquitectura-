package org.presentacion.mvc;

import cu_configuracion.persistencia.RepositorioColores;
import cu_configuracion.persistencia.RutaDatos;
import entidades.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Paleta de colores compartida por el tablero y las salas.
 *
 * Lee la colección guardada por Configurar Colores (datos/colores.properties,
 * o ~/.parchis/datos/colores.properties) en vez de usar colores internos. Si
 * no hay archivo, cae a la paleta por defecto de ColoresPerfil.
 */
public final class ColoresCompartidos {

    private static final int CANTIDAD = 4;
    private static volatile List<Color> colores = cargar();

    private ColoresCompartidos() {
    }

    /** Vuelve a leer el archivo, por si el usuario cambió la paleta. */
    public static synchronized void recargar() {
        colores = cargar();
    }

    /** Color del jugador por su puesto (1 a 4). */
    public static java.awt.Color porPuesto(int puesto) {
        List<Color> actuales = colores;
        if (puesto >= 1 && puesto <= actuales.size()) {
            return convertir(actuales.get(puesto - 1));
        }
        return ColoresPerfil.obtener(((puesto - 1) % ColoresPerfil.cantidad()) + 1);
    }

    /** Color que corresponde al id enviado por el servidor. */
    public static java.awt.Color obtener(int idColor) {
        for (Color color : colores) {
            if (color.getIdColor() == idColor) {
                return convertir(color);
            }
        }
        if (idColor >= 1 && idColor <= ColoresPerfil.cantidad()) {
            return ColoresPerfil.obtener(idColor);
        }
        return java.awt.Color.WHITE;
    }

    public static int idPorPuesto(int puesto) {
        List<Color> actuales = colores;
        if (puesto >= 1 && puesto <= actuales.size()) {
            return actuales.get(puesto - 1).getIdColor();
        }
        return puesto;
    }

    /** Ids de la paleta guardada, en el orden de los jugadores. */
    public static List<Integer> ids() {
        List<Color> actuales = colores;
        List<Integer> resultado = new ArrayList<>();
        if (actuales.isEmpty()) {
            for (int i = 1; i <= CANTIDAD; i++) {
                resultado.add(i);
            }
            return resultado;
        }
        for (Color color : actuales) {
            resultado.add(color.getIdColor());
        }
        return resultado;
    }

    private static java.awt.Color convertir(Color color) {
        String hex = color.getCodHex();
        if (hex != null) {
            String limpio = hex.replace("#", "").trim();
            if (limpio.length() == 6) {
                try {
                    return new java.awt.Color(Integer.parseInt(limpio, 16));
                } catch (NumberFormatException e) {
                    System.err.println("Color guardado no válido: " + hex);
                }
            }
        }
        int id = color.getIdColor();
        return id >= 1 && id <= ColoresPerfil.cantidad()
                ? ColoresPerfil.obtener(id)
                : java.awt.Color.WHITE;
    }

    private static List<Color> cargar() {
        List<Color> guardados = new RepositorioColores().cargar();
        if (guardados != null && guardados.size() == CANTIDAD) {
            return guardados;
        }

        Path base = RutaDatos.archivo("colores.properties").getParent();
        List<Path> candidatos = new ArrayList<>();
        if (base != null) {
            candidatos.add(base.resolve("colores"));
        }
        candidatos.add(Paths.get(System.getProperty("user.home"), "datos", "colores"));
        candidatos.add(Paths.get(System.getProperty("user.home"), "datos", "colores.properties"));
        candidatos.add(Paths.get("datos", "colores"));

        for (Path candidato : candidatos) {
            List<Color> leidos = leer(candidato);
            if (leidos != null) {
                return leidos;
            }
        }
        return new ArrayList<>();
    }

    private static List<Color> leer(Path ruta) {
        if (ruta == null || !Files.isRegularFile(ruta)) {
            return null;
        }
        try (InputStream entrada = Files.newInputStream(ruta)) {
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            List<Color> resultado = new ArrayList<>();
            for (int i = 1; i <= CANTIDAD; i++) {
                String prefijo = "jugador" + i + ".";
                String id = propiedades.getProperty(prefijo + "id");
                String hex = propiedades.getProperty(prefijo + "hex");
                if (id == null || hex == null || hex.isBlank()) {
                    return null;
                }
                resultado.add(new Color(Integer.parseInt(id.trim()), hex.trim()));
            }
            return resultado;
        } catch (IOException | NumberFormatException e) {
            System.err.println("No se pudo leer la paleta en " + ruta + ": " + e.getMessage());
            return null;
        }
    }
}
