/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Catalogo de avatares disponibles ("habra varios avatares" en el UML).
 *
 * @author Edgar Urias
 */
public class CatalogoAvatares {

    private final List<Avatar> avatares;

    public CatalogoAvatares() {
        this.avatares = new ArrayList<>();
        //crear los avatares del catalogo
        Avatar basico = new Avatar(1, String.valueOf(getClass().getResource("/images/sinAvatar.png")), "Por defecto");
        Avatar gato = new Avatar(2, String.valueOf(getClass().getResource("/images/gato_burlon.png")), "Gato Burlón");
        Avatar perro = new Avatar(3, String.valueOf(getClass().getResource("/images/perroBombilla.png")), "Perro Brillante");
        Avatar nutria = new Avatar(4, String.valueOf(getClass().getResource("/images/nutriaTiburon.png")), "Nutria Cosplayer");
        
        avatares.add(basico);
        avatares.add(gato);
        avatares.add(perro);
        avatares.add(nutria);
        // agregar avatares aqui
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
