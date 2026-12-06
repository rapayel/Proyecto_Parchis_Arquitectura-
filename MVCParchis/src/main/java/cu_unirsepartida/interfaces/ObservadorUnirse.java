package cu_unirsepartida.interfaces;

/**
 * Lo implementan las vistas que quieren enterarse cuando cambia el modelo de
 * Unirse a Partida (patrón Observer).
 *
 * @author Dario
 */
public interface ObservadorUnirse {
    void update(IModeloLecturaUnirse modelo);
}
