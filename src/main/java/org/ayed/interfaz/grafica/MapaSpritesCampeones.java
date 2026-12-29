package org.ayed.interfaz.grafica;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class MapaSpritesCampeones {
    private static final String ENCABEZADO = "nombre;fila;columna";
    private static final int CANTIDAD_FILAS = 29;
    private static final int CANTIDAD_COLUMNAS = 25;

    private MapaSpritesCampeones() {
    }

    static Map<String, Coordenada> parsear(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El mapa de sprites está vacío.");
        }

        String[] lineas = contenido.strip().split("\\R");
        if (!ENCABEZADO.equals(lineas[0].strip())) {
            throw new IllegalArgumentException(
                    "El encabezado del mapa de sprites debe ser " + ENCABEZADO + ".");
        }

        Map<String, Coordenada> coordenadasPorCampeon = new HashMap<>();
        Set<Coordenada> coordenadasUsadas = new HashSet<>();
        for (int indice = 1; indice < lineas.length; indice++) {
            String[] columnas = lineas[indice].split(";", -1);
            int numeroLinea = indice + 1;
            if (columnas.length != 3) {
                throw new IllegalArgumentException(
                        "Formato inválido en el mapa de sprites, línea " + numeroLinea + ".");
            }

            String nombre = columnas[0].strip();
            if (nombre.isEmpty()) {
                throw new IllegalArgumentException(
                        "Falta el nombre del campeón en la línea " + numeroLinea + ".");
            }

            int fila = parsearEntero(columnas[1], "fila", numeroLinea);
            int columna = parsearEntero(columnas[2], "columna", numeroLinea);
            if (fila < 0 || fila >= CANTIDAD_FILAS
                    || columna < 0 || columna >= CANTIDAD_COLUMNAS) {
                throw new IllegalArgumentException(
                        "Coordenada fuera del atlas en la línea " + numeroLinea + ".");
            }

            Coordenada coordenada = new Coordenada(fila, columna);
            if (coordenadasPorCampeon.putIfAbsent(nombre, coordenada) != null) {
                throw new IllegalArgumentException(
                        "Campeón duplicado en el mapa de sprites: " + nombre + ".");
            }
            if (!coordenadasUsadas.add(coordenada)) {
                throw new IllegalArgumentException(
                        "Coordenada duplicada en el mapa de sprites, línea " + numeroLinea + ".");
            }
        }

        return Map.copyOf(coordenadasPorCampeon);
    }

    static RectanguloAtlas obtenerRectangulo(
            Coordenada coordenada,
            int anchoAtlas,
            int altoAtlas) {
        if (coordenada == null || anchoAtlas <= 0 || altoAtlas <= 0) {
            throw new IllegalArgumentException("La coordenada y el tamaño del atlas son inválidos.");
        }

        int xInicio = coordenada.columna() * anchoAtlas / CANTIDAD_COLUMNAS;
        int xFin = (coordenada.columna() + 1) * anchoAtlas / CANTIDAD_COLUMNAS;
        int yInicio = coordenada.fila() * altoAtlas / CANTIDAD_FILAS;
        int yFin = (coordenada.fila() + 1) * altoAtlas / CANTIDAD_FILAS;
        RectanguloAtlas rectangulo = new RectanguloAtlas(
                xInicio,
                yInicio,
                xFin - xInicio,
                yFin - yInicio);
        return rectangulo;
    }

    private static int parsearEntero(String valor, String campo, int numeroLinea) {
        int entero;
        try {
            entero = Integer.parseInt(valor.strip());
        } catch (NumberFormatException excepcion) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser numérico en la línea " + numeroLinea + ".",
                    excepcion);
        }
        return entero;
    }

    record Coordenada(int fila, int columna) {
    }

    record RectanguloAtlas(int x, int y, int ancho, int alto) {
    }
}
