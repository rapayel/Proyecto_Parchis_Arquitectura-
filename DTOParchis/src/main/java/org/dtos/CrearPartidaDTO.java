package org.dtos;

public class CrearPartidaDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int numeroSalidaDado;
    private final String nombreAnfitrion;
    private final int avatarAnfitrion;
    private final int colorAnfitrion;

    public CrearPartidaDTO(int fichasPorJugador, int casillasSegurasPorAla, int numeroSalidaDado) {
        this(fichasPorJugador, casillasSegurasPorAla, numeroSalidaDado, null, 0, 0);
    }

    public CrearPartidaDTO(
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroSalidaDado,
            String nombreAnfitrion,
            int avatarAnfitrion,
            int colorAnfitrion) {
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroSalidaDado = numeroSalidaDado;
        this.nombreAnfitrion = nombreAnfitrion;
        this.avatarAnfitrion = avatarAnfitrion;
        this.colorAnfitrion = colorAnfitrion;
    }

    public int getFichasPorJugador() {
        return fichasPorJugador;
    }

    public int getCasillasSegurasPorAla() {
        return casillasSegurasPorAla;
    }

    public int getNumeroSalidaDado() {
        return numeroSalidaDado;
    }

    public String getNombreAnfitrion() {
        return nombreAnfitrion;
    }

    public int getAvatarAnfitrion() {
        return avatarAnfitrion;
    }

    public int getColorAnfitrion() {
        return colorAnfitrion;
    }
}
