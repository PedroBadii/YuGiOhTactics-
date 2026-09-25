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

    //-----CODIGO AGREGADO-----//
    //acá tengo que declarar las variables para ponerles los parámetros
    private final int vida;
    private final int danio;
    private final int rango;
    private final int cadencia;
    private final int manaMaximo;
    private final int manaPorAtaque;
    //-------------------------//

    public Estadisticas(int vida, int danio, int rango, int cadencia,
                        int manaMaximo, int manaPorAtaque) {
        if (vida <= 0 || danio <= 0 || rango <= 0 || cadencia <= 0 || manaMaximo < 0 || manaPorAtaque < 0) {
            throw new IllegalArgumentException();
        } else {
            this.vida = vida;
            this.danio = danio;
            this.rango = rango;
            this.cadencia = cadencia;
            this.manaMaximo = manaMaximo;
            this.manaPorAtaque = manaPorAtaque;
        }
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
        //uso switch para evitar los ifs, pero tengo que usar varios returns
        if (estadistica == null) {
            throw new IllegalArgumentException();
        } else {
            return switch (estadistica) {
                case VIDA -> this.vida;
                case DANIO -> this.danio;
                case RANGO -> this.rango;
                case CADENCIA -> this.cadencia;
                case MANA_MAXIMO -> this.manaMaximo;
                case MANA_POR_ATAQUE -> this.manaPorAtaque;
            };
        }
    }

}
