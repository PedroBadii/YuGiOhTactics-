package org.ayed.aplicacion;

/**
 * Evento de combate proyectado para su presentación, sin referencias al dominio.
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

    record VictoriaForzada(String campeon, boolean aliado)
            implements EventoCombateAplicacion {
    }

    record Ataque(
            int ciclo,
            String atacante,
            String objetivo,
            int danio,
            int vidaActual,
            int vidaMaxima) implements EventoCombateAplicacion {
    }

    record Movimiento(
            int ciclo,
            String campeon,
            Posicion origen,
            Posicion destino,
            String objetivo) implements EventoCombateAplicacion {
    }

    record SinCamino(int ciclo, String campeon, String objetivo)
            implements EventoCombateAplicacion {
    }

    record HabilidadLanzada(
            int ciclo,
            String lanzador,
            String habilidad,
            String objetivo) implements EventoCombateAplicacion {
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
            int vidaMaxima) implements EventoCombateAplicacion {
    }

    record CuracionPorHabilidad(
            int ciclo,
            String habilidad,
            String lanzador,
            String afectado,
            int curacion,
            int vidaActual,
            int vidaMaxima) implements EventoCombateAplicacion {
    }

    record CambioMana(
            int ciclo,
            String campeon,
            int diferencia,
            String motivo,
            String habilidad,
            int manaActual,
            int manaMaximo) implements EventoCombateAplicacion {
    }

    record Derrota(int ciclo, String campeon) implements EventoCombateAplicacion {
    }

    record ContribucionSinergia(
            String campeon,
            String sinergia,
            String estadistica,
            int bonificacion,
            String motivo,
            String objetivo,
            int valorContexto) implements EventoCombateAplicacion {
    }

    record ResultadoCombate(ResultadoCombateAplicacion resultado)
            implements EventoCombateAplicacion {
    }

    record Posicion(int fila, int columna) {
    }
}
