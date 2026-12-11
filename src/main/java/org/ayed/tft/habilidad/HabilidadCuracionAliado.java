package org.ayed.tft.habilidad;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que cura al aliado vivo más cercano, sin incluir al lanzador.
 */
public class HabilidadCuracionAliado implements Habilidad {
    private final int curacion;

    /**
     * Crea una habilidad de curación de un aliado.
     *
     * @param curacion Vida que restaura. Debe ser mayor a cero.
     * @throws IllegalArgumentException si la curación no es positiva.
     */
    public HabilidadCuracionAliado(int curacion) {
        if (curacion <= 0) {
            throw new IllegalArgumentException();
        }
        this.curacion = curacion;
    }

    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.CURACION_ALIADO;
    }

    /**
     * La curación de un aliado no necesita un objetivo enemigo.
     *
     * @return false.
     */
    @Override
    public boolean requiereObjetivo() {
        return false;
    }

    /**
     * Cura al aliado vivo más cercano hasta su vida máxima efectiva.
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
        Campeon aliado = combate.obtenerAliadoMasCercano(lanzador);
        if (aliado != null) {
            int vidaMaxima = combate.obtenerEstadisticaEfectiva(aliado, Estadistica.VIDA);
            aliado.curar(this.curacion, vidaMaxima);
        }
    }
}
