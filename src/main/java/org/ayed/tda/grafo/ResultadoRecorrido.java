package org.ayed.tda.grafo;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Pila;
import org.ayed.tda.vector.VectorDinamico;

/**
 * Resultado de un recorrido en anchura.
 *
 * @param <T> Tipo de los vértices recorridos.
 */
public final class ResultadoRecorrido<T> {
    private static final int DISTANCIA_INALCANZABLE = -1;

    private final Diccionario<T, Integer> distancias;
    private final Diccionario<T, T> predecesores;

    ResultadoRecorrido(
            Diccionario<T, Integer> distancias,
            Diccionario<T, T> predecesores) {
        this.distancias = distancias;
        this.predecesores = predecesores;
    }

    /**
     * Obtiene la distancia mínima en cantidad de aristas desde el origen.
     *
     * @param destino Vértice a consultar. No puede ser nulo.
     * @return la distancia mínima o {@value #DISTANCIA_INALCANZABLE} si no fue alcanzado.
     * @throws IllegalArgumentException si el destino es nulo.
     */
    public int obtenerDistancia(T destino) {
        if (destino == null) {
            throw new IllegalArgumentException();
        }

        Integer distanciaEncontrada = distancias.obtenerValor(destino);
        int distancia = DISTANCIA_INALCANZABLE;
        if (distanciaEncontrada != null) {
            distancia = distanciaEncontrada;
        }
        return distancia;
    }

    /**
     * Reconstruye el camino mínimo desde el origen hasta el destino.
     *
     * @param destino Vértice final. No puede ser nulo.
     * @return vértices del camino, incluyendo origen y destino, o un vector vacío
     *         si el destino no fue alcanzado.
     * @throws IllegalArgumentException si el destino es nulo.
     */
    public VectorDinamico<T> obtenerCaminoHasta(T destino) {
        if (destino == null) {
            throw new IllegalArgumentException();
        }

        VectorDinamico<T> camino = new VectorDinamico<>();
        if (distancias.obtenerValor(destino) != null) {
            Pila<T> caminoInverso = new Pila<>();
            T actual = destino;
            while (actual != null) {
                caminoInverso.agregar(actual);
                actual = predecesores.obtenerValor(actual);
            }
            while (!caminoInverso.vacio()) {
                camino.agregar(caminoInverso.eliminar());
            }
        }
        return camino;
    }
}
