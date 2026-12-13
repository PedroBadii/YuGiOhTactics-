package org.ayed.aplicacion;

import java.util.List;
import java.util.Optional;

/**
 * Proyección de solo lectura del estado necesario para presentar una partida.
 */
public final class VistaPartida {
    private final EstadoPartidaAplicacion estado;
    private final int nivelActual;
    private final int maximoCombates;
    private final int componentesInicialesRestantes;
    private final boolean recompensaPendiente;
    private final int oro;
    private final int costoRefresco;
    private final int primeraFilaAliada;
    private final int cantidadFilas;
    private final int cantidadColumnas;
    private final List<Optional<Campeon>> banco;
    private final List<Optional<Campeon>> ofertas;
    private final List<List<Optional<Campeon>>> tablero;
    private final List<String> inventario;
    private final List<Componente> componentes;
    private final List<Sinergia> sinergiasAliadas;

    public VistaPartida(
            EstadoPartidaAplicacion estado,
            int nivelActual,
            int maximoCombates,
            int componentesInicialesRestantes,
            boolean recompensaPendiente,
            int oro,
            int costoRefresco,
            int primeraFilaAliada,
            int cantidadFilas,
            int cantidadColumnas,
            List<Optional<Campeon>> banco,
            List<Optional<Campeon>> ofertas,
            List<List<Optional<Campeon>>> tablero,
            List<String> inventario,
            List<Componente> componentes,
            List<Sinergia> sinergiasAliadas) {
        this.estado = estado;
        this.nivelActual = nivelActual;
        this.maximoCombates = maximoCombates;
        this.componentesInicialesRestantes = componentesInicialesRestantes;
        this.recompensaPendiente = recompensaPendiente;
        this.oro = oro;
        this.costoRefresco = costoRefresco;
        this.primeraFilaAliada = primeraFilaAliada;
        this.cantidadFilas = cantidadFilas;
        this.cantidadColumnas = cantidadColumnas;
        this.banco = List.copyOf(banco);
        this.ofertas = List.copyOf(ofertas);
        this.tablero = copiarTablero(tablero);
        this.inventario = List.copyOf(inventario);
        this.componentes = List.copyOf(componentes);
        this.sinergiasAliadas = List.copyOf(sinergiasAliadas);
    }

    public EstadoPartidaAplicacion obtenerEstado() {
        return this.estado;
    }

    public int obtenerNivelActual() {
        return this.nivelActual;
    }

    public int obtenerMaximoCombates() {
        return this.maximoCombates;
    }

    public int obtenerComponentesInicialesRestantes() {
        return this.componentesInicialesRestantes;
    }

    public boolean hayRecompensaPendiente() {
        return this.recompensaPendiente;
    }

    public int obtenerOro() {
        return this.oro;
    }

    public int obtenerCostoRefresco() {
        return this.costoRefresco;
    }

    public int obtenerPrimeraFilaAliada() {
        return this.primeraFilaAliada;
    }

    public int obtenerCantidadFilas() {
        return this.cantidadFilas;
    }

    public int obtenerCantidadColumnas() {
        return this.cantidadColumnas;
    }

    public List<Optional<Campeon>> obtenerBanco() {
        return this.banco;
    }

    public List<Optional<Campeon>> obtenerOfertas() {
        return this.ofertas;
    }

    public Optional<Campeon> obtenerCampeonEnTablero(int fila, int columna) {
        Optional<Campeon> campeon = this.tablero.get(fila).get(columna);
        return campeon;
    }

    public List<String> obtenerInventario() {
        return this.inventario;
    }

    public List<Componente> obtenerComponentes() {
        return this.componentes;
    }

    public List<Sinergia> obtenerSinergiasAliadas() {
        return this.sinergiasAliadas;
    }

    private List<List<Optional<Campeon>>> copiarTablero(
            List<List<Optional<Campeon>>> tablero) {
        List<List<Optional<Campeon>>> copia = tablero.stream()
                .map(List::copyOf)
                .toList();
        return copia;
    }

    public record Campeon(
            String nombre,
            String abreviatura,
            String rareza,
            int costo,
            int estrellas,
            int vidaActual,
            int manaActual,
            String estrellaGuardiana,
            String tipo,
            String habilidad,
            EstadisticasCampeon estadisticas,
            List<String> objetos) {
        public Campeon {
            objetos = List.copyOf(objetos);
        }
    }

    public record Componente(String nombre, String estadistica, int bonificacion) {
    }

    public record Sinergia(
            String nombre,
            int cantidadCampeones,
            int nivel,
            int bonificacion,
            String estadistica) {
    }
}
