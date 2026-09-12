package org.ayed.tft.tienda;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega1")
class CatalogoTest {
    private Catalogo catalogo;

    private Campeon campeon(String nombre, Rareza rareza) {
        return new Campeon(nombre, rareza, new Estadisticas(100, 20, 1, 60, 50, 10));
    }

    @BeforeEach
    void setUp() {
        catalogo = new Catalogo();
    }

    @Test
    void Catalogo_recien_creado_debe_estar_vacio() {
        assertEquals(0, catalogo.obtenerCantidad());
        for (Rareza rareza : Rareza.values()) {
            assertEquals(0, catalogo.obtenerCantidad(rareza));
        }

        catalogo.agregar(campeon("Garen", Rareza.COMUN));

        assertEquals(1, catalogo.obtenerCantidad(), "Después de agregar ya no está vacío.");
        assertEquals(1, catalogo.obtenerCantidad(Rareza.COMUN));
    }

    @Test
    void Agregar_debe_permitir_obtener_por_nombre() {
        Campeon garen = campeon("Garen", Rareza.COMUN);
        catalogo.agregar(garen);

        assertEquals(garen, catalogo.obtener("Garen"));
        assertEquals(1, catalogo.obtenerCantidad());
    }

    @Test
    void Agregar_un_campeon_ya_existente_debe_reemplazarlo() {
        catalogo.agregar(campeon("Garen", Rareza.COMUN));
        catalogo.agregar(campeon("Garen", Rareza.RARA));

        assertEquals(1, catalogo.obtenerCantidad(), "El nombre identifica al campeón.");
        assertEquals(Rareza.RARA, catalogo.obtener("Garen").obtenerRareza());
    }

    @Test
    void Agregar_un_campeon_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> catalogo.agregar(null));
    }

    @Test
    void Obtener_un_campeon_inexistente_debe_fallar() {
        assertThrows(CampeonNoEncontradoException.class, () -> catalogo.obtener("Nadie"));
    }

    @Test
    void Obtener_con_nombre_nulo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> catalogo.obtener(null));
    }

    @Test
    void Cantidad_por_rareza_debe_contar_solo_esa_rareza() {
        catalogo.agregar(campeon("Garen", Rareza.COMUN));
        catalogo.agregar(campeon("Darius", Rareza.COMUN));
        catalogo.agregar(campeon("Ashe", Rareza.LEGENDARIA));

        assertEquals(3, catalogo.obtenerCantidad());
        assertEquals(2, catalogo.obtenerCantidad(Rareza.COMUN));
        assertEquals(1, catalogo.obtenerCantidad(Rareza.LEGENDARIA));
        assertEquals(0, catalogo.obtenerCantidad(Rareza.EPICA));
    }

    @Test
    void Obtener_por_rareza_debe_recorrer_todos_los_campeones_de_esa_rareza() {
        catalogo.agregar(campeon("Garen", Rareza.COMUN));
        catalogo.agregar(campeon("Darius", Rareza.COMUN));
        catalogo.agregar(campeon("Ashe", Rareza.LEGENDARIA));

        boolean vistoGaren = false;
        boolean vistoDarius = false;
        for (int i = 0; i < catalogo.obtenerCantidad(Rareza.COMUN); i++) {
            Campeon obtenido = catalogo.obtener(Rareza.COMUN, i);
            assertEquals(Rareza.COMUN, obtenido.obtenerRareza());
            vistoGaren = vistoGaren || "Garen".equals(obtenido.obtenerNombre());
            vistoDarius = vistoDarius || "Darius".equals(obtenido.obtenerNombre());
        }

        assertTrue(vistoGaren && vistoDarius,
                "Recorrer una rareza debe dar todos sus campeones, sin repetir.");
    }

    @Test
    void Obtener_por_rareza_fuera_de_rango_debe_fallar() {
        catalogo.agregar(campeon("Garen", Rareza.COMUN));

        assertThrows(PosicionInvalidaException.class, () -> catalogo.obtener(Rareza.COMUN, 1));
        assertThrows(PosicionInvalidaException.class, () -> catalogo.obtener(Rareza.COMUN, -1));
        assertThrows(PosicionInvalidaException.class, () -> catalogo.obtener(Rareza.EPICA, 0));
    }

    @Test
    void Operar_con_rareza_nula_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> catalogo.obtenerCantidad(null));
        assertThrows(IllegalArgumentException.class, () -> catalogo.obtener(null, 0));
    }
}
