package org.ayed.tft.rng;

import java.util.Random;

/**
 * Fuente de aleatoriedad inicializada con una semilla.
 * <p>
 * Dos instancias creadas con la misma semilla producen exactamente la misma
 * secuencia de valores.
 */
public class RNGConSemilla implements RNG {
    private final Random random;

    /**
     * Constructor de RNGConSemilla.
     *
     * @param semilla Semilla con la que se inicializa la secuencia.
     */
    public RNGConSemilla(long semilla) {
        this.random = new Random(semilla);
    }

    @Override
    public int entero(int desde, int hasta) {
        return desde + random.nextInt(hasta - desde);
    }
}
