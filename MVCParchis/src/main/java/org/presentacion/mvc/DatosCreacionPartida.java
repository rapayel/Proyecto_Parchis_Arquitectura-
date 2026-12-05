package org.presentacion.mvc;

public final class DatosCreacionPartida {
    private final PerfilJugador perfil;
    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int numeroSalidaDado;

    public DatosCreacionPartida(
            PerfilJugador perfil,
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroSalidaDado) {
        if (perfil == null) {
            throw new IllegalArgumentException("El perfil del anfitrión es obligatorio.");
        }
        this.perfil = perfil;
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroSalidaDado = numeroSalidaDado;
    }

    public PerfilJugador getPerfil() {
        return perfil;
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
}
