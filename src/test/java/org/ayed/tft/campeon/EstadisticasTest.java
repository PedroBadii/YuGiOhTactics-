package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class EstadisticasTest {
    @Test
    void Constructor_debe_guardar_cada_estadistica_en_su_lugar() {
        Estadisticas estadisticas = new Estadisticas(100, 20, 1, 60, 50, 10);

        assertEquals(100, estadisticas.obtenerValor(Estadistica.VIDA));
        assertEquals(20, estadisticas.obtenerValor(Estadistica.DANIO));
        assertEquals(1, estadisticas.obtenerValor(Estadistica.RANGO));
        assertEquals(60, estadisticas.obtenerValor(Estadistica.CADENCIA));
        assertEquals(50, estadisticas.obtenerValor(Estadistica.MANA_MAXIMO));
        assertEquals(10, estadisticas.obtenerValor(Estadistica.MANA_POR_ATAQUE));
    }

    @Test
    void Constructor_con_valores_invalidos_debe_fallar() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(0, 20, 1, 60, 50, 10), "La vida debe ser mayor a cero.");
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(100, 0, 1, 60, 50, 10), "El daño debe ser mayor a cero.");
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(100, 20, 0, 60, 50, 10), "El rango debe ser mayor a cero.");
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(100, 20, 1, 0, 50, 10), "La cadencia debe ser mayor a cero.");
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(100, 20, 1, 60, -1, 10), "El maná máximo no puede ser negativo.");
        assertThrows(IllegalArgumentException.class,
                () -> new Estadisticas(100, 20, 1, 60, 50, -1), "El maná por ataque no puede ser negativo.");
    }

    @Test
    void Valor_de_estadistica_nula_debe_fallar() {
        Estadisticas estadisticas = new Estadisticas(100, 20, 1, 60, 50, 10);

        assertThrows(IllegalArgumentException.class, () -> estadisticas.obtenerValor(null));
    }
}
