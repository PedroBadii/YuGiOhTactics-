package org.ayed.tft.rng;

/**
 * Fuente de aleatoriedad del juego.
 * <p>
 * Se usa en todo componente que necesite azar.
 */
public interface RNG {
    /**
     * Genera un entero dentro de un intervalo.
     *
     * @param desde Cota inferior, incluida.
     * @param hasta Cota superior, excluida.
     *              Debe ser mayor que desde.
     * @return un entero en el intervalo [desde, hasta).
     */
    int entero(int desde, int hasta);
}
