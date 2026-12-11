package org.ayed.tft.habilidad;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que inflige daño fijo al objetivo actual y cura al lanzador.
 */
public class HabilidadDrenaje implements Habilidad {
    private final int danio;
    private final int curacion;

    /**
     * Crea una habilidad de drenaje.
     *
     * @param danio Daño que inflige al objetivo. Debe ser mayor a cero.
     * @param curacion Vida que restaura al lanzador. Debe ser mayor a cero.
     * @throws IllegalArgumentException si el daño o la curación no son positivos.
     */
    public HabilidadDrenaje(int danio, int curacion) {
        if (danio <= 0 || curacion <= 0) {
            throw new IllegalArgumentException();
        }
        this.danio = danio;
        this.curacion = curacion;
    }

    @Override
    public TipoHabilidad obtenerTipo() {
        return TipoHabilidad.DRENAJE;
    }

    /**
     * Inflige daño al objetivo y cura al lanzador hasta su vida máxima efectiva.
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
        objetivo.recibirDanio(this.danio);
        int vidaMaxima = combate.obtenerEstadisticaEfectiva(lanzador, Estadistica.VIDA);
        lanzador.curar(this.curacion, vidaMaxima);
    }
}
