package org.ayed.tft.combate.evento;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.habilidad.TipoHabilidad;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.Posicion;

/**
 * Evento ocurrido durante un combate.
 * <p>
 * Los eventos describen datos del dominio y no contienen texto de presentación.
 */
public sealed interface EventoCombate permits
        EventoCombate.VictoriaForzada,
        EventoCombate.Ataque,
        EventoCombate.Movimiento,
        EventoCombate.SinCamino,
        EventoCombate.HabilidadLanzada,
        EventoCombate.HabilidadSinEfecto,
        EventoCombate.DanioPorHabilidad,
        EventoCombate.CuracionPorHabilidad,
        EventoCombate.CambioMana,
        EventoCombate.Derrota,
        EventoCombate.ContribucionSinergia,
        EventoCombate.ResultadoCombate {

    /**
     * Una habilidad forzó la victoria de un bando.
     */
    record VictoriaForzada(Campeon campeon, boolean aliado) implements EventoCombate {
    }

    /**
     * Un campeón atacó a otro e infligió daño.
     */
    record Ataque(
            int ciclo,
            Campeon atacante,
            Campeon objetivo,
            int danio,
            int vidaActual,
            int vidaMaxima) implements EventoCombate {
    }

    /**
     * Un campeón se desplazó para acercarse a su objetivo.
     */
    record Movimiento(
            int ciclo,
            Campeon campeon,
            Posicion origen,
            Posicion destino,
            Campeon objetivo) implements EventoCombate {
    }

    /**
     * Un campeón no pudo encontrar un camino hacia su objetivo.
     */
    record SinCamino(int ciclo, Campeon campeon, Campeon objetivo) implements EventoCombate {
    }

    /**
     * Un campeón lanzó una habilidad.
     */
    record HabilidadLanzada(
            int ciclo,
            Campeon lanzador,
            TipoHabilidad habilidad,
            Campeon objetivo) implements EventoCombate {
    }

    /**
     * Una habilidad se lanzó pero no produjo cambios visibles.
     */
    record HabilidadSinEfecto(int ciclo, TipoHabilidad habilidad) implements EventoCombate {
    }

    /**
     * Una habilidad infligió daño a un campeón.
     */
    record DanioPorHabilidad(
            int ciclo,
            TipoHabilidad habilidad,
            Campeon lanzador,
            Campeon afectado,
            int danio,
            int vidaActual,
            int vidaMaxima) implements EventoCombate {
    }

    /**
     * Una habilidad curó a un campeón.
     */
    record CuracionPorHabilidad(
            int ciclo,
            TipoHabilidad habilidad,
            Campeon lanzador,
            Campeon afectado,
            int curacion,
            int vidaActual,
            int vidaMaxima) implements EventoCombate {
    }

    /**
     * Cambió el maná de un campeón.
     */
    record CambioMana(
            int ciclo,
            Campeon campeon,
            int diferencia,
            MotivoMana motivo,
            TipoHabilidad habilidad,
            int manaActual,
            int manaMaximo) implements EventoCombate {
    }

    /**
     * Un campeón fue derrotado.
     */
    record Derrota(int ciclo, Campeon campeon) implements EventoCombate {
    }

    /**
     * Una sinergia aportó una bonificación a un campeón.
     */
    record ContribucionSinergia(
            Campeon campeon,
            SinergiaActiva sinergia,
            Estadistica estadistica,
            int bonificacion,
            MotivoContribucion motivo,
            Campeon objetivo,
            int valorContexto) implements EventoCombate {
    }

    /**
     * El combate terminó con un resultado.
     */
    record ResultadoCombate(Resultado resultado) implements EventoCombate {
    }
}
