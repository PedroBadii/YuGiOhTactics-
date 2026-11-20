package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;

/**
 * Estrellas guardianas y sus relaciones de debilidad.
 */
public enum EstrellaGuardiana implements Sinergia {
    SOL("Sol"),
    LUNA("Luna"),
    VENUS("Venus"),
    MERCURIO("Mercurio");

    private final String nombre;

    EstrellaGuardiana(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el nombre de la estrella guardiana.
     *
     * @return el nombre.
     */
    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la estrella guardiana a la que esta vence.
     *
     * @return la estrella débil ante esta.
     */
    public EstrellaGuardiana obtenerEstrellaDebil() {
        EstrellaGuardiana estrellaDebil;
        switch (this) {
            case SOL -> estrellaDebil = LUNA;
            case LUNA -> estrellaDebil = VENUS;
            case VENUS -> estrellaDebil = MERCURIO;
            case MERCURIO -> estrellaDebil = SOL;
            default -> throw new IllegalStateException();
        }
        return estrellaDebil;
    }

    /**
     * Todas las estrellas guardianas bonifican el daño.
     *
     * @return DANIO.
     */
    @Override
    public Estadistica obtenerEstadisticaBonificada() {
        return Estadistica.DANIO;
    }

    /**
     * Obtiene el bonus de daño de esta estrella para el nivel indicado.
     *
     * @param nivel Nivel de activación: 2, 4, 6, 8 o 10.
     * @return el bonus de daño.
     * @throws IllegalArgumentException si el nivel no es válido.
     */
    @Override
    public int obtenerBonificacion(int nivel) {
        int bonificacion;
        switch (nivel) {
            case 2 -> bonificacion = 2;
            case 4 -> bonificacion = 5;
            case 6 -> bonificacion = 9;
            case 8 -> bonificacion = 15;
            case 10 -> bonificacion = 23;
            default -> throw new IllegalArgumentException();
        }
        return bonificacion;
    }
}
