package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.objeto.Objeto;

/**
 * Estado completo de un ejército, independiente del formato en que se persiste.
 * <p>
 * Permite guardar y reconstruir un ejército sin exponer sus atributos internos.
 */
public final class InstantaneaEjercito {
    private final int oro;
    private final int nivel;
    private final VectorDinamico<CampeonEnBanco> campeonesEnBanco;
    private final VectorDinamico<CampeonEnTablero> campeonesEnTablero;
    private final VectorDinamico<Objeto> inventario;
    private final VectorDinamico<Reserva> reservas;

    /**
     * Crea una instantánea del estado de un ejército.
     *
     * @param oro               Oro disponible.
     * @param nivel             Nivel alcanzado.
     * @param campeonesEnBanco  Campeones del banco con su posición.
     *                          No puede ser nulo.
     * @param campeonesEnTablero Campeones desplegados con su posición.
     *                          No puede ser nulo.
     * @param inventario        Objetos del inventario. No puede ser nulo.
     * @param reservas          Copias que quedan en la tienda. No puede ser nulo.
     * @throws IllegalArgumentException si alguna colección es nula.
     */
    public InstantaneaEjercito(
            int oro,
            int nivel,
            VectorDinamico<CampeonEnBanco> campeonesEnBanco,
            VectorDinamico<CampeonEnTablero> campeonesEnTablero,
            VectorDinamico<Objeto> inventario,
            VectorDinamico<Reserva> reservas) {
        if (campeonesEnBanco == null || campeonesEnTablero == null
                || inventario == null || reservas == null) {
            throw new IllegalArgumentException();
        }
        this.oro = oro;
        this.nivel = nivel;
        this.campeonesEnBanco = campeonesEnBanco;
        this.campeonesEnTablero = campeonesEnTablero;
        this.inventario = inventario;
        this.reservas = reservas;
    }

    public int obtenerOro() {
        return oro;
    }

    public int obtenerNivel() {
        return nivel;
    }

    public VectorDinamico<CampeonEnBanco> obtenerCampeonesEnBanco() {
        return campeonesEnBanco;
    }

    public VectorDinamico<CampeonEnTablero> obtenerCampeonesEnTablero() {
        return campeonesEnTablero;
    }

    public VectorDinamico<Objeto> obtenerInventario() {
        return inventario;
    }

    public VectorDinamico<Reserva> obtenerReservas() {
        return reservas;
    }

    /**
     * Campeón guardado en una posición del banco.
     */
    public record CampeonEnBanco(
            int indice,
            String nombre,
            int estrellas,
            VectorDinamico<Objeto> objetos) {
    }

    /**
     * Campeón guardado en una celda del tablero.
     */
    public record CampeonEnTablero(
            int fila,
            int columna,
            String nombre,
            int estrellas,
            VectorDinamico<Objeto> objetos) {
    }

    /**
     * Copias de un campeón que quedan en la reserva de la tienda.
     */
    public record Reserva(String nombre, int cantidad) {
    }
}
