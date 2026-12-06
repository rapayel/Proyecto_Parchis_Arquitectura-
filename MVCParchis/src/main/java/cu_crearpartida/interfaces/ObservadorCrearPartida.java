package cu_crearpartida.interfaces;

/** Observador de los cambios del modelo de configuración de partida. */
@FunctionalInterface
public interface ObservadorCrearPartida {
    void update(IModeloLecturaCrearPartida modelo);
}
