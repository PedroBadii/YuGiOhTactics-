package org.ayed.tda.conjunto;

import org.ayed.tda.comparador.Comparador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega2")
class ConjuntoOrdenadoTest {
    private ConjuntoOrdenado<Integer> conjunto;

    @BeforeEach
    void setUp() {
        conjunto = new ConjuntoOrdenado<>(new Comparador<Integer>() {
            @Override
            public int comparar(Integer dato1, Integer dato2) {
                return Integer.compare(dato1, dato2);
            }
        });
    }

    @Test
    void Conjunto_recien_creado_debe_estar_vacio() {
        assertTrue(conjunto.vacio());
        assertEquals(0, conjunto.tamanio());

        conjunto.agregar(1);

        assertFalse(conjunto.vacio(), "Con un dato adentro ya no está vacío.");
        assertEquals(1, conjunto.tamanio());
    }

    @Test
    void Agregar_un_dato_nuevo_debe_devolver_true_y_guardarlo() {
        assertTrue(conjunto.agregar(5));
        assertTrue(conjunto.contiene(5));
        assertEquals(1, conjunto.tamanio());
        assertFalse(conjunto.vacio());
    }

    @Test
    void Agregar_un_dato_repetido_no_debe_duplicarlo() {
        conjunto.agregar(5);

        assertFalse(conjunto.agregar(5), "Un conjunto no admite repetidos.");
        assertEquals(1, conjunto.tamanio());
    }

    @Test
    void Eliminar_un_dato_presente_debe_devolver_true_y_quitarlo() {
        conjunto.agregar(5);

        assertTrue(conjunto.eliminar(5));
        assertFalse(conjunto.contiene(5));
        assertEquals(0, conjunto.tamanio());
    }

    @Test
    void Eliminar_un_dato_ausente_debe_devolver_false() {
        assertFalse(conjunto.eliminar(5));
    }

    @Test
    void Debe_guardar_muchos_datos_sin_perder_ninguno() {
        for (int i = 0; i < 100; i++) {
            conjunto.agregar(i);
        }

        assertEquals(100, conjunto.tamanio());
        for (int i = 0; i < 100; i++) {
            assertTrue(conjunto.contiene(i), "Falta el dato " + i);
        }
    }

    @Test
    void Constructor_de_copia_debe_ser_independiente() {
        conjunto.agregar(1);
        conjunto.agregar(2);

        ConjuntoOrdenado<Integer> copia = new ConjuntoOrdenado<>(conjunto);
        copia.agregar(3);

        assertEquals(2, conjunto.tamanio(), "Modificar la copia no toca el original.");
        assertEquals(3, copia.tamanio());
        assertTrue(copia.contiene(1));
    }
}
