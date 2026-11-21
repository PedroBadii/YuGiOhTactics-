package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que aumenta en diez el maná actual de cada aliado vivo.
 */
public class HabilidadAumentoManaAliados implements Habilidad {
    private static final int AUMENTO_MANA = 10;

    /**
     * El aumento de maná no necesita un objetivo enemigo.
     *
     * @return false.
     */
    @Override
    public boolean requiereObjetivo() {
        return false;
    }

    /**
     * Aumenta el maná de los aliados vivos, incluido el lanzador.
     *
     * @param lanzador Campeón que lanza la habilidad.
     *                 No puede ser nulo.
     * @param objetivo No se utiliza.
     * @param combate Combate en el que se ejecuta la habilidad.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el lanzador o el combate son nulos,
     *                                  o el lanzador no participa.
     * @throws IllegalStateException si el lanzador fue derrotado.
     */
    @Override
    public void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate) {
        if (lanzador == null || combate == null) {
            throw new IllegalArgumentException();
        }
        combate.aumentarManaAliados(lanzador, AUMENTO_MANA);
    }
}
