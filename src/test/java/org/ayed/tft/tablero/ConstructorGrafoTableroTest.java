package org.ayed.tft.tablero;

import org.ayed.tda.grafo.ExcepcionGrafo;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega3")
class ConstructorGrafoTableroTest {
    private static final int FILA_CERO = 0;
    private static final int FILA_CENTRO = 1;
    private static final int COLUMNA_CERO = 0;
    private static final int COLUMNA_CENTRO = 1;
    private static final int COLUMNA_DERECHA = 2;
    private static final int PESO_MOVIMIENTO = 1;

    @Test
    void Debe_incluir_el_origen_ocupado_y_conectar_solo_casillas_ortogonales_libres() {
        Tablero tablero = new Tablero(3, 3);
        Posicion origen = new Posicion(FILA_CENTRO, COLUMNA_CENTRO);
        Posicion bloqueada = new Posicion(FILA_CENTRO, COLUMNA_DERECHA);
        tablero.colocar(FILA_CENTRO, COLUMNA_CENTRO, campeon("Origen"));
        tablero.colocar(FILA_CENTRO, COLUMNA_DERECHA, campeon("Bloqueo"));

        Grafo<Posicion> grafo = tablero.construirGrafo(origen);

        assertEquals(3, grafo.obtenerAdyacentes(origen).size());
        assertEquals(PESO_MOVIMIENTO,
                grafo.obtenerArista(origen, new Posicion(FILA_CERO, COLUMNA_CENTRO)));
        assertFalse(grafo.obtenerAdyacentes(origen).containsKey(new Posicion(FILA_CERO, COLUMNA_CERO)));
        assertThrows(ExcepcionGrafo.class, () -> grafo.obtenerAdyacentes(bloqueada));
    }

    @Test
    void Debe_reflejar_los_cambios_de_ocupacion_al_reconstruirse() {
        Tablero tablero = new Tablero(1, 3);
        Posicion origen = new Posicion(FILA_CERO, COLUMNA_CERO);
        Posicion casillaIntermedia = new Posicion(FILA_CERO, COLUMNA_CENTRO);
        tablero.colocar(FILA_CERO, COLUMNA_CERO, campeon("Origen"));
        tablero.colocar(FILA_CERO, COLUMNA_CENTRO, campeon("Bloqueo"));

        Grafo<Posicion> grafoAntes = tablero.construirGrafo(origen);
        tablero.quitar(FILA_CERO, COLUMNA_CENTRO);
        Grafo<Posicion> grafoDespues = tablero.construirGrafo(origen);

        assertTrue(grafoAntes.obtenerAdyacentes(origen).isEmpty());
        assertTrue(grafoDespues.obtenerAdyacentes(origen).containsKey(casillaIntermedia));
        assertEquals(PESO_MOVIMIENTO,
                grafoDespues.obtenerArista(casillaIntermedia, new Posicion(FILA_CERO, COLUMNA_DERECHA)));
    }

    @Test
    void Debe_rechazar_un_origen_nulo_o_fuera_del_tablero() {
        Tablero tablero = new Tablero(3, 3);

        assertThrows(IllegalArgumentException.class, () -> tablero.construirGrafo(null));
        assertThrows(PosicionInvalidaException.class,
                () -> tablero.construirGrafo(new Posicion(3, COLUMNA_CERO)));
    }

    private Campeon campeon(String nombre) {
        return new Campeon(nombre, Rareza.COMUN, new Estadisticas(100, 20, 1, 60, 50, 10));
    }
}
