package org.ayed.tft.habilidad;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;

/**
 * Habilidad que derrota al objetivo si tiene menos del diez por ciento de su
 * vida máxima efectiva.
 */
public class HabilidadEjecucion implements Habilidad {
    private static final int PORCENTAJE_EJECUCION = 10;

    /**
     * Ejecuta al objetivo actual cuando está por debajo del umbral de vida.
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

        int vidaMaxima = combate.obtenerEstadisticaEfectiva(objetivo, Estadistica.VIDA);
        long vidaActualEscalada = (long) objetivo.obtenerVidaActual() * 100;
        long umbralEscalado = (long) vidaMaxima * PORCENTAJE_EJECUCION;
        if (vidaActualEscalada < umbralEscalado) {
            objetivo.recibirDanio(objetivo.obtenerVidaActual());
        }
    }
}
