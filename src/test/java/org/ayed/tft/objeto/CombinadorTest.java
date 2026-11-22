package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega2")
class CombinadorTest {
    private Combinador combinador;
    private Componente lagrimas;
    private Componente espada;

    @BeforeEach
    void setUp() {
        combinador = new Combinador();
        lagrimas = new Componente("Lágrimas", Estadistica.MANA_POR_ATAQUE, 2);
        espada = new Componente("Espada", Estadistica.DANIO, 10);
    }

    @Test
    void Combinar_debe_devolver_el_objeto_que_declara_la_combinacion() {
        combinador.agregar(lagrimas, espada, "Filo de Maná");

        assertEquals("Filo de Maná", combinador.combinar(lagrimas, espada).obtenerNombre());
    }

    @Test
    void El_orden_de_los_componentes_no_debe_importar() {
        combinador.agregar(lagrimas, espada, "Filo de Maná");

        Objeto enUnOrden = combinador.combinar(lagrimas, espada);
        Objeto enElOtro = combinador.combinar(espada, lagrimas);

        assertEquals(enUnOrden.obtenerNombre(), enElOtro.obtenerNombre());
        for (Estadistica estadistica : Estadistica.values()) {
            assertEquals(enUnOrden.obtenerBonificacion(estadistica), enElOtro.obtenerBonificacion(estadistica),
                    "Combinar A con B tiene que dar lo mismo que combinar B con A: " + estadistica);
        }
    }

    @Test
    void El_objeto_fusionado_aumenta_un_veinte_por_ciento_las_bonificaciones() {
        Componente dano = new Componente("Espada", Estadistica.DANIO, 10);
        Componente vida = new Componente("Cinto", Estadistica.VIDA, 20);
        combinador.agregar(dano, vida, "Objeto");

        Objeto objeto = combinador.combinar(dano, vida);

        assertEquals(12, objeto.obtenerBonificacion(Estadistica.DANIO));
        assertEquals(24, objeto.obtenerBonificacion(Estadistica.VIDA));
    }

    @Test
    void Debe_poder_combinarse_un_componente_consigo_mismo() {
        combinador.agregar(lagrimas, new Componente("Lágrimas", Estadistica.MANA_POR_ATAQUE, 2),
                "Bufo Azul");

        assertEquals("Bufo Azul", combinador.combinar(lagrimas, lagrimas).obtenerNombre());
    }

    @Test
    void Combinaciones_distintas_deben_convivir() {
        Componente arco = new Componente("Arco", Estadistica.CADENCIA, -10);
        combinador.agregar(lagrimas, espada, "Filo de Maná");
        combinador.agregar(espada, arco, "Filo Veloz");

        assertEquals("Filo de Maná", combinador.combinar(espada, lagrimas).obtenerNombre());
        assertEquals("Filo Veloz", combinador.combinar(arco, espada).obtenerNombre());
    }

    @Test
    void Agregar_una_combinacion_existente_debe_reemplazarla() {
        combinador.agregar(lagrimas, espada, "Filo de Maná");
        combinador.agregar(espada, lagrimas, "Otro Filo");

        assertEquals("Otro Filo", combinador.combinar(lagrimas, espada).obtenerNombre(),
                "El par no está ordenado: la segunda combinación pisa a la primera.");
    }

    @Test
    void Combinar_un_par_sin_combinacion_debe_fallar() {
        assertThrows(CombinacionNoEncontradaException.class,
                () -> combinador.combinar(lagrimas, espada));

        combinador.agregar(lagrimas, espada, "Filo de Maná");
        assertThrows(CombinacionNoEncontradaException.class,
                () -> combinador.combinar(lagrimas, lagrimas));
    }

    @Test
    void Operar_con_argumentos_nulos_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> combinador.agregar(null, espada, "X"));
        assertThrows(IllegalArgumentException.class, () -> combinador.agregar(lagrimas, null, "X"));
        assertThrows(IllegalArgumentException.class, () -> combinador.agregar(lagrimas, espada, null));
        assertThrows(IllegalArgumentException.class, () -> combinador.agregar(lagrimas, espada, ""));
        assertThrows(IllegalArgumentException.class, () -> combinador.combinar(null, espada));
        assertThrows(IllegalArgumentException.class, () -> combinador.combinar(lagrimas, null));
    }
}
