package org.ayed.tft.ejercito;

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
class BancoTest {
    private static final int CAPACIDAD = 9;

    private Banco banco;

    private Campeon campeon(String nombre) {
        return new Campeon(nombre, Rareza.COMUN, new Estadisticas(100, 20, 1, 60, 50, 10));
    }

    @BeforeEach
    void setUp() {
        banco = new Banco(CAPACIDAD);
    }

    @Test
    void Banco_recien_creado_debe_estar_vacio() {
        assertEquals(CAPACIDAD, banco.obtenerCapacidad());
        assertEquals(0, banco.obtenerCantidad());
    }

    @Test
    void Constructor_con_capacidad_invalida_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Banco(0));
        assertThrows(IllegalArgumentException.class, () -> new Banco(-1));
    }

    @Test
    void Colocar_debe_usar_la_primera_posicion_libre() {
        Campeon garen = campeon("Garen");

        assertEquals(0, banco.colocar(garen));
        assertEquals(1, banco.colocar(campeon("Darius")));
        assertEquals(garen, banco.obtener(0));
        assertEquals(2, banco.obtenerCantidad());
    }

    @Test
    void Colocar_debe_reutilizar_un_hueco_intermedio() {
        banco.colocar(campeon("Garen"));
        banco.colocar(campeon("Darius"));
        banco.colocar(campeon("Ashe"));
        banco.quitar(1);

        assertEquals(1, banco.colocar(campeon("Jinx")),
                "La primera posición libre es el hueco que dejó la baja.");
    }

    @Test
    void Colocar_un_campeon_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> banco.colocar(null));
    }

    @Test
    void Colocar_en_un_banco_lleno_debe_fallar() {
        for (int i = 0; i < CAPACIDAD; i++) {
            banco.colocar(campeon("Campeon" + i));
        }

        assertThrows(BancoLlenoException.class, () -> banco.colocar(campeon("Sobrante")));
    }

    @Test
    void Obtener_una_posicion_libre_debe_devolver_null() {
        banco.colocar(campeon("Garen"));

        assertNotNull(banco.obtener(0), "La posición ocupada tiene su campeón.");
        assertNull(banco.obtener(1), "La posición libre no tiene ninguno.");
    }

    @Test
    void Obtener_no_debe_quitar_el_campeon() {
        banco.colocar(campeon("Garen"));

        banco.obtener(0);

        assertEquals(1, banco.obtenerCantidad());
    }

    @Test
    void Quitar_debe_devolver_el_campeon_y_liberar_la_posicion() {
        Campeon garen = campeon("Garen");
        banco.colocar(garen);

        assertEquals(garen, banco.quitar(0));
        assertEquals(0, banco.obtenerCantidad());
        assertNull(banco.obtener(0));
    }

    @Test
    void Quitar_de_una_posicion_libre_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> banco.quitar(0));
    }

    @Test
    void Operar_fuera_de_rango_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> banco.obtener(-1));
        assertThrows(PosicionInvalidaException.class, () -> banco.obtener(CAPACIDAD));
        assertThrows(PosicionInvalidaException.class, () -> banco.quitar(CAPACIDAD));
    }
}
