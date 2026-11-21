package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;

/**
 * Rasgo que se activa al desplegar suficientes campeones distintos.
 */
public interface Sinergia {
    /**
     * Obtiene el nombre del rasgo.
     *
     * @return el nombre del rasgo.
     */
    String obtenerNombre();

    /**
     * Obtiene la estadística afectada por el rasgo.
     *
     * @return la estadística bonificada.
     */
    Estadistica obtenerEstadisticaBonificada();

    /**
     * Obtiene la bonificación correspondiente al nivel activado.
     *
     * @param nivel Umbral de activación alcanzado por el bando.
     * @return la bonificación del nivel, que puede ser negativa.
     * @throws IllegalArgumentException si el nivel no es válido.
     */
    int obtenerBonificacion(int nivel);

    /**
     * Obtiene el nivel más alto alcanzado según la cantidad de campeones.
     *
     * @param cantidadCampeones Cantidad de campeones distintos del rasgo.
     *                          No puede ser negativa.
     * @return 0 si no se activa ningún umbral; de lo contrario, el mayor umbral alcanzado.
     * @throws IllegalArgumentException si la cantidad es negativa.
     */
    default int obtenerNivelActivado(int cantidadCampeones) {
        if (cantidadCampeones < 0) {
            throw new IllegalArgumentException();
        }

        int nivel = 0;
        if (cantidadCampeones >= 2) {
            nivel = 2;
        }
        if (cantidadCampeones >= 4) {
            nivel = 4;
        }
        if (cantidadCampeones >= 6) {
            nivel = 6;
        }
        if (cantidadCampeones >= 8) {
            nivel = 8;
        }
        if (cantidadCampeones >= 10) {
            nivel = 10;
        }
        return nivel;
    }
}
