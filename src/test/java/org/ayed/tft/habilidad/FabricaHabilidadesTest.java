package org.ayed.tft.habilidad;

import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tda.vector.VectorDinamico;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega2")
class FabricaHabilidadesTest {
    @Test
    void Construye_la_habilidad_con_parametros_de_la_rareza() {
        VectorDinamico<ConfiguracionHabilidad> configuraciones = new VectorDinamico<>();
        configuraciones.agregar(new ConfiguracionHabilidad("EJECUCION", Rareza.COMUN, 10, 0));
        configuraciones.agregar(new ConfiguracionHabilidad("EJECUCION", Rareza.LEGENDARIA, 20, 0));
        FabricaHabilidades fabrica = new FabricaHabilidades(configuraciones);
        Habilidad habilidad = fabrica.crear("EJECUCION", Rareza.LEGENDARIA);

        Campeon lanzador = campeon("Lanzador", habilidad);
        Campeon objetivo = campeon("Objetivo", new HabilidadInterrupcion());
        Tablero tablero = new Tablero(8, 8);
        tablero.colocar(4, 0, lanzador);
        tablero.colocar(3, 0, objetivo);
        Combate combate = new Combate(tablero, new RNGFijo(2), 10);
        objetivo.recibirDanio(85);

        habilidad.ejecutar(lanzador, objetivo, combate);

        assertFalse(objetivo.estaVivo());
    }

    @Test
    void Habilidades_sin_parametros_no_requieren_una_fila_de_configuracion() {
        FabricaHabilidades fabrica = new FabricaHabilidades(new VectorDinamico<>());

        assertNotNull(fabrica.crear("INTERRUPCION", Rareza.RARA));
    }

    @Test
    void Rechaza_parametros_duplicados_y_faltantes() {
        VectorDinamico<ConfiguracionHabilidad> duplicadas = new VectorDinamico<>();
        duplicadas.agregar(new ConfiguracionHabilidad("DRENAJE", Rareza.RARA, 10, 5));
        duplicadas.agregar(new ConfiguracionHabilidad("DRENAJE", Rareza.RARA, 12, 6));

        assertThrows(IllegalArgumentException.class, () -> new FabricaHabilidades(duplicadas));

        FabricaHabilidades sinParametros = new FabricaHabilidades(new VectorDinamico<>());
        assertThrows(
                IllegalArgumentException.class,
                () -> sinParametros.crear("DRENAJE", Rareza.RARA));
    }

    @Test
    void Rechaza_configuracion_para_habilidades_fijas_y_porcentajes_invalidos() {
        VectorDinamico<ConfiguracionHabilidad> configuracionFija = new VectorDinamico<>();
        configuracionFija.agregar(
                new ConfiguracionHabilidad("INTERRUPCION", Rareza.RARA, 1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new FabricaHabilidades(configuracionFija));

        VectorDinamico<ConfiguracionHabilidad> porcentajeInvalido = new VectorDinamico<>();
        porcentajeInvalido.agregar(
                new ConfiguracionHabilidad("EJECUCION", Rareza.RARA, 101, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new FabricaHabilidades(porcentajeInvalido));
    }

    @Test
    void Rechaza_identificadores_desconocidos() {
        FabricaHabilidades fabrica = new FabricaHabilidades(new VectorDinamico<>());

        assertThrows(
                IllegalArgumentException.class,
                () -> fabrica.crear("HABILIDAD_INEXISTENTE", Rareza.COMUN));
    }

    private Campeon campeon(String nombre, Habilidad habilidad) {
        Estadisticas estadisticas = new Estadisticas(100, 10, 1, 1, 50, 0);
        return new Campeon(
                nombre,
                Rareza.COMUN,
                estadisticas,
                EstrellaGuardiana.SOL,
                Tipo.GUERRERO,
                habilidad);
    }
}
