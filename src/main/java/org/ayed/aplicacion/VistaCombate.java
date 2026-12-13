package org.ayed.aplicacion;

import java.util.List;

/**
 * Proyección de solo lectura del combate, sin exponer el tablero ni campeones.
 */
public final class VistaCombate {
    private final int nivel;
    private final int ciclo;
    private final List<List<Integer>> identificadoresPorCasilla;
    private final List<Unidad> unidades;
    private final List<VistaPartida.Sinergia> sinergiasAliadas;
    private final List<VistaPartida.Sinergia> sinergiasEnemigas;

    public VistaCombate(
            int nivel,
            int ciclo,
            List<List<Integer>> identificadoresPorCasilla,
            List<Unidad> unidades,
            List<VistaPartida.Sinergia> sinergiasAliadas,
            List<VistaPartida.Sinergia> sinergiasEnemigas) {
        this.nivel = nivel;
        this.ciclo = ciclo;
        this.identificadoresPorCasilla = identificadoresPorCasilla.stream()
                .map(List::copyOf)
                .toList();
        this.unidades = List.copyOf(unidades);
        this.sinergiasAliadas = List.copyOf(sinergiasAliadas);
        this.sinergiasEnemigas = List.copyOf(sinergiasEnemigas);
    }

    public int obtenerNivel() {
        return this.nivel;
    }

    public int obtenerCiclo() {
        return this.ciclo;
    }

    public int obtenerIdentificadorEnCasilla(int fila, int columna) {
        int identificador = this.identificadoresPorCasilla.get(fila).get(columna);
        return identificador;
    }

    public List<Unidad> obtenerUnidades() {
        return this.unidades;
    }

    public List<VistaPartida.Sinergia> obtenerSinergiasAliadas() {
        return this.sinergiasAliadas;
    }

    public List<VistaPartida.Sinergia> obtenerSinergiasEnemigas() {
        return this.sinergiasEnemigas;
    }

    public int obtenerCantidadFilas() {
        int filas = this.identificadoresPorCasilla.size();
        return filas;
    }

    public int obtenerCantidadColumnas() {
        int columnas = this.identificadoresPorCasilla.isEmpty()
                ? 0
                : this.identificadoresPorCasilla.get(0).size();
        return columnas;
    }

    public record Unidad(
            int identificador,
            int fila,
            int columna,
            boolean aliada,
            String nombre,
            String abreviatura,
            String rareza,
            int estrellas,
            int vidaActual,
            int manaActual,
            String tipo,
            String estrellaGuardiana,
            String habilidad,
            EstadisticasCampeon estadisticas,
            List<String> objetos,
            boolean viva) {
        public Unidad {
            objetos = List.copyOf(objetos);
        }

        public int vidaMaxima() {
            int vidaMaxima = this.estadisticas.vidaMaxima();
            return vidaMaxima;
        }
    }
}
