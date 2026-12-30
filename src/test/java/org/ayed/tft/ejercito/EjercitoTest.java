package org.ayed.tft.ejercito;

import org.ayed.persistencia.ArchivoNoExistenteException;
import org.ayed.persistencia.PersistenciaEjercito;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.Tienda;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class EjercitoTest {
    private static final String CAMPEON = "Garen";
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int PRIMERA_FILA_PROPIA = FILAS / 2;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int COSTO_REFRESCO = 2;
    private static final int ORO_DE_SOBRA = 500;

    private Catalogo catalogo;
    private Tienda tienda;
    private Banco banco;
    private Tablero tablero;
    private Ejercito ejercito;

    private Campeon garen() {
        return new Campeon(CAMPEON, Rareza.COMUN, new Estadisticas(100, 20, 1, 60, 50, 10));
    }

    /** Busca el único campeón que quedó en el banco. */
    private Campeon unicoDelBanco() {
        for (int i = 0; i < banco.obtenerCapacidad(); i++) {
            if (banco.obtener(i) != null) {
                return banco.obtener(i);
            }
        }
        return null;
    }

    /** Compra la cantidad pedida de copias, refrescando la tienda cuando hace falta. */
    private void comprarCopias(int cantidad) {
        int compradas = 0;
        for (int intento = 0; intento < cantidad * 10 && compradas < cantidad; intento++) {
            tienda.refrescar();
            for (int i = 0; i < tienda.obtenerCantidadOfertas() && compradas < cantidad; i++) {
                if (tienda.obtenerOferta(i) != null) {
                    ejercito.comprar(i);
                    compradas++;
                }
            }
        }
        assertEquals(cantidad, compradas,
                "La tienda tiene que poder ofrecer las copias que quedan en la reserva.");
    }

    @BeforeEach
    void setUp() {
        catalogo = new Catalogo();
        catalogo.agregar(garen());
        tienda = new Tienda(catalogo, new RNGFijo());
        banco = new Banco(CAPACIDAD_BANCO);
        tablero = new Tablero(FILAS, COLUMNAS);
        ejercito = new Ejercito(tienda, banco, tablero);
    }

    @Test
    void Ejercito_recien_creado_debe_estar_en_nivel_uno_sin_oro_ni_objetos() {
        assertEquals(0, ejercito.obtenerOro());
        assertEquals(1, ejercito.obtenerNivel());
        assertEquals(0, ejercito.obtenerCantidadObjetos());
    }

    @Test
    void Constructor_con_argumentos_nulos_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Ejercito(null, banco, tablero));
        assertThrows(IllegalArgumentException.class, () -> new Ejercito(tienda, null, tablero));
        assertThrows(IllegalArgumentException.class, () -> new Ejercito(tienda, banco, null));
    }

    @Test
    void Agregar_oro_debe_sumar_y_una_cantidad_negativa_debe_fallar() {
        ejercito.agregarOro(7);
        ejercito.agregarOro(3);

        assertEquals(10, ejercito.obtenerOro());
        assertThrows(IllegalArgumentException.class, () -> ejercito.agregarOro(-1));
    }

    @Test
    void Subir_nivel_debe_incrementarlo() {
        ejercito.subirNivel();

        assertEquals(2, ejercito.obtenerNivel());
    }

    @Test
    void Comprar_debe_descontar_el_costo_y_dejar_el_campeon_en_el_banco() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        int copias = tienda.obtenerCopiasDisponibles(CAMPEON);

        ejercito.comprar(0);

        assertEquals(ORO_DE_SOBRA - Rareza.COMUN.obtenerCosto(), ejercito.obtenerOro());
        assertEquals(1, banco.obtenerCantidad());
        assertEquals(CAMPEON, unicoDelBanco().obtenerNombre());
        assertEquals(copias - 1, tienda.obtenerCopiasDisponibles(CAMPEON));
    }

    @Test
    void Comprar_sin_oro_suficiente_no_debe_cambiar_nada() {
        tienda.refrescar();
        int copias = tienda.obtenerCopiasDisponibles(CAMPEON);

        assertThrows(OroInsuficienteException.class, () -> ejercito.comprar(0));

        assertEquals(0, ejercito.obtenerOro());
        assertEquals(0, banco.obtenerCantidad());
        assertEquals(copias, tienda.obtenerCopiasDisponibles(CAMPEON), "La reserva queda intacta.");
        assertNotNull(tienda.obtenerOferta(0), "La oferta queda intacta.");
    }

    @Test
    void Comprar_con_el_banco_lleno_no_debe_cambiar_nada() {
        for (int i = 0; i < CAPACIDAD_BANCO; i++) {
            banco.colocar(new Campeon("Relleno" + i, Rareza.COMUN,
                    new Estadisticas(100, 20, 1, 60, 50, 10)));
        }
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        int copias = tienda.obtenerCopiasDisponibles(CAMPEON);

        assertThrows(BancoLlenoException.class, () -> ejercito.comprar(0));

        assertEquals(ORO_DE_SOBRA, ejercito.obtenerOro(), "No se descuenta oro.");
        assertEquals(copias, tienda.obtenerCopiasDisponibles(CAMPEON), "La reserva queda intacta.");
        assertNotNull(tienda.obtenerOferta(0), "La oferta queda intacta.");
    }

    @Test
    void Comprar_una_oferta_invalida_debe_fallar() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();

        assertThrows(PosicionInvalidaException.class, () -> ejercito.comprar(-1));
        assertThrows(PosicionInvalidaException.class, () -> ejercito.comprar(tienda.obtenerCantidadOfertas()));

        ejercito.comprar(0);
        assertThrows(OfertaVaciaException.class, () -> ejercito.comprar(0));
    }

    @Test
    void Tres_copias_deben_combinarse_en_un_campeon_de_dos_estrellas() {
        ejercito.agregarOro(ORO_DE_SOBRA);

        comprarCopias(3);

        assertEquals(1, banco.obtenerCantidad(), "Las tres copias se combinan en una sola.");
        assertEquals(2, unicoDelBanco().obtenerEstrellas());
    }

    @Test
    void Nueve_copias_deben_combinarse_en_cascada_hasta_tres_estrellas() {
        ejercito.agregarOro(ORO_DE_SOBRA);

        comprarCopias(9);

        assertEquals(1, banco.obtenerCantidad(), "La combinación encadena hasta las tres estrellas.");
        assertEquals(3, unicoDelBanco().obtenerEstrellas());
    }

    @Test
    void Vender_del_banco_debe_devolver_oro_y_copias() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        int oro = ejercito.obtenerOro();
        int copias = tienda.obtenerCopiasDisponibles(CAMPEON);

        ejercito.venderDelBanco(0);

        assertEquals(0, banco.obtenerCantidad());
        assertTrue(ejercito.obtenerOro() > oro, "Vender devuelve oro al jugador.");
        assertEquals(copias + 1, tienda.obtenerCopiasDisponibles(CAMPEON));
    }

    @Test
    void Vender_una_posicion_libre_del_banco_debe_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> ejercito.venderDelBanco(0));
    }

    @Test
    void Desplegar_debe_mover_el_campeon_del_banco_al_tablero() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);

        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        assertEquals(0, banco.obtenerCantidad());
        assertEquals(1, tablero.obtenerCantidad());
        assertEquals(CAMPEON, tablero.obtener(PRIMERA_FILA_PROPIA, 0).obtenerNombre());
    }

    @Test
    void Desplegar_en_la_mitad_enemiga_debe_fallar() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);

        assertThrows(ZonaNoPermitidaException.class, () -> ejercito.desplegar(0, 0, 0));
        assertThrows(ZonaNoPermitidaException.class,
                () -> ejercito.desplegar(0, PRIMERA_FILA_PROPIA - 1, 0));
    }

    @Test
    void Desplegar_mas_campeones_que_el_nivel_debe_fallar() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.comprar(1);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        assertThrows(LimiteDeUnidadesException.class,
                () -> ejercito.desplegar(1, PRIMERA_FILA_PROPIA, 1),
                "En nivel uno solo se puede tener un campeón desplegado.");
    }

    @Test
    void Desplegar_sobre_una_celda_ocupada_debe_fallar() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        ejercito.subirNivel();
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.comprar(1);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        assertThrows(EspacioOcupadoException.class,
                () -> ejercito.desplegar(1, PRIMERA_FILA_PROPIA, 0));
    }

    @Test
    void Replegar_debe_devolver_el_campeon_al_banco() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        ejercito.replegar(PRIMERA_FILA_PROPIA, 0);

        assertEquals(1, banco.obtenerCantidad());
        assertEquals(0, tablero.obtenerCantidad());
    }

    @Test
    void Replegar_puede_usar_el_espacio_de_banco_elegido() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        ejercito.replegar(PRIMERA_FILA_PROPIA, 0, 4);

        assertNull(ejercito.obtenerDelBanco(0));
        assertEquals(CAMPEON, ejercito.obtenerDelBanco(4).obtenerNombre());
        assertNull(ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA, 0));
    }

    @Test
    void Replegar_a_un_espacio_ocupado_conserva_la_unidad_en_el_tablero() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);
        banco.colocar(garen(), 1);

        assertThrows(
                EspacioOcupadoException.class,
                () -> ejercito.replegar(PRIMERA_FILA_PROPIA, 0, 1));
        assertEquals(
                CAMPEON,
                ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA, 0).obtenerNombre());
    }

    @Test
    void Mover_en_tablero_conserva_la_unidad_y_rechaza_la_zona_enemiga() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);

        ejercito.moverEnTablero(
                PRIMERA_FILA_PROPIA,
                0,
                PRIMERA_FILA_PROPIA + 1,
                1);

        assertNull(ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA, 0));
        assertEquals(
                CAMPEON,
                ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA + 1, 1).obtenerNombre());
        assertThrows(
                ZonaNoPermitidaException.class,
                () -> ejercito.moverEnTablero(PRIMERA_FILA_PROPIA + 1, 1, 3, 1));
        assertEquals(
                CAMPEON,
                ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA + 1, 1).obtenerNombre());
    }

    @Test
    void Replegar_desde_la_mitad_enemiga_debe_fallar() {
        assertThrows(ZonaNoPermitidaException.class, () -> ejercito.replegar(0, 0));
    }

    @Test
    void Refrescar_la_tienda_debe_costar_oro() {
        ejercito.agregarOro(COSTO_REFRESCO);

        ejercito.refrescarTienda();

        assertEquals(0, ejercito.obtenerOro());
        assertThrows(OroInsuficienteException.class, () -> ejercito.refrescarTienda());
    }

    @Test
    void Agregar_un_objeto_debe_dejarlo_en_el_inventario() {
        Componente espada = new Componente("Espada", Estadistica.DANIO, 15);

        ejercito.agregarObjeto(espada);

        assertEquals(1, ejercito.obtenerCantidadObjetos());
        assertEquals(espada, ejercito.obtenerObjeto(0));
        assertThrows(IllegalArgumentException.class, () -> ejercito.agregarObjeto(null));
    }

    @Test
    void Equipar_desde_el_inventario_debe_sacar_el_objeto_del_inventario() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);
        ejercito.agregarObjeto(new Componente("Espada", Estadistica.DANIO, 15));

        ejercito.equiparDesdeInventario(0, PRIMERA_FILA_PROPIA, 0);

        assertEquals(0, ejercito.obtenerCantidadObjetos());
        assertEquals(1, tablero.obtener(PRIMERA_FILA_PROPIA, 0).obtenerCantidadObjetos());
    }

    @Test
    void Equipar_sobre_una_celda_vacia_o_ajena_debe_fallar() {
        ejercito.agregarObjeto(new Componente("Espada", Estadistica.DANIO, 15));

        assertThrows(PosicionInvalidaException.class,
                () -> ejercito.equiparDesdeInventario(0, PRIMERA_FILA_PROPIA, 0));
        assertThrows(ZonaNoPermitidaException.class,
                () -> ejercito.equiparDesdeInventario(0, 0, 0));
    }

    @Test
    void Vender_un_campeon_debe_devolver_sus_objetos_al_inventario() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 0);
        ejercito.agregarObjeto(new Componente("Espada", Estadistica.DANIO, 15));
        ejercito.equiparDesdeInventario(0, PRIMERA_FILA_PROPIA, 0);

        ejercito.venderDelTablero(PRIMERA_FILA_PROPIA, 0);

        assertEquals(1, ejercito.obtenerCantidadObjetos(), "Los objetos equipados vuelven al inventario.");
        assertEquals(0, tablero.obtenerCantidad());
    }

    @Test
    void Los_accesores_deben_reflejar_el_estado_del_ejercito() {
        ejercito.agregarOro(ORO_DE_SOBRA);
        tienda.refrescar();
        ejercito.comprar(0);

        assertEquals(CAPACIDAD_BANCO, ejercito.obtenerCapacidadDelBanco());
        assertEquals(FILAS, ejercito.obtenerFilasDelTablero());
        assertEquals(COLUMNAS, ejercito.obtenerColumnasDelTablero());
        assertEquals(CAMPEON, ejercito.obtenerDelBanco(0).obtenerNombre());
        assertNull(ejercito.obtenerDelBanco(1), "La posición libre no tiene campeón.");
        assertTrue(ejercito.obtenerCopiasEnReserva(CAMPEON) > 0);

        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 2);

        assertNull(ejercito.obtenerDelBanco(0), "Al desplegar, la posición del banco queda libre.");
        assertEquals(CAMPEON, ejercito.obtenerDelTablero(PRIMERA_FILA_PROPIA, 2).obtenerNombre());
        assertNull(ejercito.obtenerDelTablero(0, 0));
    }

    @Test
    void Los_accesores_fuera_de_rango_deben_fallar() {
        assertThrows(PosicionInvalidaException.class, () -> ejercito.obtenerDelBanco(-1));
        assertThrows(PosicionInvalidaException.class,
                () -> ejercito.obtenerDelBanco(CAPACIDAD_BANCO));
        assertThrows(PosicionInvalidaException.class, () -> ejercito.obtenerDelTablero(FILAS, 0));
        assertThrows(PosicionInvalidaException.class, () -> ejercito.obtenerDelTablero(0, COLUMNAS));
        assertThrows(IllegalArgumentException.class, () -> ejercito.obtenerCopiasEnReserva(null));
    }

    @Test
    void Guardar_y_cargar_debe_reconstruir_la_partida_sin_cambios(@TempDir Path carpeta) {
        ejercito.agregarOro(ORO_DE_SOBRA);
        ejercito.subirNivel();
        tienda.refrescar();
        ejercito.comprar(0);
        ejercito.desplegar(0, PRIMERA_FILA_PROPIA, 2);
        ejercito.comprar(1);
        ejercito.agregarObjeto(new Componente("Espada", Estadistica.DANIO, 15));
        ejercito.agregarObjeto(new Componente("Capa", Estadistica.VIDA, 20));
        ejercito.equiparDesdeInventario(0, PRIMERA_FILA_PROPIA, 2);
        int oro = ejercito.obtenerOro();
        int copias = ejercito.obtenerCopiasEnReserva(CAMPEON);
        String ruta = carpeta.resolve("partida.save").toString();

        PersistenciaEjercito.guardar(ejercito, ruta);
        Ejercito cargado = PersistenciaEjercito.cargar(ruta, catalogo, new RNGFijo());

        assertEquals(oro, cargado.obtenerOro(), "El oro se conserva.");
        assertEquals(2, cargado.obtenerNivel(), "El nivel se conserva.");
        assertEquals(CAPACIDAD_BANCO, cargado.obtenerCapacidadDelBanco());
        assertEquals(FILAS, cargado.obtenerFilasDelTablero());
        assertEquals(COLUMNAS, cargado.obtenerColumnasDelTablero());

        assertEquals(CAMPEON, cargado.obtenerDelBanco(0).obtenerNombre(),
                "El campeón del banco vuelve a su misma posición.");
        assertNull(cargado.obtenerDelBanco(1));

        assertEquals(CAMPEON, cargado.obtenerDelTablero(PRIMERA_FILA_PROPIA, 2).obtenerNombre(),
                "El campeón desplegado vuelve a su misma celda.");
        assertEquals(1, cargado.obtenerDelTablero(PRIMERA_FILA_PROPIA, 2).obtenerCantidadObjetos(),
                "Los objetos equipados se guardan con su campeón.");

        assertEquals(1, cargado.obtenerCantidadObjetos(), "El inventario se conserva.");
        assertEquals("Capa", cargado.obtenerObjeto(0).obtenerNombre());
        assertEquals(copias, cargado.obtenerCopiasEnReserva(CAMPEON),
                "Las copias que quedan en la reserva también se guardan y se cargan.");
    }

    @Test
    void Guardar_o_cargar_con_argumentos_invalidos_debe_fallar(@TempDir Path carpeta) {
        assertThrows(IllegalArgumentException.class,
                () -> PersistenciaEjercito.guardar(ejercito, null));
        assertThrows(IllegalArgumentException.class,
                () -> PersistenciaEjercito.guardar(ejercito, ""));
        assertThrows(ArchivoNoExistenteException.class,
                () -> PersistenciaEjercito.cargar(
                        carpeta.resolve("no-existe.save").toString(),
                        catalogo,
                        new RNGFijo()));
    }
}
