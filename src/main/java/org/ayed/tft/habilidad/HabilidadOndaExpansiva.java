package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que inflige daño fijo a todos los enemigos vivos.
 */
public class HabilidadOndaExpansiva implements Habilidad {
    private final int danio;

    /**
     * Crea una habilidad de daño de área.
     *
     * @param danio Daño que inflige a cada enemigo. Debe ser mayor a cero.
     * @throws IllegalArgumentException si el daño no es positivo.
     */
    public HabilidadOndaExpansiva(int danio) {
        if (danio <= 0) {
            throw new IllegalArgumentException();
        }
        this.danio = danio;
    }

    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.ONDA_EXPANSIVA;
    }

    /**
     * El daño de área no necesita un objetivo particular.
     *
     * @return false.
     */
    @Override
    public boolean requiereObjetivo() {
        return false;
    }

    /**
     * Inflige daño a todos los enemigos vivos del bando contrario.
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
        combate.infligirDanioAEnemigos(lanzador, this.danio);
    }
}
