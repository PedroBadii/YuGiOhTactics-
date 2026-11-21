package org.ayed.tft.sinergia;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.habilidad.Habilidad;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.habilidad.HabilidadInterrupcion;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("entrega3")
class SinergiasConfiguradasTest {
    @Test
    void Calcula_umbrales_configurados_y_aplica_su_bonus_en_el_combate() {
        SinergiaConfigurada arcano = new SinergiaConfigurada(
                "ARCANO",
                "Arcano",
                CategoriaSinergia.TIPO,
                Estadistica.DANIO,
                new int[]{2, 3},
                new int[]{4, 9},
                "");
        VectorDinamico<Sinergia> definiciones = new VectorDinamico<>();
        definiciones.agregar(arcano);
        CalculadoraSinergias calculadora = new CalculadoraSinergias(definiciones);

        Campeon aliadoA = campeonConSinergia("Aliado A", arcano, new HabilidadDanioDirecto(1));
        Campeon copiaAliadoA = new Campeon(aliadoA);
        Campeon aliadoB = campeonConSinergia("Aliado B", arcano, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon("Enemigo", new HabilidadInterrupcion());
        VectorDinamico<Campeon> aliados = new VectorDinamico<>();
        aliados.agregar(aliadoA);
        aliados.agregar(copiaAliadoA);
        aliados.agregar(aliadoB);
        VectorDinamico<SinergiaActiva> activas = calculadora.calcular(aliados);

        Tablero tablero = new Tablero(8, 8);
        tablero.colocar(4, 0, aliadoA);
        tablero.colocar(4, 1, copiaAliadoA);
        tablero.colocar(4, 2, aliadoB);
        tablero.colocar(3, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), 10, calculadora);

        assertEquals(2, activas.obtener(0).obtenerNivel());
        assertEquals(2, activas.obtener(0).obtenerCantidadCampeones());
        assertEquals(14, combate.obtenerEstadisticaEfectiva(aliadoA, Estadistica.DANIO));
    }

    @Test
    void Aplica_la_ventaja_configurada_de_una_estrella_guardiana() {
        SinergiaConfigurada sol = new SinergiaConfigurada(
                "SOL",
                "Sol",
                CategoriaSinergia.ESTRELLA_GUARDIANA,
                Estadistica.DANIO,
                new int[]{2},
                new int[]{7},
                "LUNA");
        VectorDinamico<Sinergia> definiciones = new VectorDinamico<>();
        definiciones.agregar(sol);
        CalculadoraSinergias calculadora = new CalculadoraSinergias(definiciones);

        Campeon atacante = campeonConSinergia("Atacante", sol, new HabilidadDanioDirecto(1), 10);
        Campeon apoyo = campeonConSinergia("Apoyo", sol, new HabilidadDanioDirecto(1), 1, 2);
        SinergiaConfigurada luna = new SinergiaConfigurada(
                "LUNA",
                "Luna",
                CategoriaSinergia.ESTRELLA_GUARDIANA,
                Estadistica.DANIO,
                new int[]{2},
                new int[]{7},
                "SOL");
        Campeon enemigo = campeonConSinergia("Enemigo", luna, new HabilidadInterrupcion(), 1);
        Tablero tablero = new Tablero(8, 8);
        tablero.colocar(4, 0, atacante);
        tablero.colocar(4, 1, apoyo);
        tablero.colocar(3, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), 10, calculadora);
        combate.avanzar();
        combate.avanzar();

        assertEquals(75, enemigo.obtenerVidaActual());
    }

    private Campeon campeonConSinergia(
            String nombre,
            Sinergia sinergia,
            HabilidadDanioDirecto habilidad) {
        return campeonConSinergia(nombre, sinergia, habilidad, 10, 1);
    }

    private Campeon campeonConSinergia(
            String nombre,
            Sinergia sinergia,
            Habilidad habilidad,
            int danio) {
        Campeon campeon = campeonConSinergia(nombre, sinergia, habilidad, danio, 1);
        return campeon;
    }

    private Campeon campeonConSinergia(
            String nombre,
            Sinergia sinergia,
            Habilidad habilidad,
            int danio,
            int rango) {
        VectorDinamico<Sinergia> sinergias = new VectorDinamico<>();
        sinergias.agregar(sinergia);
        Estadisticas estadisticas = new Estadisticas(100, danio, rango, 1, 50, 0);
        return Campeon.conSinergiasConfiguradas(
                nombre, Rareza.COMUN, estadisticas, sinergias, habilidad);
    }

    private Campeon campeon(String nombre, HabilidadInterrupcion habilidad) {
        Estadisticas estadisticas = new Estadisticas(100, 10, 1, 1, 50, 0);
        return new Campeon(
                nombre,
                Rareza.COMUN,
                estadisticas,
                EstrellaGuardiana.LUNA,
                Tipo.GUERRERO,
                habilidad);
    }
}
