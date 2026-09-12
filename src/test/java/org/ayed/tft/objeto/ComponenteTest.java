package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class ComponenteTest {
    @Test
    void Componente_debe_bonificar_solo_su_estadistica() {
        Componente lagrimas = new Componente("Lágrimas", Estadistica.MANA_POR_ATAQUE, 2);

        assertEquals(2, lagrimas.obtenerBonificacion(Estadistica.MANA_POR_ATAQUE));
        assertEquals(0, lagrimas.obtenerBonificacion(Estadistica.DANIO),
                "Un componente no bonifica una estadística que no es la suya.");
        assertEquals(0, lagrimas.obtenerBonificacion(Estadistica.VIDA));
    }

    @Test
    void Componente_debe_recordar_su_nombre() {
        assertEquals("Espada", new Componente("Espada", Estadistica.DANIO, 10).obtenerNombre());
    }

    @Test
    void Constructor_con_argumentos_invalidos_debe_fallar() {
        assertThrows(IllegalArgumentException.class,
                () -> new Componente(null, Estadistica.DANIO, 10), "El nombre no puede ser nulo.");
        assertThrows(IllegalArgumentException.class,
                () -> new Componente("", Estadistica.DANIO, 10), "El nombre no puede ser vacío.");
        assertThrows(IllegalArgumentException.class,
                () -> new Componente("Espada", null, 10), "La estadística no puede ser nula.");
    }

    @Test
    void Dos_componentes_con_los_mismos_datos_deben_ser_iguales() {
        Componente uno = new Componente("Espada", Estadistica.DANIO, 10);
        Componente otro = new Componente("Espada", Estadistica.DANIO, 10);

        assertEquals(uno, otro);
        assertEquals(uno.hashCode(), otro.hashCode(),
                "Dos componentes iguales deben tener el mismo código de hash.");
    }

    @Test
    void Dos_componentes_distintos_no_deben_ser_iguales() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 10);

        assertEquals(espada, new Componente("Espada", Estadistica.DANIO, 10),
                "Con los mismos datos son iguales.");
        assertNotEquals(espada, new Componente("Espada", Estadistica.DANIO, 20),
                "Difieren en la bonificación.");
        assertNotEquals(espada, new Componente("Espada", Estadistica.VIDA, 10),
                "Difieren en la estadística.");
        assertNotEquals(espada, new Componente("Daga", Estadistica.DANIO, 10),
                "Difieren en el nombre.");
    }

    @Test
    void Componente_no_debe_ser_igual_a_null_ni_a_otra_cosa() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 10);

        assertEquals(espada, new Componente("Espada", Estadistica.DANIO, 10),
                "Un componente sí es igual a otro con los mismos datos.");
        assertNotEquals(null, espada);
        assertNotEquals("Espada", espada);
    }
}
