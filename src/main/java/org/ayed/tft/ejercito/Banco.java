package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorEstatico;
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
     *
     * @throws IllegalArgumentException si la capacidad no es mayor a cero.
     */

    private final int capacidad;

    //Agrego cantidad de campeones en el banco en el momento
    private int espaciosOcupados;

    //Contenedor de capacidad fija para los espacios en memoria para almacenar campeones
    private VectorEstatico<Campeon> campeones;

    public Banco(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException();
        } else {
            this.capacidad = capacidad;
            this.espaciosOcupados = 0;
            this.campeones = new VectorEstatico<Campeon>(capacidad);
        }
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
        int posicionOcupada = -1;//inicializo en -1 para que el compilador funcione
        if (campeon == null) {
            throw new IllegalArgumentException();
        } else if (this.capacidad == this.espaciosOcupados) {
            throw new BancoLlenoException();
        } else {
            int i = 0;
            boolean colocado = false;
            while (i < this.capacidad && !colocado) {
                if (this.campeones.obtener(i) == null) {
                    this.campeones.asignar(i, campeon);
                    this.espaciosOcupados++;
                    colocado = true;
                    posicionOcupada = i;
                }
                i++;
            }
        }
        return posicionOcupada;
    }

    /**
     * Coloca un campeón en la posición indicada del banco.
     *
     * @param campeon Campeón a colocar. No puede ser nulo.
     * @param indice  Posición donde se coloca el campeón.
     *                Debe estar dentro del banco y libre.
     * @throws IllegalArgumentException si el campeón es nulo.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está ocupada.
     */
    public void colocar(Campeon campeon, int indice) {
        if (campeon == null) {
            throw new IllegalArgumentException();
        }
        if (indice < 0 || indice >= capacidad || campeones.obtener(indice) != null) {
            throw new PosicionInvalidaException();
        }

        campeones.asignar(indice, campeon);
        espaciosOcupados++;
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
        if (indice < 0 || indice >= this.capacidad) {
            throw new PosicionInvalidaException();
        } else {
            //según yo no hace falta un if para el caso null porque el vector inicializó en null
            return this.campeones.obtener(indice);
        }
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
        Campeon campeonRemovido = null;
        if (indice < 0 || indice >= this.capacidad || this.campeones.obtener(indice) == null) {
            throw new PosicionInvalidaException();
        } else {
            campeonRemovido = this.campeones.obtener(indice);
            this.campeones.limpiar(indice);
            this.espaciosOcupados--;
        }
        return campeonRemovido;
    }

    /**
     * Obtiene la cantidad de posiciones del banco.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidad() {
        return this.capacidad;
    }

    /**
     * Obtiene la cantidad de campeones que hay en el banco.
     *
     * @return la cantidad de posiciones ocupadas.
     */
    public int obtenerCantidad() {
        return this.espaciosOcupados;
    }
}
