package org.ayed.tda.grafo;

import org.ayed.tda.vector.VectorDinamico;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega3")
class RecorridoEnAnchuraTest {
    private static final int CAPACIDAD_GRAFO = 5;
    private static final int DISTANCIA_ESPERADA = 2;
    private static final int CANTIDAD_VERTICES_CAMINO = 3;

    @Test
    void Debe_hallar_el_camino_minimo_y_reconstruirlo_en_un_grafo_generico() {
        Grafo<String> grafo = new Grafo<>();
        grafo.agregarVertice("origen");
        grafo.agregarVertice("arriba");
        grafo.agregarVertice("abajo");
        grafo.agregarVertice("destino");
        grafo.agregarVertice("aislado");
        grafo.agregarArista("origen", "arriba", 1);
        grafo.agregarArista("origen", "abajo", 1);
        grafo.agregarArista("arriba", "destino", 1);
        grafo.agregarArista("abajo", "destino", 1);

        ResultadoRecorrido<String> resultado =
                grafo.recorrerEnAnchura("origen", CAPACIDAD_GRAFO);
        VectorDinamico<String> camino = resultado.obtenerCaminoHasta("destino");

        assertEquals(DISTANCIA_ESPERADA, resultado.obtenerDistancia("destino"));
        assertEquals(CANTIDAD_VERTICES_CAMINO, camino.tamanio());
        assertEquals("origen", camino.obtener(0));
        assertEquals("destino", camino.obtener(camino.tamanio() - 1));
        assertEquals(-1, resultado.obtenerDistancia("aislado"));
        assertTrue(resultado.obtenerCaminoHasta("aislado").vacio());
    }

    @Test
    void El_origen_debe_tener_distancia_cero_y_camino_de_un_vertice() {
        Grafo<String> grafo = new Grafo<>();
        grafo.agregarVertice("unico");

        ResultadoRecorrido<String> resultado =
                grafo.recorrerEnAnchura("unico", CAPACIDAD_GRAFO);

        assertEquals(0, resultado.obtenerDistancia("unico"));
        assertEquals(1, resultado.obtenerCaminoHasta("unico").tamanio());
    }

    @Test
    void Debe_rechazar_parametros_invalidos_y_origen_ausente() {
        Grafo<String> grafo = new Grafo<>();
        grafo.agregarVertice("origen");

        assertThrows(IllegalArgumentException.class,
                () -> grafo.recorrerEnAnchura(null, CAPACIDAD_GRAFO));
        assertThrows(IllegalArgumentException.class,
                () -> grafo.recorrerEnAnchura("origen", 0));
        assertThrows(ExcepcionGrafo.class,
                () -> grafo.recorrerEnAnchura("ausente", CAPACIDAD_GRAFO));
    }
}
