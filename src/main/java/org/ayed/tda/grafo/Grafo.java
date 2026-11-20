package org.ayed.tda.grafo;

import java.util.HashMap;
import java.util.Map;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Lista;

/**
 * Esta implementación de Grafo representa un grafo no
 * dirigido.
 * Admite tipo genérico para indicarle el tipo de dato
 * de los vértices. Esto permite agregar datos/comportamiento
 * a los vértices (por ejemplo, si queremos buscar un AEM en
 * un contexto de red social), además de permitir la
 * implementación del algoritmo A*, donde la heurística se
 * define a partir de los vértices.
 */
public class Grafo<T> {
    private static final int DISTANCIA_INICIAL = 0;
    private static final int COSTO_POR_ARISTA = 1;

    protected final Map<T, Map<T, Integer>> adyacencias;
    protected static final int INFINITO = 99999; // Ajustar si es necesario.
    protected static final int SIN_PESO = 1; // Ajustar si es necesario.

    /**
     * Constructor de Grafo.
     */
    public Grafo() {
        adyacencias = new HashMap<>();
    }

    /**
     * Constructor de copia de Grafo.
     *
     * @param grafo Grafo a copiar.
     *              No puede ser nulo.
     * @throws ExcepcionGrafo si el grafo es nulo.
     */
    public Grafo(Grafo<T> grafo) {
        if (grafo == null) {
            throw new ExcepcionGrafo("El grafo no puede ser nulo.");
        }
        adyacencias = new HashMap<>();
        for (T vertice : grafo.adyacencias.keySet()) {
            adyacencias.put(vertice, new HashMap<>(grafo.obtenerAdyacentes(vertice)));
        }
    }

    /**
     * Agrega un vértice no existente al grafo.
     *
     * @param vertice Vértice a agregar.
     *                No puede ser nulo.
     *                No puede existir previamente en el grafo.
     * @throws ExcepcionGrafo si el vértice es nulo,
     *                        o si ya existía en el grafo.
     */
    public void agregarVertice(T vertice) {
        if (vertice == null) {
            throw new ExcepcionGrafo("El vértice no puede ser nulo.");
        }
        if (adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice ya existe.");
        }
        adyacencias.put(vertice, new HashMap<>());
    }

    /**
     * Elimina un vértice del grafo, junto con todas las
     * adyacencias.
     *
     * @param vertice Vértice a eliminar.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si el vértice no existe en el grafo.
     */
    public void eliminarVertice(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice no existe.");
        }
        adyacencias.remove(vertice);
        for (Map<T, Integer> adyacente : adyacencias.values()) {
            adyacente.remove(vertice);
        }
    }

    /**
     * Agrega una arista al grafo. Sobreescribe una arista anterior,
     * si existía.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo.
     */
    public void agregarArista(T origen, T destino, int peso) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        obtenerAdyacentes(origen).put(destino, peso);
        obtenerAdyacentes(destino).put(origen, peso);
    }

    /**
     * Elimina una arista del grafo. Si no existe, no hace nada.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo.
     */
    public void eliminarArista(T origen, T destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        obtenerAdyacentes(origen).remove(destino);
        obtenerAdyacentes(destino).remove(origen);
    }

    /**
     * Obtiene una arista existente del grafo.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo, o si la arista
     *                        no existe en el grafo.
     */
    public int obtenerArista(T origen, T destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        if (!obtenerAdyacentes(origen).containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no existe.");
        }
        return obtenerAdyacentes(origen).get(destino);
    }

    /**
     * Obtiene las adyacencias de un vértice existente del grafo.
     *
     * @param vertice Vértice a obtener.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si el vértice no existe en el grafo.
     */
    public Map<T, Integer> obtenerAdyacentes(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice no existe.");
        }
        return adyacencias.get(vertice);
    }

    /**
     * Obtiene una lista propia de los vértices adyacentes a uno existente.
     *
     * @param vertice Vértice cuyos vecinos se consultan.
     * @return lista de vértices adyacentes.
     * @throws ExcepcionGrafo si el vértice no existe en el grafo.
     */
    public Lista<T> obtenerVecinos(T vertice) {
        Lista<T> vecinos = new Lista<>();
        for (T vecino : obtenerAdyacentes(vertice).keySet()) {
            vecinos.agregar(vecino);
        }
        return vecinos;
    }

    /**
     * Recorre en anchura todos los vértices alcanzables desde el origen.
     * <p>
     * Cada arista cuenta como un paso; el resultado es un camino de costo
     * mínimo cuando todas las aristas tienen el mismo peso.
     *
     * @param origen Vértice desde el que comienza el recorrido. No puede ser nulo
     *               y debe pertenecer al grafo.
     * @param capacidadMaxima Cantidad máxima de vértices que se espera recorrer.
     *                        Debe ser mayor a cero.
     * @return resultado con distancias mínimas y predecesores.
     * @throws IllegalArgumentException si el origen es nulo o la capacidad no
     *                                  es mayor a cero.
     * @throws ExcepcionGrafo si el origen no pertenece al grafo.
     */
    public ResultadoRecorrido<T> recorrerEnAnchura(T origen, int capacidadMaxima) {
        if (origen == null || capacidadMaxima <= DISTANCIA_INICIAL) {
            throw new IllegalArgumentException();
        }

        obtenerAdyacentes(origen);

        Cola<T> pendientes = new Cola<>();
        Diccionario<T, Integer> distancias = new Diccionario<>(capacidadMaxima);
        Diccionario<T, T> predecesores = new Diccionario<>(capacidadMaxima);

        pendientes.agregar(origen);
        distancias.agregar(origen, DISTANCIA_INICIAL);

        while (!pendientes.vacio()) {
            T actual = pendientes.eliminar();
            Lista<T> vecinos = obtenerVecinos(actual);
            Iterador<T> iteradorVecinos = vecinos.iterador();
            while (iteradorVecinos.haySiguiente()) {
                T vecino = iteradorVecinos.dato();
                if (distancias.obtenerValor(vecino) == null) {
                    int distanciaVecino =
                            distancias.obtenerValor(actual) + COSTO_POR_ARISTA;
                    distancias.agregar(vecino, distanciaVecino);
                    predecesores.agregar(vecino, actual);
                    pendientes.agregar(vecino);
                }
                iteradorVecinos.siguiente();
            }
        }

        return new ResultadoRecorrido<>(distancias, predecesores);
    }
}
