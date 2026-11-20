package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;

/**
 * Resultado de una sinergia activa para un bando.
 */
public class SinergiaActiva {
    private final Sinergia sinergia;
    private final int cantidadCampeones;
    private final int nivel;

    /**
     * Crea el resultado de una sinergia activa.
     *
     * @param sinergia Rasgo activado.
     *                 No puede ser nulo.
     * @param cantidadCampeones Cantidad de campeones distintos que aportan al rasgo.
     *                          Debe alcanzar un nivel de activación.
     * @param nivel Nivel más alto activado por esa cantidad.
     *              Debe ser 2, 4, 6, 8 o 10.
     * @throws IllegalArgumentException si los argumentos no representan una activación válida.
     */
    public SinergiaActiva(Sinergia sinergia, int cantidadCampeones, int nivel) {
        if (sinergia == null || cantidadCampeones < 2
                || sinergia.obtenerNivelActivado(cantidadCampeones) != nivel) {
            throw new IllegalArgumentException();
        }
        this.sinergia = sinergia;
        this.cantidadCampeones = cantidadCampeones;
        this.nivel = nivel;
    }

    /**
     * Obtiene el rasgo activado.
     *
     * @return el rasgo.
     */
    public Sinergia obtenerSinergia() {
        return this.sinergia;
    }

    /**
     * Obtiene el nombre del rasgo activado.
     *
     * @return el nombre.
     */
    public String obtenerNombre() {
        return this.sinergia.obtenerNombre();
    }

    /**
     * Obtiene la cantidad de campeones distintos que aportan al rasgo.
     *
     * @return la cantidad de campeones.
     */
    public int obtenerCantidadCampeones() {
        return this.cantidadCampeones;
    }

    /**
     * Obtiene el nivel más alto alcanzado.
     *
     * @return el umbral activado.
     */
    public int obtenerNivel() {
        return this.nivel;
    }

    /**
     * Obtiene la estadística afectada por el rasgo.
     *
     * @return la estadística bonificada.
     */
    public Estadistica obtenerEstadisticaBonificada() {
        return this.sinergia.obtenerEstadisticaBonificada();
    }

    /**
     * Obtiene la bonificación correspondiente al nivel activo.
     *
     * @return la bonificación, que puede ser negativa.
     */
    public int obtenerBonificacion() {
        return this.sinergia.obtenerBonificacion(this.nivel);
    }
}
