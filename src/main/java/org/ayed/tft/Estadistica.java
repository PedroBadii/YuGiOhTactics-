package org.ayed.tft;

/**
 * Estadísticas que posee un campeón y que un objeto puede bonificar.
 * <p>
 * Todas las estadísticas son enteras: los objetos suman o restan una cantidad
 * fija, nunca un porcentaje.
 */
public enum Estadistica {
    /**
     * Puntos de vida máximos. Al llegar a cero, el campeón es derrotado.
     */
    VIDA,
    /**
     * Daño que inflige el campeón en cada ataque.
     */
    DANIO,
    /**
     * Alcance del ataque, medido en celdas del tablero.
     */
    RANGO,
    /**
     * Cantidad de ciclos que el campeón espera entre una acción y la siguiente.
     * A menor cadencia, más seguido actúa.
     */
    CADENCIA,
    /**
     * Maná necesario para lanzar la habilidad.
     */
    MANA_MAXIMO,
    /**
     * Maná que el campeón gana cada vez que ataca.
     */
    MANA_POR_ATAQUE
}
