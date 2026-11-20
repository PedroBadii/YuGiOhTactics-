package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega3")
class EstrellaGuardianaTest {
    @Test
    void Debilidades_deben_formar_el_ciclo_definido() {
        assertEquals(EstrellaGuardiana.LUNA, EstrellaGuardiana.SOL.obtenerEstrellaDebil());
        assertEquals(EstrellaGuardiana.VENUS, EstrellaGuardiana.LUNA.obtenerEstrellaDebil());
        assertEquals(EstrellaGuardiana.MERCURIO, EstrellaGuardiana.VENUS.obtenerEstrellaDebil());
        assertEquals(EstrellaGuardiana.SOL, EstrellaGuardiana.MERCURIO.obtenerEstrellaDebil());
    }

    @Test
    void Todas_las_estrellas_deben_bonificar_el_mismo_danio() {
        for (EstrellaGuardiana estrella : EstrellaGuardiana.values()) {
            assertEquals(Estadistica.DANIO, estrella.obtenerEstadisticaBonificada());
            assertEquals(2, estrella.obtenerBonificacion(2));
            assertEquals(5, estrella.obtenerBonificacion(4));
            assertEquals(9, estrella.obtenerBonificacion(6));
            assertEquals(15, estrella.obtenerBonificacion(8));
            assertEquals(23, estrella.obtenerBonificacion(10));
        }
    }

    @Test
    void Nivel_invalido_debe_ser_rechazado() {
        assertThrows(IllegalArgumentException.class,
                () -> EstrellaGuardiana.SOL.obtenerBonificacion(3));
    }
}
