package org.ayed.tda.conjunto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega3")
class ConjuntoTest {
    private static final int TAMANIO = 32;

    private Conjunto<String> conjunto;

    @BeforeEach
    void setUp() {
        conjunto = new Conjunto<>(TAMANIO);
    }

    @Test
    void Conjunto_recien_creado_debe_estar_vacio() {
        assertTrue(conjunto.vacio());
        assertEquals(0, conjunto.tamanio());

        conjunto.agregar("uno");

        assertFalse(conjunto.vacio(), "Con un dato adentro ya no está vacío.");
        assertEquals(1, conjunto.tamanio());
    }

    @Test
    void Agregar_un_dato_nuevo_debe_devolver_true_y_guardarlo() {
        assertTrue(conjunto.agregar("uno"));
        assertTrue(conjunto.contiene("uno"));
        assertEquals(1, conjunto.tamanio());
    }

    @Test
    void Agregar_un_dato_repetido_no_debe_duplicarlo() {
        conjunto.agregar("uno");

        assertFalse(conjunto.agregar("uno"), "Un conjunto no admite repetidos.");
        assertEquals(1, conjunto.tamanio());
    }

    @Test
    void Eliminar_un_dato_presente_debe_devolver_true_y_quitarlo() {
        conjunto.agregar("uno");

        assertTrue(conjunto.eliminar("uno"));
        assertFalse(conjunto.contiene("uno"));
        assertTrue(conjunto.vacio());
    }

    @Test
    void Eliminar_un_dato_ausente_debe_devolver_false() {
        assertFalse(conjunto.eliminar("ausente"));
    }

    @Test
    void Debe_guardar_mas_datos_que_su_tamanio_inicial() {
        for (int i = 0; i < TAMANIO * 4; i++) {
            conjunto.agregar("dato" + i);
        }

        assertEquals(TAMANIO * 4, conjunto.tamanio());
        for (int i = 0; i < TAMANIO * 4; i++) {
            assertTrue(conjunto.contiene("dato" + i),
                    "Las colisiones no pueden perder datos: falta el dato " + i);
        }
    }

    @Test
    void Constructor_de_copia_debe_ser_independiente() {
        conjunto.agregar("uno");
        conjunto.agregar("dos");

        Conjunto<String> copia = new Conjunto<>(conjunto);
        copia.agregar("tres");

        assertEquals(2, conjunto.tamanio(), "Modificar la copia no toca el original.");
        assertEquals(3, copia.tamanio());
        assertTrue(copia.contiene("uno"));
    }
}
