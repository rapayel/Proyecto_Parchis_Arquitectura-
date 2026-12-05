/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package modelos;

import entidades.Avatar;
import entidades.CatalogoAvatares;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * modelo del perfil del jugador es un sujetoObservado, cada cambio
 * notifica a las vistas suscritas
 *
 * @author Edgar Urias
 */
public class PerfilJugador extends SujetoObservado {

    private final CatalogoAvatares avatares;
    private Avatar avatar;
    private String username;

    public PerfilJugador() {
        this(new CatalogoAvatares());
    }

    public PerfilJugador(CatalogoAvatares avatares) {
        this.avatares = avatares;
        this.avatar = this.avatares.obtenerAvatarPorId(1);
        this.username = "";
    }

    /**
     * username maximo 16 caracteres, empieza con letra y solo
     * admite letras, numeros y guion bajo
     */
    public boolean setUsername(String nombre) {
        if (nombre == null) {
            return false;
        }
        
        if (nombre.matches("^[a-zA-Z0-9]{3,15}$")) {
            this.username = nombre;
            notificarObservadores();
            return true;
        }
        return false;
    }

    
    public boolean setNombre(String nombre) {
        return setUsername(nombre);
    }

    public boolean setAvatar(Avatar nuevo) {
        if (nuevo == null) {
            return false;
        }
        if (this.avatar != null && this.avatar.getIdAvatar() == nuevo.getIdAvatar()) {
            return false;
        }
        this.avatar = nuevo;
        //aqui notifican a los observers
        notificarObservadores();
        return true;
    }

    public boolean setAvatar(int idAvatar) {
        return setAvatar(avatares.obtenerAvatarPorId(idAvatar));
    }

    public String getUsername() {
        return username;
    }

    public Avatar getAvatar() {
        return avatar;
    }
}
