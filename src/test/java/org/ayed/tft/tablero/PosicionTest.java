package org.ayed.tft.tablero;

import org.ayed.tft.PosicionInvalidaException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega3")
class PosicionTest {
    @Test
    void Posiciones_con_las_mismas_coordenadas_deben_ser_iguales() {
        Posicion posicion = new Posicion(2, 5);
        Posicion otraPosicion = new Posicion(2, 5);

        assertEquals(posicion, otraPosicion);
        assertEquals(posicion.hashCode(), otraPosicion.hashCode());
        assertNotEquals(posicion, new Posicion(5, 2));
    }

    @Test
    void Coordenadas_negativas_deben_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> new Posicion(-1, 0));
        assertThrows(PosicionInvalidaException.class, () -> new Posicion(0, -1));
    }
}
