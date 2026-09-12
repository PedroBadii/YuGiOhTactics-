package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;

/**
 * Conjunto de estadísticas base de un campeón.
 * <p>
 * Representa los valores del campeón sin objetos equipados y sin escalado por
 * estrellas.
 */
public class Estadisticas {
    /**
     * Constructor de Estadisticas.
     *
     * @param vida          Puntos de vida máximos. Debe ser mayor a cero.
     * @param danio         Daño por ataque. Debe ser mayor a cero.
     * @param rango         Alcance en celdas. Debe ser mayor a cero.
     * @param cadencia      Ciclos entre acciones. Debe ser mayor a cero.
     * @param manaMaximo    Maná necesario para lanzar la habilidad. No puede ser negativo.
     * @param manaPorAtaque Maná ganado por ataque. No puede ser negativo.
     * @throws IllegalArgumentException si algún valor no cumple su precondición.
     */
    public Estadisticas(int vida, int danio, int rango, int cadencia,
                        int manaMaximo, int manaPorAtaque) {
        // TODO: Completar.
    }

    /**
     * Obtiene el valor base de una estadística.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor base de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerValor(Estadistica estadistica) {
        // TODO: Completar.
        return 0;
    }
}
