package org.ayed.tft.tablero;

import org.ayed.tda.grafo.ExcepcionGrafo;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.ResultadoRecorrido;

/**
 * Recorre en anchura un grafo de posiciones del tablero.
 * <p>
 * Se asume que todas las aristas representan un paso de igual costo y conectan
 * posiciones ortogonalmente adyacentes.
 */
public final class BuscadorCaminos {
    private static final int VALOR_CERO = 0;

    /**
     * Recorre todos los vértices alcanzables desde el origen.
     *
     * @param grafo            Grafo del tablero. No puede ser nulo.
     * @param origen           Posición desde la que comienza el recorrido.
     *                         No puede ser nula y debe pertenecer al grafo.
     * @param capacidadMaxima  Cantidad máxima de vértices que puede tener el grafo.
     *                         Debe ser mayor a cero.
     * @return resultado con las distancias mínimas y los predecesores encontrados.
     * @throws IllegalArgumentException si el grafo o el origen son nulos, o la
     *                                  capacidad no es mayor a cero.
     * @throws ExcepcionGrafo si el origen no pertenece al grafo.
     */
    public ResultadoBusqueda recorrerEnAnchura(
            Grafo<Posicion> grafo, Posicion origen, int capacidadMaxima) {
        if (grafo == null || origen == null || capacidadMaxima <= VALOR_CERO) {
            throw new IllegalArgumentException();
        }

        ResultadoRecorrido<Posicion> recorrido =
                grafo.recorrerEnAnchura(origen, capacidadMaxima);
        return new ResultadoBusqueda(recorrido);
    }
}
