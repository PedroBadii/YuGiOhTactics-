package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega3")
class TipoTest {
    @Test
    void Cada_tipo_debe_bonificar_la_estadistica_acordada() {
        assertEquals(Estadistica.VIDA, Tipo.DIOS.obtenerEstadisticaBonificada());
        assertEquals(Estadistica.DANIO, Tipo.GUERRERO.obtenerEstadisticaBonificada());
        assertEquals(Estadistica.MANA_MAXIMO, Tipo.OSCURO.obtenerEstadisticaBonificada());
        assertEquals(Estadistica.MANA_POR_ATAQUE, Tipo.LUZ.obtenerEstadisticaBonificada());
        assertEquals(Estadistica.CADENCIA, Tipo.DRAGON.obtenerEstadisticaBonificada());
    }

    @Test
    void Bonificaciones_deben_coincidir_con_los_niveles_definidos() {
        assertBonificaciones(Tipo.DIOS, 15, 35, 60, 92, 132);
        assertBonificaciones(Tipo.GUERRERO, 2, 5, 9, 15, 23);
        assertBonificaciones(Tipo.OSCURO, -2, -5, -9, -14, -20);
        assertBonificaciones(Tipo.LUZ, 1, 3, 6, 10, 15);
        assertBonificaciones(Tipo.DRAGON, -5, -12, -20, -33, -48);
    }

    @Test
    void Nivel_invalido_debe_ser_rechazado() {
        assertThrows(IllegalArgumentException.class, () -> Tipo.GUERRERO.obtenerBonificacion(3));
    }

    private void assertBonificaciones(
            Tipo tipo, int nivel2, int nivel4, int nivel6, int nivel8, int nivel10) {
        assertEquals(nivel2, tipo.obtenerBonificacion(2));
        assertEquals(nivel4, tipo.obtenerBonificacion(4));
        assertEquals(nivel6, tipo.obtenerBonificacion(6));
        assertEquals(nivel8, tipo.obtenerBonificacion(8));
        assertEquals(nivel10, tipo.obtenerBonificacion(10));
    }
}
