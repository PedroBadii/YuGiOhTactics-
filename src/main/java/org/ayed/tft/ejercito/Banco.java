package org.ayed.tft.ejercito;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;

/**
 * Banco de campeones del jugador.
 * <p>
 * Guarda los campeones que el jugador compró pero no desplegó en el tablero.
 * Tiene una capacidad fija: las posiciones libres pueden estar intercaladas
 * entre posiciones ocupadas.
 */
public class Banco {
    /**
     * Constructor de Banco.
     *
     * @param capacidad Cantidad de posiciones del banco.
     *                  Debe ser mayor a cero.
     * @throws IllegalArgumentException si la capacidad no es mayor a cero.
     */
    public Banco(int capacidad) {
        // TODO: Completar.
    }

    /**
     * Coloca un campeón en la primera posición libre del banco.
     *
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @return la posición en la que quedó colocado.
     * @throws IllegalArgumentException si el campeón es nulo.
     * @throws BancoLlenoException      si no hay ninguna posición libre.
     */
    public int colocar(Campeon campeon) {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene el campeón que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición a consultar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Quita del banco el campeón que ocupa la posición indicada, dejándola libre.
     *
     * @param indice Posición a liberar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1 y estar ocupada.
     * @return el campeón que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public Campeon quitar(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de posiciones del banco.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidad() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene la cantidad de campeones que hay en el banco.
     *
     * @return la cantidad de posiciones ocupadas.
     */
    public int obtenerCantidad() {
        // TODO: Completar.
        return 0;
    }
}
