package org.ayed.tft.tablero;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class TableroTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;

    private Tablero tablero;

    private Campeon campeon(String nombre) {
        return new Campeon(nombre, Rareza.COMUN, new Estadisticas(100, 20, 1, 60, 50, 10));
    }

    @BeforeEach
    void setUp() {
        tablero = new Tablero(FILAS, COLUMNAS);
    }

    @Test
    void Tablero_recien_creado_debe_estar_vacio() {
        assertEquals(FILAS, tablero.obtenerFilas());
        assertEquals(COLUMNAS, tablero.obtenerColumnas());
        assertEquals(0, tablero.obtenerCantidad());
    }

    @Test
    void Constructor_con_dimensiones_invalidas_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Tablero(0, COLUMNAS));
        assertThrows(IllegalArgumentException.class, () -> new Tablero(FILAS, 0));
        assertThrows(IllegalArgumentException.class, () -> new Tablero(-1, COLUMNAS));
    }

    @Test
    void Colocar_debe_dejar_el_campeon_en_su_celda() {
        Campeon garen = campeon("Garen");

        tablero.colocar(4, 3, garen);

        assertEquals(garen, tablero.obtener(4, 3));
        assertEquals(1, tablero.obtenerCantidad());
    }

    @Test
    void Obtener_una_celda_vacia_debe_devolver_null() {
        tablero.colocar(4, 3, campeon("Garen"));

        assertNotNull(tablero.obtener(4, 3), "La celda ocupada tiene su campeón.");
        assertNull(tablero.obtener(0, 0), "La celda vacía no tiene ninguno.");
    }

    @Test
    void Colocar_sobre_una_celda_ocupada_debe_fallar() {
        tablero.colocar(4, 3, campeon("Garen"));

        assertThrows(EspacioOcupadoException.class, () -> tablero.colocar(4, 3, campeon("Darius")));
    }

    @Test
    void Colocar_un_campeon_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> tablero.colocar(4, 3, null));
    }

    @Test
    void Colocar_fuera_del_tablero_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> tablero.colocar(-1, 0, campeon("Garen")));
        assertThrows(PosicionInvalidaException.class, () -> tablero.colocar(FILAS, 0, campeon("Garen")));
        assertThrows(PosicionInvalidaException.class, () -> tablero.colocar(0, COLUMNAS, campeon("Garen")));
    }

    @Test
    void Quitar_debe_devolver_el_campeon_y_vaciar_la_celda() {
        Campeon garen = campeon("Garen");
        tablero.colocar(4, 3, garen);

        assertEquals(garen, tablero.quitar(4, 3));
        assertNull(tablero.obtener(4, 3));
        assertEquals(0, tablero.obtenerCantidad());
    }

    @Test
    void Quitar_de_una_celda_vacia_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> tablero.quitar(4, 3));
    }

    @Test
    void Mover_debe_vaciar_el_origen_y_ocupar_el_destino() {
        Campeon garen = campeon("Garen");
        tablero.colocar(4, 3, garen);

        tablero.mover(4, 3, 5, 6);

        assertNull(tablero.obtener(4, 3));
        assertEquals(garen, tablero.obtener(5, 6));
        assertEquals(1, tablero.obtenerCantidad(), "Mover no cambia la cantidad de campeones.");
    }

    @Test
    void Mover_desde_una_celda_vacia_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> tablero.mover(4, 3, 5, 6));
    }

    @Test
    void Mover_a_una_celda_ocupada_debe_fallar() {
        tablero.colocar(4, 3, campeon("Garen"));
        tablero.colocar(5, 6, campeon("Darius"));

        assertThrows(EspacioOcupadoException.class, () -> tablero.mover(4, 3, 5, 6));
    }

    @Test
    void Mover_fuera_del_tablero_debe_fallar() {
        tablero.colocar(4, 3, campeon("Garen"));

        assertThrows(PosicionInvalidaException.class, () -> tablero.mover(4, 3, FILAS, 0));
    }
}
