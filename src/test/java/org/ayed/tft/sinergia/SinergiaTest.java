package org.ayed.tft.sinergia;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega3")
class SinergiaTest {
    @Test
    void Nivel_activado_debe_ser_el_umbral_mas_alto_alcanzado() {
        assertEquals(0, Tipo.DIOS.obtenerNivelActivado(1));
        assertEquals(2, Tipo.DIOS.obtenerNivelActivado(3));
        assertEquals(4, Tipo.DIOS.obtenerNivelActivado(5));
        assertEquals(6, Tipo.DIOS.obtenerNivelActivado(7));
        assertEquals(8, Tipo.DIOS.obtenerNivelActivado(9));
        assertEquals(10, Tipo.DIOS.obtenerNivelActivado(10));
    }

    @Test
    void Cantidad_negativa_debe_ser_rechazada() {
        assertThrows(IllegalArgumentException.class, () -> Tipo.DIOS.obtenerNivelActivado(-1));
    }
}
