package org.ayed.interfaz.grafica;

import org.ayed.aplicacion.CodigoErrorAplicacion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MensajesArenaTest {
    @Test
    void Traduce_errores_de_preparacion_a_mensajes_claros() {
        assertEquals(
                "No tienes oro suficiente.",
                MensajesArena.paraFallo(CodigoErrorAplicacion.ORO_INSUFICIENTE));
        assertEquals(
                "La banca está llena.",
                MensajesArena.paraFallo(CodigoErrorAplicacion.BANCO_LLENO));
        assertEquals(
                "Esa posición ya está ocupada.",
                MensajesArena.paraFallo(CodigoErrorAplicacion.ESPACIO_OCUPADO));
    }

    @Test
    void Rechaza_un_codigo_de_error_nulo() {
        assertThrows(IllegalArgumentException.class, () -> MensajesArena.paraFallo(null));
    }
}
