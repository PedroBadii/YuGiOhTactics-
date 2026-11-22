package org.ayed.tft.configuracion;

import java.io.IOException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.habilidad.HabilidadDrenaje;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.sinergia.Sinergia;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega2")
class CargadorConfiguracionTest {
    @Test
    void Carga_los_recursos_de_produccion_completos() throws IOException {
        ConfiguracionJuego configuracion = new CargadorConfiguracion().cargar();

        assertEquals(33, configuracion.obtenerCatalogo().obtenerCantidad());
        assertEquals(5, configuracion.obtenerComponentes().tamanio());
        assertEquals(9, configuracion.obtenerSinergias().tamanio());
        assertEquals(10, configuracion.obtenerDesplieguesEnemigos().tamanio());
    }

    @Test
    void Carga_catalogo_componentes_combinaciones_sinergias_y_habilidades() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();

        assertEquals(2, configuracion.obtenerCatalogo().obtenerCantidad());
        Campeon campeonComun = configuracion.obtenerCatalogo().obtener("CampeonA");
        Campeon campeonRaro = configuracion.obtenerCatalogo().obtener("CampeonB");
        assertEquals(Rareza.COMUN, campeonComun.obtenerRareza());
        assertEquals("A1BC", campeonComun.obtenerAbreviatura());
        assertEquals("A1BC", new Campeon(campeonComun).obtenerAbreviatura());
        assertInstanceOf(HabilidadDanioDirecto.class, campeonComun.obtenerHabilidad());
        assertInstanceOf(HabilidadDrenaje.class, campeonRaro.obtenerHabilidad());
        assertEquals(5, configuracion.obtenerComponentes().tamanio());
        assertEquals(4, configuracion.obtenerSinergias().tamanio());
        assertEquals(2, configuracion.obtenerDesplieguesEnemigos().tamanio());
        assertEquals(1, configuracion.obtenerDesplieguesEnemigos().obtener(0).obtenerCombate());
        assertEquals("CampeonA", configuracion.obtenerDesplieguesEnemigos().obtener(0)
                .obtenerCampeon());
        assertEquals(2, configuracion.obtenerDesplieguesEnemigos().obtener(0).obtenerEstrellas());

        Componente espadon = configuracion.obtenerComponentes().obtener(0);
        Componente cinto = configuracion.obtenerComponentes().obtener(1);
        Objeto objeto = configuracion.obtenerCombinador().combinar(espadon, cinto);
        assertEquals("Filo", objeto.obtenerNombre());
    }

    @Test
    void Informa_si_no_existe_un_recurso_de_configuracion() {
        CargadorConfiguracion cargador = new CargadorConfiguracion("config-inexistente");

        assertThrows(IOException.class, cargador::cargar);
    }

    @Test
    void Rechaza_un_encabezado_que_no_respeta_el_esquema() {
        CargadorConfiguracion cargador = new CargadorConfiguracion("config-malformada");

        assertThrows(IllegalArgumentException.class, cargador::cargar);
    }
}
