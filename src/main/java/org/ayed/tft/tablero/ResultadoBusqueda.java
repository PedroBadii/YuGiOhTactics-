package org.ayed.tft.tablero;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Pila;
import org.ayed.tda.vector.VectorDinamico;

/**
 * Resultado inmutable de un recorrido en anchura.
 * <p>
 * Los diccionarios internos no se exponen y solo se consultan para obtener
 * distancias y reconstruir caminos.
 */
public final class ResultadoBusqueda {
    private static final int DISTANCIA_INALCANZABLE = -1;

    private final Diccionario<Posicion, Integer> distancias;
    private final Diccionario<Posicion, Posicion> predecesores;

    ResultadoBusqueda(
            Diccionario<Posicion, Integer> distancias,
            Diccionario<Posicion, Posicion> predecesores) {
        this.distancias = distancias;
        this.predecesores = predecesores;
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
     * @param destino Posición final. No puede ser nula.
     * @return posiciones del camino, incluyendo origen y destino, o un vector
     *         vacío si el destino no fue alcanzado.
     * @throws IllegalArgumentException si el destino es nulo.
     */
    public VectorDinamico<Posicion> obtenerCaminoHasta(Posicion destino) {
        if (destino == null) {
            throw new IllegalArgumentException();
        }

        VectorDinamico<Posicion> camino = new VectorDinamico<>();
        if (distancias.obtenerValor(destino) != null) {
            Pila<Posicion> caminoInverso = new Pila<>();
            Posicion actual = destino;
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
