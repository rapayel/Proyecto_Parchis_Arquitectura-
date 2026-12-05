/*
 * Ubicación de los archivos de configuración del perfil y los colores.
 *
 * Antes se usaba una ruta relativa ("datos/..."), que dependía del directorio
 * desde el que se ejecutaba el programa. Ahora se resuelve una vez, de forma
 * estable, y se puede sobreescribir con -Dparchis.datos=<carpeta>.
 */
package cu_configuracion.persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class RutaDatos {

    private static final Path DIRECTORIO = resolver();

    private RutaDatos() {
    }

    public static Path archivo(String nombre) {
        return DIRECTORIO.resolve(nombre);
    }

    private static Path resolver() {
        String configurada = System.getProperty("parchis.datos");
        if (configurada != null && !configurada.isBlank()) {
            return Paths.get(configurada);
        }

        //si no existe la crea, si existe la conserva
        Path anterior = Paths.get("datos").toAbsolutePath();
        if (Files.isDirectory(anterior)) {
            return anterior;
        }

        return Paths.get(System.getProperty("user.home"), ".parchis", "datos");
    }
}
