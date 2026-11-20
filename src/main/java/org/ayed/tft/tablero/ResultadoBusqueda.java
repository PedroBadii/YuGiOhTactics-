package org.ayed.tft.tablero;

import org.ayed.tda.grafo.ResultadoRecorrido;
import org.ayed.tda.vector.VectorDinamico;

/**
 * Resultado inmutable de un recorrido en anchura.
 * <p>
 * Los diccionarios internos no se exponen y solo se consultan para obtener
 * distancias y reconstruir caminos.
 */
public final class ResultadoBusqueda {
    private final ResultadoRecorrido<Posicion> recorrido;

    ResultadoBusqueda(ResultadoRecorrido<Posicion> recorrido) {
        this.recorrido = recorrido;
    }

    /**
     * Obtiene la cantidad mínima de pasos desde el origen hasta el destino.
     *
     * @param destino Posición a consultar. No puede ser nula.
     * @return la distancia mínima, o {@value #DISTANCIA_INALCANZABLE} si no
     *         fue alcanzada por el recorrido.
     * @throws IllegalArgumentException si el destino es nulo.
     */
    public int obtenerDistancia(Posicion destino) {
        if (destino == null) {
            throw new IllegalArgumentException();
        }
        return recorrido.obtenerDistancia(destino);
    }

    /**
     * Reconstruye el camino mínimo desde el origen hasta el destino.
     *
     * @param destino Posición final. No puede ser nula.
     * @return posiciones del camino, incluyendo origen y destino, o un vector
     *         vacío si el destino no fue alcanzado.
     * @throws IllegalArgumentException si el destino es nulo.
     */
    public VectorDinamico<Posicion> obtenerCaminoHasta(Posicion destino) {
        if (destino == null) {
            throw new IllegalArgumentException();
        }
        return recorrido.obtenerCaminoHasta(destino);
    }
}
