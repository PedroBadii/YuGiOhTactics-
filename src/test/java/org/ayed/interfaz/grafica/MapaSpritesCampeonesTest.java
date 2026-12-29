package org.ayed.interfaz.grafica;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MapaSpritesCampeonesTest {
    @Test
    void Carga_el_mapa_de_produccion_completo() throws IOException {
        String contenido = leerRecurso("interfaz/campeones.csv");
        String catalogo = leerRecurso("config/campeones.csv");
        Map<String, MapaSpritesCampeones.Coordenada> mapa =
                MapaSpritesCampeones.parsear(contenido);
        Set<String> nombresCatalogo = obtenerNombresCatalogo(catalogo);

        assertEquals(nombresCatalogo, mapa.keySet());
        assertEquals(new MapaSpritesCampeones.Coordenada(0, 3), mapa.get("DragonBebe"));
        assertEquals(new MapaSpritesCampeones.Coordenada(24, 1), mapa.get("SoldadoPinguino"));
    }

    @Test
    void Rechaza_coordenadas_fuera_del_atlas_y_repetidas() {
        String coordenadaFueraDelAtlas =
                "nombre;fila;columna\nCampeon;29;0";
        String coordenadaRepetida =
                "nombre;fila;columna\nCampeonA;0;0\nCampeonB;0;0";

        assertThrows(
                IllegalArgumentException.class,
                () -> MapaSpritesCampeones.parsear(coordenadaFueraDelAtlas));
        assertThrows(
                IllegalArgumentException.class,
                () -> MapaSpritesCampeones.parsear(coordenadaRepetida));
    }

    @Test
    void Convierte_filas_del_atlas_desde_arriba_hacia_abajo() {
        MapaSpritesCampeones.RectanguloAtlas primeraFila =
                MapaSpritesCampeones.obtenerRectangulo(
                        new MapaSpritesCampeones.Coordenada(0, 21),
                        2680,
                        2934);
        MapaSpritesCampeones.RectanguloAtlas ultimaFila =
                MapaSpritesCampeones.obtenerRectangulo(
                        new MapaSpritesCampeones.Coordenada(28, 21),
                        2680,
                        2934);

        assertEquals(0, primeraFila.y());
        assertEquals(21 * 2680 / 25, primeraFila.x());
        assertEquals(primeraFila.x(), ultimaFila.x());
        assertEquals(28 * 2934 / 29, ultimaFila.y());
        assertEquals(2934, ultimaFila.y() + ultimaFila.alto());
    }

    private String leerRecurso(String ruta) throws IOException {
        String contenido;
        try (InputStream recurso = getClass().getClassLoader().getResourceAsStream(ruta)) {
            assertNotNull(recurso);
            contenido = new String(recurso.readAllBytes(), StandardCharsets.UTF_8);
        }
        return contenido;
    }

    private Set<String> obtenerNombresCatalogo(String contenido) {
        String[] lineas = contenido.strip().split("\\R");
        Set<String> nombres = new HashSet<>();
        for (int indice = 1; indice < lineas.length; indice++) {
            String[] columnas = lineas[indice].split(";", -1);
            nombres.add(columnas[0]);
        }
        return nombres;
    }
}
