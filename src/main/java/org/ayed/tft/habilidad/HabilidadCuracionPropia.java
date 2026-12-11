package org.ayed.tft.habilidad;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que restaura vida al campeón que la lanza.
 */
public class HabilidadCuracionPropia implements Habilidad {
    private final int curacion;

    /**
     * Crea una habilidad de curación propia.
     *
     * @param curacion Vida que restaura. Debe ser mayor a cero.
     * @throws IllegalArgumentException si la curación no es positiva.
     */
    public HabilidadCuracionPropia(int curacion) {
        if (curacion <= 0) {
            throw new IllegalArgumentException();
        }
        this.curacion = curacion;
    }

    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.CURACION_PROPIA;
    }

    /**
     * La curación propia no necesita un objetivo.
     *
     * @return false.
     */
    @Override
    public boolean requiereObjetivo() {
        return false;
    }

    /**
     * Cura al lanzador hasta su vida máxima efectiva en el combate.
     *
     * @param lanzador Campeón que lanza la habilidad.
     *                 No puede ser nulo.
     * @param objetivo No se utiliza.
     * @param combate Combate en el que se ejecuta la habilidad.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el lanzador o el combate son nulos.
     */
    @Override
    public void ejecutar(Campeon lanzador, Campeon objetivo, Combate combate) {
        if (lanzador == null || combate == null) {
            throw new IllegalArgumentException();
        }
        int vidaMaxima = combate.obtenerEstadisticaEfectiva(lanzador, Estadistica.VIDA);
        lanzador.curar(this.curacion, vidaMaxima);
    }
}
