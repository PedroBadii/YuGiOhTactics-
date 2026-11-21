package org.ayed.tft.tienda;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class TiendaTest {
    private static final int OFERTAS_ESPERADAS = 5;

    private Campeon campeon(String nombre, Rareza rareza) {
        return new Campeon(nombre, rareza, new Estadisticas(100, 20, 1, 60, 50, 10));
    }

    private Catalogo catalogoCon(Campeon... campeones) {
        Catalogo catalogo = new Catalogo();
        for (Campeon campeon : campeones) {
            catalogo.agregar(campeon);
        }
        return catalogo;
    }

    private Tienda tiendaCon(Campeon... campeones) {
        return new Tienda(catalogoCon(campeones), new RNGFijo());
    }

    @Test
    void Tienda_debe_ofrecer_cinco_campeones() {
        assertEquals(OFERTAS_ESPERADAS, tiendaCon(campeon("Garen", Rareza.COMUN)).obtenerCantidadOfertas());
    }

    @Test
    void Constructor_con_argumentos_nulos_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Tienda(null, new RNGFijo()));
        assertThrows(IllegalArgumentException.class, () -> new Tienda(new Catalogo(), null));
    }

    @Test
    void La_reserva_debe_arrancar_con_las_copias_que_indica_la_rareza() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN), campeon("Ashe", Rareza.LEGENDARIA));

        assertTrue(tienda.obtenerCopiasDisponibles("Garen") > 0, "La reserva no arranca vacía.");
        assertEquals(Rareza.COMUN.obtenerCopiasIniciales(), tienda.obtenerCopiasDisponibles("Garen"));
        assertEquals(Rareza.LEGENDARIA.obtenerCopiasIniciales(), tienda.obtenerCopiasDisponibles("Ashe"));
    }

    @Test
    void Copias_de_un_campeon_ajeno_al_catalogo_debe_fallar() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));

        assertThrows(CampeonNoEncontradoException.class, () -> tienda.obtenerCopiasDisponibles("Nadie"));
        assertThrows(IllegalArgumentException.class, () -> tienda.obtenerCopiasDisponibles(null));
    }

    @Test
    void Setear_reserva_debe_ajustar_la_cantidad_hacia_arriba_y_hacia_abajo() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        int iniciales = Rareza.COMUN.obtenerCopiasIniciales();

        tienda.setearReserva("Garen", iniciales + 2);
        assertEquals(iniciales + 2, tienda.obtenerCopiasDisponibles("Garen"));

        tienda.setearReserva("Garen", 1);
        assertEquals(1, tienda.obtenerCopiasDisponibles("Garen"));
        assertThrows(IllegalArgumentException.class, () -> tienda.setearReserva("Garen", -1));
    }

    @Test
    void Con_un_solo_campeon_disponible_todas_las_ofertas_deben_ser_ese_campeon() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        assertEquals(OFERTAS_ESPERADAS, tienda.obtenerCantidadOfertas());

        tienda.refrescar();

        for (int i = 0; i < OFERTAS_ESPERADAS; i++) {
            assertNotNull(tienda.obtenerOferta(i), "Ninguna oferta puede quedar vacía si hay copias.");
            assertEquals("Garen", tienda.obtenerOferta(i).obtenerNombre());
        }
    }

    @Test
    void Debe_ofertar_una_rareza_con_copias_aunque_no_sea_la_primera() {
        Tienda tienda = tiendaCon(campeon("Ashe", Rareza.LEGENDARIA));
        assertEquals(OFERTAS_ESPERADAS, tienda.obtenerCantidadOfertas());

        tienda.refrescar();

        for (int i = 0; i < OFERTAS_ESPERADAS; i++) {
            assertNotNull(tienda.obtenerOferta(i),
                    "Si la rareza generada no tiene copias, hay que caer en una que sí tenga.");
        }
    }

    @Test
    void Mostrar_una_oferta_no_debe_consumir_copias() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        int copias = tienda.obtenerCopiasDisponibles("Garen");
        assertTrue(copias > 0, "La reserva no arranca vacía.");

        for (int i = 0; i < 10; i++) {
            tienda.refrescar();
        }

        assertEquals(copias, tienda.obtenerCopiasDisponibles("Garen"),
                "Los campeones salen de la reserva solo al comprarse.");
    }

    @Test
    void Comprar_debe_descontar_una_copia_y_vaciar_la_oferta() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        tienda.refrescar();
        int copias = tienda.obtenerCopiasDisponibles("Garen");

        Campeon comprado = tienda.comprar(0);

        assertEquals("Garen", comprado.obtenerNombre());
        assertEquals(copias - 1, tienda.obtenerCopiasDisponibles("Garen"));
        assertNull(tienda.obtenerOferta(0));
    }

    @Test
    void Comprar_una_oferta_vacia_debe_fallar() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        tienda.refrescar();
        tienda.comprar(0);

        assertThrows(OfertaVaciaException.class, () -> tienda.comprar(0));
    }

    @Test
    void Operar_sobre_una_oferta_fuera_de_rango_debe_fallar() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));

        assertThrows(PosicionInvalidaException.class, () -> tienda.obtenerOferta(-1));
        assertThrows(PosicionInvalidaException.class, () -> tienda.obtenerOferta(tienda.obtenerCantidadOfertas()));
        assertThrows(PosicionInvalidaException.class, () -> tienda.comprar(tienda.obtenerCantidadOfertas()));
    }

    @Test
    void Devolver_un_campeon_de_una_estrella_debe_reintegrar_una_copia() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        tienda.refrescar();
        Campeon comprado = tienda.comprar(0);
        int copias = tienda.obtenerCopiasDisponibles("Garen");

        tienda.devolver(comprado);

        assertEquals(copias + 1, tienda.obtenerCopiasDisponibles("Garen"));
    }

    @Test
    void Devolver_debe_reintegrar_tres_copias_por_dos_estrellas_y_nueve_por_tres() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        tienda.refrescar();

        Campeon deDos = tienda.comprar(0);
        deDos.subirEstrella();
        int copias = tienda.obtenerCopiasDisponibles("Garen");
        tienda.devolver(deDos);
        assertEquals(copias + 3, tienda.obtenerCopiasDisponibles("Garen"));

        Campeon deTres = tienda.comprar(1);
        deTres.subirEstrella();
        deTres.subirEstrella();
        copias = tienda.obtenerCopiasDisponibles("Garen");
        tienda.devolver(deTres);
        assertEquals(copias + 9, tienda.obtenerCopiasDisponibles("Garen"));
    }

    @Test
    void Devolver_un_campeon_invalido_debe_fallar() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));

        assertThrows(IllegalArgumentException.class, () -> tienda.devolver(null));
        assertThrows(CampeonNoEncontradoException.class,
                () -> tienda.devolver(campeon("Nadie", Rareza.COMUN)));
    }

    @Test
    void La_reserva_se_conserva_entre_compras_y_ventas() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        int total = tienda.obtenerCopiasDisponibles("Garen");

        tienda.refrescar();
        Campeon uno = tienda.comprar(0);
        Campeon otro = tienda.comprar(1);
        assertEquals(total - 2, tienda.obtenerCopiasDisponibles("Garen"));

        tienda.devolver(uno);
        tienda.devolver(otro);

        assertEquals(total, tienda.obtenerCopiasDisponibles("Garen"),
                "El total de copias es el mismo durante toda la partida.");
    }

    @Test
    void Con_la_reserva_agotada_todas_las_ofertas_deben_quedar_vacias() {
        Tienda tienda = tiendaCon(campeon("Garen", Rareza.COMUN));
        int copias = tienda.obtenerCopiasDisponibles("Garen");
        assertTrue(copias > 0, "La reserva no arranca vacía.");

        for (int i = 0; i < copias; i++) {
            tienda.refrescar();
            tienda.comprar(0);
        }

        assertEquals(0, tienda.obtenerCopiasDisponibles("Garen"));
        tienda.refrescar();
        for (int i = 0; i < OFERTAS_ESPERADAS; i++) {
            assertNull(tienda.obtenerOferta(i),
                    "Una oferta queda vacía solo cuando ningún campeón tiene copias.");
        }
    }
}
