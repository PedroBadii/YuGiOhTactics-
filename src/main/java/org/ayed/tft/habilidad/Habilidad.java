package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Efecto que ejecuta un campeón al alcanzar su maná máximo.
 */
public interface Habilidad {
    /**
     * Obtiene el tipo de la habilidad, sin texto de presentación.
     *
     * @return el tipo de habilidad.
     */
    TipoHabilidad obtenerTipo();

    /**
     * Indica si el efecto necesita un objetivo vivo.
     *
     * @return true si necesita un objetivo.
     */
    default boolean requiereObjetivo() {
        return true;
    }

    /**
     * Ejecuta la habilidad del campeón.
     *
     * @param lanzador Campeón que lanza la habilidad.
     *                 No puede ser nulo.
     * @param objetivo Objetivo actual del campeón; puede ser nulo si el efecto no lo necesita.
     * @param combate Combate en el que se ejecuta la habilidad.
     *                No puede ser nulo.
     */
    void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate);
}
