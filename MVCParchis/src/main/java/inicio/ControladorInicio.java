package inicio;

import java.util.Objects;

/**
 * Controlador de la pantalla de inicio
 * 
 * @author Equipo 1
 */
public final class ControladorInicio {
    
    /* importante importante importante */
    
    //aqui agreguen una instancia de la primera interfaz de su caso de uso
    
    private final CasoUsoConfigurarPerfil configurarPerfil;
    private final CasoUsoUnirsePartida unirsePartida;
    private final CasoUsoCrearPartida crearPartida;
    private final Runnable alSalir;

    public ControladorInicio(
            CasoUsoConfigurarPerfil configurarPerfil,
            CasoUsoUnirsePartida unirsePartida,
            CasoUsoCrearPartida crearPartida,
            Runnable alSalir) {
        this.configurarPerfil = Objects.requireNonNull(configurarPerfil, "El caso de uso 'configurar perfil' es obligatorio.");
        this.unirsePartida = Objects.requireNonNull(unirsePartida, "El caso de uso 'unirse a partida' es obligatorio.");
        this.crearPartida = Objects.requireNonNull(crearPartida, "El caso de uso 'crear partida' es obligatorio.");
        this.alSalir = Objects.requireNonNull(alSalir, "La acción de salir es obligatoria.");
    }

    //aquí irian los metodos para abrir las ventanas de sus casos de uso
    //pueden simplemente hacer un this.setVisible false y eso
    public void configurarPerfil() {
        configurarPerfil.ejecutar();
    }

    public void unirsePartida() {
        unirsePartida.ejecutar();
    }

    public void crearPartida() {
        crearPartida.ejecutar();
    }

    public void salir() {
        alSalir.run();
    }
}
