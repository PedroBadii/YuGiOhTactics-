package org.ayed.aplicacion;

/**
 * Evento de combate proyectado para su presentación, sin referencias al dominio.
 * Los identificadores de campeón coinciden con los de {@link VistaCombate.Unidad}
 * y son válidos durante el combate actual. Un identificador opcional es nulo
 * cuando el evento no tiene objetivo.
 */
public sealed interface EventoCombateAplicacion permits
        EventoCombateAplicacion.VictoriaForzada,
        EventoCombateAplicacion.Ataque,
        EventoCombateAplicacion.Movimiento,
        EventoCombateAplicacion.SinCamino,
        EventoCombateAplicacion.HabilidadLanzada,
        EventoCombateAplicacion.HabilidadSinEfecto,
        EventoCombateAplicacion.DanioPorHabilidad,
        EventoCombateAplicacion.CuracionPorHabilidad,
        EventoCombateAplicacion.CambioMana,
        EventoCombateAplicacion.Derrota,
        EventoCombateAplicacion.ContribucionSinergia,
        EventoCombateAplicacion.ResultadoCombate {

    record VictoriaForzada(String campeon, boolean aliado, int identificadorCampeon)
            implements EventoCombateAplicacion {
    }

    record Ataque(
            int ciclo,
            String atacante,
            String objetivo,
            int danio,
            int vidaActual,
            int vidaMaxima,
            int identificadorAtacante,
            int identificadorObjetivo) implements EventoCombateAplicacion {
    }

    record Movimiento(
            int ciclo,
            String campeon,
            Posicion origen,
            Posicion destino,
            String objetivo,
            int identificadorCampeon,
            int identificadorObjetivo) implements EventoCombateAplicacion {
    }

    record SinCamino(
            int ciclo,
            String campeon,
            String objetivo,
            int identificadorCampeon,
            int identificadorObjetivo) implements EventoCombateAplicacion {
    }

    record HabilidadLanzada(
            int ciclo,
            String lanzador,
            String habilidad,
            String objetivo,
            int identificadorLanzador,
            Integer identificadorObjetivo) implements EventoCombateAplicacion {
    }

    record HabilidadSinEfecto(int ciclo, String habilidad)
            implements EventoCombateAplicacion {
    }

    record DanioPorHabilidad(
            int ciclo,
            String habilidad,
            String lanzador,
            String afectado,
            int danio,
            int vidaActual,
            int vidaMaxima,
            int identificadorLanzador,
            int identificadorAfectado) implements EventoCombateAplicacion {
    }

    record CuracionPorHabilidad(
            int ciclo,
            String habilidad,
            String lanzador,
            String afectado,
            int curacion,
            int vidaActual,
            int vidaMaxima,
            int identificadorLanzador,
            int identificadorAfectado) implements EventoCombateAplicacion {
    }

    record CambioMana(
            int ciclo,
            String campeon,
            int diferencia,
            String motivo,
            String habilidad,
            int manaActual,
            int manaMaximo,
            int identificadorCampeon) implements EventoCombateAplicacion {
    }

    record Derrota(int ciclo, String campeon, int identificadorCampeon)
            implements EventoCombateAplicacion {
    }

    record ContribucionSinergia(
            String campeon,
            String sinergia,
            String estadistica,
            int bonificacion,
            String motivo,
            String objetivo,
            int valorContexto,
            int identificadorCampeon,
            Integer identificadorObjetivo) implements EventoCombateAplicacion {
    }

    record ResultadoCombate(ResultadoCombateAplicacion resultado)
            implements EventoCombateAplicacion {
    }

    record Posicion(int fila, int columna) {
    }
}
