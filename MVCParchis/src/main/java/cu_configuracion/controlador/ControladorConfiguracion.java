/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package controlador;

import entidades.Avatar;
import entidades.Color;
import interfaces.IObservador;
import java.util.List;
import modelos.ColoresJuego;
import modelos.PerfilJugador;
import vistas.frmCatalogoAvatares;
import vistas.frmConfigColores;
import vistas.frmConfiguracionDatosJugador;

/**
 * 
 * @author Edgar Urias
 */
public class ControladorConfiguracion {

    private final FachadaConfiguracion fachada;
    private int idAvataSeleccionado;
    
    //frames que puede abrir
    private frmConfiguracionDatosJugador vistaJugador;
    private frmConfigColores vistaColores;
    private frmCatalogoAvatares vistaCatalogo;

    public ControladorConfiguracion() {
        this(new FachadaConfiguracion());
    }

    //el constructor tiene una fachada
    public ControladorConfiguracion(FachadaConfiguracion fachada) {
        this.fachada = fachada;
        fachada.cargarConfiguracion(); // recupera los 2 archivos locales al iniciar
        Avatar actual = fachada.obtenerAvatarPerfil();
        //si no hay un avatar seleccionado, se asigna el avatar por defecto con id 0
        this.idAvataSeleccionado = actual == null ? 0 : actual.getIdAvatar();
    }

    public FachadaConfiguracion getFachada() {
        return fachada;
    }

    //obtiene las vistas y las agrega o elimina
    public void agregarObservador(IObservador observador) {
        fachada.obtenerPerfilJugador().agregarObservador(observador);
        fachada.obtenerColoresJuego().agregarObservador(observador);
    }

    public void eliminarObservador(IObservador observador) {
        fachada.obtenerPerfilJugador().eliminarObservador(observador);
        fachada.obtenerColoresJuego().eliminarObservador(observador);
    }

    //abre el catalogo de avatares
    public void verCatalogoAvatares() {
        if (vistaCatalogo == null) {
            vistaCatalogo = new frmCatalogoAvatares(this);
        }
        vistaCatalogo.setVisible(true);
    }

    //persiste la paleta en datos/colores.properties y refresca las vistas
    public void guardarColoresJuego() {
        fachada.persistirColoresJuego();
        fachada.obtenerColoresJuego().notificarObservadores();
    }

    public void abrirConfigJugador() {
        if (vistaJugador == null) {
            vistaJugador = new frmConfiguracionDatosJugador(this);
        }
        vistaJugador.setVisible(true);
    }

    public void abrirConfigColores() {
        if (vistaColores == null) {
            vistaColores = new frmConfigColores(this);
        }
        vistaColores.setVisible(true);
    }

    public void seleccionarAvatar(int idAvatar) {
        this.idAvataSeleccionado = idAvatar;
        fachada.setAvatar(idAvatar); // al actualizarse el modelo notifica a los observadores
    }

    public void cambiarColores(int id, Color nuevoColor) {
        fachada.obtenerColoresJuego().cambiarColor(id, nuevoColor);
    }

    public List<Avatar> obtenerCatalogoAvatares() {
        return fachada.obtenerAvatares();
    }

    public List<Color> obtenerCatalogoColores() {
        return fachada.obtenerPaletaColores();
    }

    public Avatar obtenerAvatar() {
        return fachada.obtenerAvatarPerfil();
    }

    
    public void actualizarImagen(Avatar a) {
        if (a == null) {
            return;
        }
        this.idAvataSeleccionado = a.getIdAvatar();
        fachada.setAvatar(a);
    }

    public boolean guardarPerfil(String usuario, int idAvatar) {
        boolean usuarioValido = fachada.setUsername(usuario);
        boolean avatarValido = fachada.setAvatar(idAvatar);
        if (avatarValido) {
            this.idAvataSeleccionado = idAvatar;
        }
        if (usuarioValido && avatarValido) {
            fachada.persistirPerfil(); // datos/perfil.properties
        }
        return usuarioValido && avatarValido;
    }

    /** Guarda el nombre en el modelo y en datos/perfil.properties sin cerrar vistas. */
    public boolean guardarNombre(String usuario) {
        boolean valido = fachada.setUsername(usuario);
        if (valido) {
            fachada.persistirPerfil();
        }
        return valido;
    }

    public PerfilJugador getPerfil() {
        return fachada.obtenerPerfilJugador();
    }

    public ColoresJuego getColoresJuego() {
        return fachada.obtenerColoresJuego();
    }

    public int getIdAvataSeleccionado() {
        return idAvataSeleccionado;
    }
}
