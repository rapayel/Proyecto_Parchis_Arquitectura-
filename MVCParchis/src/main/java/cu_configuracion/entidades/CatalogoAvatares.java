/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package entidades;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Catalogo de avatares disponibles ("habra varios avatares" en el UML).
 *
 * Las imagenes se cargan como recursos del classpath: estan en
 * src/main/resources, en la raiz, no en una carpeta "images". Asi funcionan
 * tanto al ejecutar desde NetBeans como desde un jar, sin depender de la
 * ruta en la que este el proyecto.
 *
 * @author Edgar Urias
 */
public class CatalogoAvatares {

    private final List<Avatar> avatares;

    public CatalogoAvatares() {
        this.avatares = new ArrayList<>();
        //crear los avatares del catalogo
        Avatar basico = new Avatar(1, ruta("sinAvatar.png"), "Por defecto");
        Avatar gato = new Avatar(2, ruta("gato_burlon.png"), "Gato Burlón");
        Avatar perro = new Avatar(3, ruta("perroBombilla.png"), "Perro Brillante");
        Avatar nutria = new Avatar(4, ruta("nutriaTiburon.png"), "Nutria Cosplayer");
        Avatar flit = new Avatar(5, ruta("flit_XD.jpg"), "XD");
        Avatar rico = new Avatar(6, ruta("rico_funado.jpg"), "te van a funar");
        Avatar buzz = new Avatar(7, ruta("buzz_vaso.jpg"), "hasta la garganta");
        Avatar ostin = new Avatar(8, ruta("ostin_mmmmm.jpg"), "MMMMM");

        avatares.add(basico);
        avatares.add(gato);
        avatares.add(perro);
        avatares.add(nutria);
        avatares.add(flit);
        avatares.add(rico);
        avatares.add(buzz);
        avatares.add(ostin);
    }

    /** Devuelve la URL del recurso, o null si el archivo no esta en el classpath. */
    private static String ruta(String nombreArchivo) {
        URL url = CatalogoAvatares.class.getResource("/" + nombreArchivo);
        if (url == null) {
            System.err.println("No se encontró la imagen del avatar: " + nombreArchivo);
            return null;
        }
        return url.toExternalForm();
    }

    // lso ids del catalogo empiezan en 1 y las listas de java en 0
    public Avatar obtenerAvatarPorId(int idAvatar) {
        int pos = idAvatar - 1;
        if (pos < 0 || pos >= avatares.size()) {
            return null;
        }
        return avatares.get(pos);
    }

    public List<Avatar> obtenerAvatares() {
        return avatares;
    }
}
