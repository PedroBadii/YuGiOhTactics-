package org.ayed.tft.tablero;

import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.vector.VectorDinamico;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega3")
class BuscadorCaminosTest {
    private static final int CAPACIDAD_GRAFO = 4;
    private static final int PESO_POR_PASO = 1;
    private static final int DISTANCIA_ESPERADA = 2;
    private static final int CANTIDAD_POSICIONES_ESPERADA = 3;
    private static final int DISTANCIA_INALCANZABLE = -1;
    private static final int FILA_CERO = 0;
    private static final int COLUMNA_CERO = 0;
    private static final int FILA_CENTRO = 1;
    private static final int COLUMNA_CENTRO = 1;

    @Test
    void Debe_encontrar_un_camino_minimo_y_reconstruirlo() {
        Posicion origen = new Posicion(FILA_CENTRO, COLUMNA_CENTRO);
        Posicion arriba = new Posicion(FILA_CERO, COLUMNA_CENTRO);
        Posicion izquierda = new Posicion(FILA_CENTRO, COLUMNA_CERO);
        Posicion destino = new Posicion(FILA_CERO, COLUMNA_CERO);

        Grafo<Posicion> grafo = new Grafo<>();
        grafo.agregarVertice(origen);
        grafo.agregarVertice(arriba);
        grafo.agregarVertice(izquierda);
        grafo.agregarVertice(destino);
        grafo.agregarArista(origen, arriba, PESO_POR_PASO);
        grafo.agregarArista(origen, izquierda, PESO_POR_PASO);
        grafo.agregarArista(arriba, destino, PESO_POR_PASO);
        grafo.agregarArista(izquierda, destino, PESO_POR_PASO);

        BuscadorCaminos buscador = new BuscadorCaminos();
        ResultadoBusqueda resultado =
                buscador.recorrerEnAnchura(grafo, origen, CAPACIDAD_GRAFO);
        VectorDinamico<Posicion> camino = resultado.obtenerCaminoHasta(destino);

        assertEquals(DISTANCIA_ESPERADA, resultado.obtenerDistancia(destino));
        assertEquals(CANTIDAD_POSICIONES_ESPERADA, camino.tamanio());
        assertEquals(origen, camino.obtener(FILA_CERO));
        assertEquals(destino, camino.obtener(camino.tamanio() - 1));
    }

    @Test
    void Destino_aislado_debe_resultar_inalcanzable() {
        Posicion origen = new Posicion(FILA_CERO, COLUMNA_CERO);
        Posicion destino = new Posicion(FILA_CENTRO, COLUMNA_CENTRO);

        Grafo<Posicion> grafo = new Grafo<>();
        grafo.agregarVertice(origen);
        grafo.agregarVertice(destino);

        BuscadorCaminos buscador = new BuscadorCaminos();
        ResultadoBusqueda resultado =
                buscador.recorrerEnAnchura(grafo, origen, CAPACIDAD_GRAFO);

        assertEquals(DISTANCIA_INALCANZABLE, resultado.obtenerDistancia(destino));
        assertTrue(resultado.obtenerCaminoHasta(destino).vacio());
    }
}
