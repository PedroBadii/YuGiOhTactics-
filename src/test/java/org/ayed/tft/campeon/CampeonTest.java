package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;
import org.ayed.tft.ObjetoDePrueba;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.habilidad.HabilidadCuracionPropia;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class CampeonTest {
    private static final int VIDA = 100;
    private static final int DANIO = 20;
    private static final int RANGO = 1;
    private static final int CADENCIA = 60;
    private static final int MANA_MAXIMO = 50;
    private static final int MANA_POR_ATAQUE = 10;

    private Campeon campeon;

    private Campeon nuevoCampeon() {
        return new Campeon("Garen", Rareza.COMUN,
                new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE));
    }

    @BeforeEach
    void setUp() {
        campeon = nuevoCampeon();
    }

    @Test
    void Campeon_recien_creado_debe_tener_una_estrella_y_ningun_objeto() {
        assertEquals("Garen", campeon.obtenerNombre());
        assertEquals(Rareza.COMUN, campeon.obtenerRareza());
        assertEquals(EstrellaGuardiana.SOL, campeon.obtenerEstrellaGuardiana());
        assertEquals(Tipo.GUERRERO, campeon.obtenerTipo());
        assertFalse(campeon.tieneHabilidadAsignada());
        assertEquals(1, campeon.obtenerEstrellas());
        assertEquals(0, campeon.obtenerCantidadObjetos());
    }

    @Test
    void Constructor_con_argumentos_invalidos_debe_fallar() {
        Estadisticas base = new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE);

        assertThrows(IllegalArgumentException.class, () -> new Campeon(null, Rareza.COMUN, base));
        assertThrows(IllegalArgumentException.class, () -> new Campeon("", Rareza.COMUN, base));
        assertThrows(IllegalArgumentException.class, () -> new Campeon("Garen", null, base));
        assertThrows(IllegalArgumentException.class, () -> new Campeon("Garen", Rareza.COMUN, null));
    }

    @Test
    void Constructor_de_copia_debe_conservar_identidad_y_estrellas() {
        HabilidadCuracionPropia habilidad = new HabilidadCuracionPropia(20);
        Campeon original = new Campeon(
                "Garen",
                Rareza.COMUN,
                new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE),
                EstrellaGuardiana.LUNA,
                Tipo.DIOS,
                habilidad);
        original.subirEstrella();

        Campeon copia = new Campeon(original);

        assertEquals("Garen", copia.obtenerNombre());
        assertEquals(Rareza.COMUN, copia.obtenerRareza());
        assertEquals(EstrellaGuardiana.LUNA, copia.obtenerEstrellaGuardiana());
        assertEquals(Tipo.DIOS, copia.obtenerTipo());
        assertTrue(copia.tieneHabilidadAsignada());
        assertSame(habilidad, copia.obtenerHabilidad());
        assertEquals(2, copia.obtenerEstrellas(), "La copia conserva las estrellas del original.");
        assertEquals(0, copia.obtenerCantidadObjetos(), "La copia no hereda los objetos equipados.");
    }

    @Test
    void Constructor_sobrecargado_debe_guardar_los_rasgos_recibidos() {
        Campeon campeonPersonalizado = new Campeon(
                "Lux",
                Rareza.RARA,
                new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE),
                EstrellaGuardiana.VENUS,
                Tipo.LUZ,
                new HabilidadDanioDirecto(30));

        assertEquals(EstrellaGuardiana.VENUS, campeonPersonalizado.obtenerEstrellaGuardiana());
        assertEquals(Tipo.LUZ, campeonPersonalizado.obtenerTipo());
        assertTrue(campeonPersonalizado.tieneHabilidadAsignada());
        assertTrue(campeonPersonalizado.obtenerHabilidad() instanceof HabilidadDanioDirecto);
    }

    @Test
    void Obtener_habilidad_de_campeon_sin_asignacion_debe_fallar() {
        assertThrows(IllegalStateException.class, () -> campeon.obtenerHabilidad());
    }

    @Test
    void Constructor_sobrecargado_debe_rechazar_rasgos_nulos() {
        Estadisticas base = new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE);

        assertThrows(IllegalArgumentException.class, () -> new Campeon(
                "Garen", Rareza.COMUN, base, null, Tipo.GUERRERO));
        assertThrows(IllegalArgumentException.class, () -> new Campeon(
                "Garen", Rareza.COMUN, base, EstrellaGuardiana.SOL, null));
    }

    @Test
    void Constructor_de_copia_de_campeon_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Campeon(null));
    }

    @Test
    void Estadisticas_sin_objetos_deben_ser_las_base() {
        assertEquals(VIDA, campeon.obtenerEstadistica(Estadistica.VIDA));
        assertEquals(DANIO, campeon.obtenerEstadistica(Estadistica.DANIO));
        assertEquals(RANGO, campeon.obtenerEstadistica(Estadistica.RANGO));
        assertEquals(CADENCIA, campeon.obtenerEstadistica(Estadistica.CADENCIA));
        assertEquals(MANA_MAXIMO, campeon.obtenerEstadistica(Estadistica.MANA_MAXIMO));
        assertEquals(MANA_POR_ATAQUE, campeon.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE));
    }

    @Test
    void Cada_estrella_debe_duplicar_vida_y_danio() {
        campeon.subirEstrella();

        assertEquals(2, campeon.obtenerEstrellas());
        assertEquals(VIDA * 2, campeon.obtenerEstadistica(Estadistica.VIDA));
        assertEquals(DANIO * 2, campeon.obtenerEstadistica(Estadistica.DANIO));

        campeon.subirEstrella();

        assertEquals(3, campeon.obtenerEstrellas());
        assertEquals(VIDA * 4, campeon.obtenerEstadistica(Estadistica.VIDA));
        assertEquals(DANIO * 4, campeon.obtenerEstadistica(Estadistica.DANIO));
    }

    @Test
    void Las_estrellas_no_deben_afectar_las_demas_estadisticas() {
        campeon.subirEstrella();
        campeon.subirEstrella();

        assertEquals(RANGO, campeon.obtenerEstadistica(Estadistica.RANGO));
        assertEquals(CADENCIA, campeon.obtenerEstadistica(Estadistica.CADENCIA));
        assertEquals(MANA_MAXIMO, campeon.obtenerEstadistica(Estadistica.MANA_MAXIMO));
        assertEquals(MANA_POR_ATAQUE, campeon.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE));
    }

    @Test
    void Subir_mas_alla_del_maximo_de_estrellas_debe_fallar() {
        campeon.subirEstrella();
        campeon.subirEstrella();

        assertThrows(IllegalStateException.class, () -> campeon.subirEstrella(),
                "Un campeón no puede pasar de tres estrellas.");
    }

    @Test
    void Equipar_un_objeto_debe_sumar_su_bonificacion() {
        campeon.equipar(new Componente("Espada", Estadistica.DANIO, 15));

        assertEquals(1, campeon.obtenerCantidadObjetos());
        assertEquals(DANIO + 15, campeon.obtenerEstadistica(Estadistica.DANIO));
    }

    @Test
    void Las_bonificaciones_de_varios_objetos_deben_acumularse() {
        campeon.equipar(new Componente("Espada", Estadistica.DANIO, 15));
        campeon.equipar(new Componente("Daga", Estadistica.DANIO, 5));
        campeon.equipar(new ObjetoDePrueba("Filo", Estadistica.DANIO, 10, Estadistica.VIDA, 30));

        assertEquals(3, campeon.obtenerCantidadObjetos());
        assertEquals(DANIO + 30, campeon.obtenerEstadistica(Estadistica.DANIO));
        assertEquals(VIDA + 30, campeon.obtenerEstadistica(Estadistica.VIDA));
    }

    @Test
    void Las_bonificaciones_deben_sumarse_despues_de_escalar_por_estrellas() {
        campeon.equipar(new Componente("Espada", Estadistica.DANIO, 15));
        campeon.subirEstrella();

        assertEquals(DANIO * 2 + 15, campeon.obtenerEstadistica(Estadistica.DANIO),
                "La estrella duplica la base, no la bonificación del objeto.");
    }

    @Test
    void Equipar_mas_objetos_que_el_maximo_debe_fallar() {
        campeon.equipar(new Componente("Uno", Estadistica.DANIO, 1));
        campeon.equipar(new Componente("Dos", Estadistica.DANIO, 1));
        campeon.equipar(new Componente("Tres", Estadistica.DANIO, 1));

        assertThrows(ObjetosLlenosException.class,
                () -> campeon.equipar(new Componente("Cuatro", Estadistica.DANIO, 1)),
                "Un campeón lleva a lo sumo tres objetos.");
    }

    @Test
    void Equipar_un_objeto_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> campeon.equipar(null));
    }

    @Test
    void Desequipar_debe_devolver_el_objeto_y_quitar_su_bonificacion() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 15);
        campeon.equipar(espada);

        assertEquals(espada, campeon.desequipar(0));
        assertEquals(0, campeon.obtenerCantidadObjetos());
        assertEquals(DANIO, campeon.obtenerEstadistica(Estadistica.DANIO));
    }

    @Test
    void Desequipar_un_objeto_intermedio_debe_conservar_los_demas() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 15);
        Componente capa = new Componente("Capa", Estadistica.VIDA, 20);
        Componente anillo = new Componente("Anillo", Estadistica.MANA_MAXIMO, 10);
        campeon.equipar(espada);
        campeon.equipar(capa);
        campeon.equipar(anillo);

        assertEquals(capa, campeon.desequipar(1));
        assertEquals(2, campeon.obtenerCantidadObjetos());
        assertEquals(espada, campeon.obtenerObjeto(0));
        assertEquals(anillo, campeon.obtenerObjeto(1));
        assertEquals(anillo, campeon.desequipar(1));
        assertEquals(1, campeon.obtenerCantidadObjetos());
        assertEquals(espada, campeon.obtenerObjeto(0));
    }

    @Test
    void Obtener_un_objeto_no_debe_quitarlo() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 15);
        campeon.equipar(espada);

        assertEquals(espada, campeon.obtenerObjeto(0));
        assertEquals(1, campeon.obtenerCantidadObjetos());
    }

    @Test
    void Acceder_a_un_objeto_fuera_de_rango_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> campeon.obtenerObjeto(0));
        assertThrows(PosicionInvalidaException.class, () -> campeon.desequipar(0));
        assertThrows(PosicionInvalidaException.class, () -> campeon.obtenerObjeto(-1));
    }

    @Test
    void Dos_campeones_con_el_mismo_nombre_y_estrellas_deben_ser_iguales() {
        Campeon otro = nuevoCampeon();

        assertEquals(campeon, otro);
        assertEquals(campeon.hashCode(), otro.hashCode(),
                "Dos campeones iguales deben tener el mismo código de hash.");
    }

    @Test
    void Dos_campeones_con_distintas_estrellas_no_deben_ser_iguales() {
        Campeon otro = nuevoCampeon();
        assertEquals(campeon, otro, "Todavía son el mismo campeón.");

        otro.subirEstrella();

        assertNotEquals(campeon, otro);
    }

    @Test
    void Dos_campeones_con_distinto_nombre_no_deben_ser_iguales() {
        Campeon otro = new Campeon("Darius", Rareza.COMUN,
                new Estadisticas(VIDA, DANIO, RANGO, CADENCIA, MANA_MAXIMO, MANA_POR_ATAQUE));

        assertEquals(campeon, nuevoCampeon(), "Mismo nombre y estrellas: el mismo campeón.");
        assertNotEquals(campeon, otro);
    }

    @Test
    void Estadistica_nula_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> campeon.obtenerEstadistica(null));
    }
}
