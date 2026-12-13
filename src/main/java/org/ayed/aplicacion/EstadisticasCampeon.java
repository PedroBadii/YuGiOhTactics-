package org.ayed.aplicacion;

/**
 * Estadísticas efectivas de un campeón, proyectadas para su presentación.
 */
public record EstadisticasCampeon(
        int vidaMaxima,
        int danio,
        int rango,
        int cadencia,
        int manaMaximo,
        int manaPorAtaque) {
}
