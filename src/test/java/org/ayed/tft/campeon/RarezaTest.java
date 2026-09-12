package org.ayed.tft.campeon;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class RarezaTest {
    @Test
    void Costo_de_cada_rareza_debe_ser_el_del_enunciado() {
        assertEquals(1, Rareza.COMUN.obtenerCosto(), "Un campeón común cuesta 1 de oro.");
        assertEquals(2, Rareza.POCO_COMUN.obtenerCosto(), "Un campeón poco común cuesta 2 de oro.");
        assertEquals(3, Rareza.RARA.obtenerCosto(), "Un campeón raro cuesta 3 de oro.");
        assertEquals(4, Rareza.EPICA.obtenerCosto(), "Un campeón épico cuesta 4 de oro.");
        assertEquals(5, Rareza.LEGENDARIA.obtenerCosto(), "Un campeón legendario cuesta 5 de oro.");
    }

    @Test
    void Copias_iniciales_deben_ser_positivas() {
        for (Rareza rareza : Rareza.values()) {
            assertTrue(rareza.obtenerCopiasIniciales() > 0,
                    "Toda rareza debe tener al menos una copia en la reserva: " + rareza);
        }
    }

    @Test
    void Copias_iniciales_deben_decrecer_con_la_rareza() {
        Rareza[] rarezas = Rareza.values();
        for (int i = 1; i < rarezas.length; i++) {
            assertTrue(rarezas[i - 1].obtenerCopiasIniciales() > rarezas[i].obtenerCopiasIniciales(),
                    "Cuanto más rara, menos copias: " + rarezas[i - 1] + " debe tener más que " + rarezas[i]);
        }
    }
}
