package org.ayed.tft.tablero;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.ExcepcionGrafo;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Cola;

/**
 * Recorre en anchura un grafo de posiciones del tablero.
 * <p>
 * Se asume que todas las aristas representan un paso de igual costo y conectan
 * posiciones ortogonalmente adyacentes.
 */
public final class BuscadorCaminos {
    private static final int VALOR_CERO = 0;
    private static final int COSTO_POR_PASO = 1;
    private static final int DISTANCIA_INALCANZABLE = -1;
    private static final int DESPLAZAMIENTO_FILA_ARRIBA = -1;
    private static final int DESPLAZAMIENTO_COLUMNA_ARRIBA = 0;
    private static final int DESPLAZAMIENTO_FILA_ABAJO = 1;
    private static final int DESPLAZAMIENTO_COLUMNA_ABAJO = 0;
    private static final int DESPLAZAMIENTO_FILA_IZQUIERDA = 0;
    private static final int DESPLAZAMIENTO_COLUMNA_IZQUIERDA = -1;
    private static final int DESPLAZAMIENTO_FILA_DERECHA = 0;
    private static final int DESPLAZAMIENTO_COLUMNA_DERECHA = 1;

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

        grafo.obtenerAdyacentes(origen);

        Cola<Posicion> pendientes = new Cola<>();
        Diccionario<Posicion, Integer> distancias = new Diccionario<>(capacidadMaxima);
        Diccionario<Posicion, Posicion> predecesores = new Diccionario<>(capacidadMaxima);

        pendientes.agregar(origen);
        distancias.agregar(origen, VALOR_CERO);

        while (!pendientes.vacio()) {
            Posicion actual = pendientes.eliminar();
            explorarVecino(grafo, actual, DESPLAZAMIENTO_FILA_ARRIBA,
                    DESPLAZAMIENTO_COLUMNA_ARRIBA, pendientes, distancias, predecesores);
            explorarVecino(grafo, actual, DESPLAZAMIENTO_FILA_ABAJO,
                    DESPLAZAMIENTO_COLUMNA_ABAJO, pendientes, distancias, predecesores);
            explorarVecino(grafo, actual, DESPLAZAMIENTO_FILA_IZQUIERDA,
                    DESPLAZAMIENTO_COLUMNA_IZQUIERDA, pendientes, distancias, predecesores);
            explorarVecino(grafo, actual, DESPLAZAMIENTO_FILA_DERECHA,
                    DESPLAZAMIENTO_COLUMNA_DERECHA, pendientes, distancias, predecesores);
        }

        return new ResultadoBusqueda(distancias, predecesores);
    }

    private void explorarVecino(
            Grafo<Posicion> grafo,
            Posicion actual,
            int desplazamientoFila,
            int desplazamientoColumna,
            Cola<Posicion> pendientes,
            Diccionario<Posicion, Integer> distancias,
            Diccionario<Posicion, Posicion> predecesores) {
        int filaVecina = actual.obtenerFila() + desplazamientoFila;
        int columnaVecina = actual.obtenerColumna() + desplazamientoColumna;

        if (filaVecina >= VALOR_CERO && columnaVecina >= VALOR_CERO) {
            Posicion vecina = new Posicion(filaVecina, columnaVecina);
            if (grafo.obtenerAdyacentes(actual).containsKey(vecina)
                    && distancias.obtenerValor(vecina) == null) {
                int distanciaVecina = distancias.obtenerValor(actual) + COSTO_POR_PASO;
                distancias.agregar(vecina, distanciaVecina);
                predecesores.agregar(vecina, actual);
                pendientes.agregar(vecina);
            }
        }
    }

}
