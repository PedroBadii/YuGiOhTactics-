package org.ayed.tft;

import org.ayed.tft.rng.RNG;

/**
 * Fuente de aleatoriedad determinista para las pruebas.
 * <p>
 * Siempre devuelve el mismo desplazamiento sobre la cota inferior, y lleva la
 * cuenta de cuántas veces la consultaron.
 */
public class RNGFijo implements RNG {
    private final int desplazamiento;
    private int llamadas;

    public RNGFijo() {
        this(0);
    }

    public RNGFijo(int desplazamiento) {
        this.desplazamiento = desplazamiento;
    }

    @Override
    public int entero(int desde, int hasta) {
        llamadas++;
        int valor = desde + desplazamiento;
        return valor < hasta ? valor : desde;
    }

    public int llamadas() {
        return llamadas;
    }
}
