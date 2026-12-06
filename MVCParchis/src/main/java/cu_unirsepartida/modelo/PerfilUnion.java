package cu_unirsepartida.modelo;

/**
 * Nombre y avatar con los que el jugador pide unirse. Los da el caso de uso
 * Configurar Perfil (lo que el jugador guardó en su perfil).
 *
 * @author Dario
 */
public record PerfilUnion(String nombre, int avatarId) {

    public boolean estaCompleto() {
        return nombre != null && !nombre.isBlank() && avatarId > 0;
    }
}
