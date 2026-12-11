package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que vacía el maná actual del objetivo.
 */
public class HabilidadInterrupcion implements Habilidad {
    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.INTERRUPCION;
    }

    /**
     * Vacía el maná del objetivo actual.
     *
     * @param lanzador Campeón que lanza la habilidad.
     *                 No puede ser nulo.
     * @param objetivo Objetivo actual; debe estar vivo.
     * @param combate Combate en el que se ejecuta la habilidad.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si algún argumento no es válido.
     */
    @Override
    public void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate) {
        if (lanzador == null || objetivo == null || combate == null || !objetivo.estaVivo()) {
            throw new IllegalArgumentException();
        }
        objetivo.reiniciarMana();
    }
}
