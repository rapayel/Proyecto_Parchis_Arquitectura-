package org.dtos;

public final class ClasificacionFinalDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int[] idsPorPuesto;
    private final int[] puntosPorPuesto;

    public ClasificacionFinalDTO(int[] idsPorPuesto, int[] puntosPorPuesto) {
        if (idsPorPuesto == null || puntosPorPuesto == null
                || idsPorPuesto.length < 2 || idsPorPuesto.length > 4
                || idsPorPuesto.length != puntosPorPuesto.length) {
            throw new IllegalArgumentException("La clasificación final no es válida.");
        }
        this.idsPorPuesto = idsPorPuesto.clone();
        this.puntosPorPuesto = puntosPorPuesto.clone();
    }

    public int[] getIdsPorPuesto() {
        return idsPorPuesto.clone();
    }

    public int[] getPuntosPorPuesto() {
        return puntosPorPuesto.clone();
    }
}
