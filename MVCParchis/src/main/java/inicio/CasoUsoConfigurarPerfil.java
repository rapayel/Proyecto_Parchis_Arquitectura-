package inicio;

/**
 * Puerto de entrada del caso de uso "Configurar perfil".
 *
 * La interfaz se define aquí para que la interfaz de inicio no dependa de la
 * implementación del caso de uso, que se incorporará más adelante.
 */
@FunctionalInterface
public interface CasoUsoConfigurarPerfil {
    void ejecutar();
}
