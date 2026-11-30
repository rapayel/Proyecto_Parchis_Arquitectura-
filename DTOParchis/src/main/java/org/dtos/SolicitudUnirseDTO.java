package org.dtos;

/**
 *
 * @author Dario
 */
public class SolicitudUnirseDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String avatar;

    public SolicitudUnirseDTO(String nombre, String avatar) {
        this.nombre = nombre;
        this.avatar = avatar;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }
}
