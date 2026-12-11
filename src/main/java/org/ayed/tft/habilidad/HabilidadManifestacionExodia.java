package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que fuerza la victoria del bando del campeón que la lanza.
 */
public class HabilidadManifestacionExodia implements Habilidad {
    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.MANIFESTACION_EXODIA;
    }

    /**
     * La habilidad no necesita un objetivo enemigo.
     *
     * @return false.
     */
    @Override
    public boolean requiereObjetivo() {
        return false;
    }

    /**
     * Fuerza la victoria del bando original del lanzador.
     *
     * @param lanzador Campeón que lanza la habilidad.
     *                 No puede ser nulo.
     * @param objetivo No se utiliza.
     * @param combate Combate en el que se ejecuta la habilidad.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el lanzador es nulo o ajeno al combate,
     *                                  o el combate es nulo.
     * @throws IllegalStateException si el lanzador fue derrotado.
     */
    @Override
    public void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate) {
        if (lanzador == null || combate == null) {
            throw new IllegalArgumentException();
        }
        combate.forzarVictoria(lanzador);
    }
}
