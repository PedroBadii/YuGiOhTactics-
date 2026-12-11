package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que inflige una cantidad fija de daño al objetivo actual.
 */
public class HabilidadDanioDirecto implements Habilidad {
    private final int danio;

    /**
     * Crea una habilidad de daño directo.
     *
     * @param danio Daño que inflige. Debe ser mayor a cero.
     * @throws IllegalArgumentException si el daño no es positivo.
     */
    public HabilidadDanioDirecto(int danio) {
        if (danio <= 0) {
            throw new IllegalArgumentException();
        }
        this.danio = danio;
    }

    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.DANIO_DIRECTO;
    }

    /**
     * Inflige el daño fijo al objetivo actual, sin aplicar bonus de ataques normales.
     *
     * @param lanzador Campeón que lanza la habilidad.
     * @param objetivo Objetivo actual; debe estar vivo.
     * @param combate Combate en el que se ejecuta la habilidad.
     * @throws IllegalArgumentException si algún argumento no es válido.
     */
    @Override
    public void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate) {
        if (lanzador == null || objetivo == null || combate == null || !objetivo.estaVivo()) {
            throw new IllegalArgumentException();
        }
        objetivo.recibirDanio(this.danio);
    }
}
