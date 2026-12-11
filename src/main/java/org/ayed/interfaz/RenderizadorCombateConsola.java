package org.ayed.interfaz;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import org.ayed.aplicacion.VistaCombate;
import org.ayed.aplicacion.VistaPartida;

/**
 * Dibuja el estado del combate en regiones fijas de la terminal.
 */
public class RenderizadorCombateConsola {
    private static final int ANCHO_PANTALLA = 120;
    private static final int ALTO_PANTALLA = 28;
    private static final int ANCHO_CASILLA = 6;
    private static final int CANTIDAD_EVENTOS_VISIBLES = 5;
    private static final int COLUMNA_UNIDADES = 53;
    private static final int ANCHO_UNIDADES = ANCHO_PANTALLA - COLUMNA_UNIDADES;
    private static final int ANCHO_SINERGIAS = COLUMNA_UNIDADES - 1;
    private static final int FILA_SINERGIAS_ALIADAS = 11;
    private static final int FILA_SINERGIAS_ENEMIGAS = 16;
    private static final int FILAS_SINERGIAS_POR_BANDO = 4;

    private final PrintStream salida;
    private final boolean usaAnsi;
    private final List<UnidadIdentificada> unidades;
    private final GeneradorAbreviaturas generadorAbreviaturas;

    public RenderizadorCombateConsola(PrintStream salida) {
        this(
                salida,
                usaAnsiPorDefecto());
    }

    RenderizadorCombateConsola(
            PrintStream salida,
            boolean usaAnsi) {
        if (salida == null) {
            throw new IllegalArgumentException();
        }
        this.salida = salida;
        this.usaAnsi = usaAnsi;
        this.unidades = new ArrayList<>();
        this.generadorAbreviaturas = new GeneradorAbreviaturas();
    }

    /**
     * Dibuja una única línea de separación entre dos frames consecutivos.
     * <p>
     * El frame ya ocupa toda la altura visible de la consola, así que agregar
     * líneas en blanco haría que el público se desplace y se pierda el encabezado.
     */
    public void separarCiclos() {
        this.salida.println("=".repeat(ANCHO_PANTALLA));
    }

    /**
     * Descarta las referencias y abreviaturas del combate anterior.
     */
    public void iniciarCombate() {
        this.unidades.clear();
        this.generadorAbreviaturas.reiniciar();
    }

    /**
     * Redibuja el tablero, las fichas, las sinergias y los eventos recientes.
     */
    public void renderizar(
            VistaCombate combate,
            List<String> eventos) {
        if (combate == null || eventos == null
                || combate.obtenerNivel() < 1 || combate.obtenerCiclo() < 0) {
            throw new IllegalArgumentException();
        }

        registrarUnidades(combate);
        char[][] pantalla = crearPantalla();
        dibujarEncabezados(pantalla, combate.obtenerNivel(), combate.obtenerCiclo());
        dibujarTablero(pantalla, combate);
        dibujarUnidades(pantalla, combate);
        dibujarSinergias(pantalla, combate);
        dibujarEventos(pantalla, eventos);
        mostrarPantalla(pantalla);
    }

    private char[][] crearPantalla() {
        char[][] pantalla = new char[ALTO_PANTALLA][ANCHO_PANTALLA];
        for (int fila = 0; fila < ALTO_PANTALLA; fila++) {
            Arrays.fill(pantalla[fila], ' ');
            if (fila < 23) {
                pantalla[fila][COLUMNA_UNIDADES - 1] = '|';
            }
        }
        return pantalla;
    }

    private void dibujarEncabezados(char[][] pantalla, int nivel, int ciclo) {
        escribir(pantalla, 0, 0, "COMBATE | NIVEL " + nivel + " | CICLO " + ciclo, ANCHO_PANTALLA);
        escribir(pantalla, 1, 0, "TABLERO 8x8", ANCHO_SINERGIAS);
        escribir(
                pantalla,
                1,
                COLUMNA_UNIDADES,
                "UNIDADES | PV actuales/max | TIPO/EG",
                ANCHO_UNIDADES);
        escribir(
                pantalla,
                2,
                0,
                "     0     1     2     3     4     5     6     7",
                ANCHO_SINERGIAS);
        escribir(
                pantalla,
                2,
                COLUMNA_UNIDADES,
                "EQUIPO ID   NOMBRE | PV | TIPO/EG",
                ANCHO_UNIDADES);
        escribir(pantalla, FILA_SINERGIAS_ALIADAS, 0, "SINERGIAS ALIADAS", ANCHO_SINERGIAS);
        escribir(pantalla, FILA_SINERGIAS_ENEMIGAS, 0, "SINERGIAS ENEMIGAS", ANCHO_SINERGIAS);
        escribir(pantalla, 21, 0, "-".repeat(ANCHO_PANTALLA), ANCHO_PANTALLA);
        escribir(
                pantalla,
                22,
                0,
                "EVENTOS RECIENTES | CICLO " + ciclo,
                ANCHO_PANTALLA);
    }

    private void dibujarTablero(char[][] pantalla, VistaCombate combate) {
        for (int fila = 0; fila < combate.obtenerCantidadFilas(); fila++) {
            int filaPantalla = fila + 3;
            escribir(pantalla, filaPantalla, 0, String.format(Locale.ROOT, "%2d ", fila), 3);
            for (int columna = 0; columna < combate.obtenerCantidadColumnas(); columna++) {
                int identificador = combate.obtenerIdentificadorEnCasilla(fila, columna);
                String ficha = identificador < 0
                        ? "[    ]"
                        : "[" + buscarUnidad(identificador).abreviatura + "]";
                escribir(
                        pantalla,
                        filaPantalla,
                        3 + columna * ANCHO_CASILLA,
                        ficha,
                        ANCHO_CASILLA);
            }
        }
    }

    private void dibujarUnidades(char[][] pantalla, VistaCombate combate) {
        List<VistaCombate.Unidad> unidadesVista = combate.obtenerUnidades();
        for (int i = 0; i < unidadesVista.size() && i < 20; i++) {
            VistaCombate.Unidad unidad = unidadesVista.get(i);
            String abreviatura = buscarUnidad(unidad.identificador()).abreviatura;
            String equipo = unidad.aliada() ? "A" : "E";
            String estado = unidad.viva() ? "" : " KO";
            String descripcion = String.format(
                    Locale.ROOT,
                    "%s %-4s %s %d/%d %s/%s%s",
                    equipo,
                    abreviatura,
                    unidad.nombre(),
                    unidad.vidaActual(),
                    unidad.vidaMaxima(),
                    unidad.tipo(),
                    unidad.estrellaGuardiana(),
                    estado);
            escribir(pantalla, i + 3, COLUMNA_UNIDADES, descripcion, ANCHO_UNIDADES);
        }
    }

    private void dibujarSinergias(char[][] pantalla, VistaCombate combate) {
        escribirSinergias(
                pantalla,
                FILA_SINERGIAS_ALIADAS + 1,
                combate.obtenerSinergiasAliadas());
        escribirSinergias(
                pantalla,
                FILA_SINERGIAS_ENEMIGAS + 1,
                combate.obtenerSinergiasEnemigas());
    }

    private void escribirSinergias(
            char[][] pantalla,
            int filaInicial,
            List<VistaPartida.Sinergia> sinergias) {
        int fila = filaInicial;
        int columna = 0;
        int filaFinal = filaInicial + FILAS_SINERGIAS_POR_BANDO;
        boolean cabenTodas = true;
        if (sinergias.isEmpty()) {
            escribir(pantalla, fila, 0, "Ninguna activa.", ANCHO_SINERGIAS);
            fila++;
        }
        for (int i = 0; i < sinergias.size() && cabenTodas; i++) {
            VistaPartida.Sinergia activa = sinergias.get(i);
            String descripcion = describirSinergiaCompacta(activa);
            int separador = columna == 0 ? 0 : 2;
            if (columna + separador + descripcion.length() > ANCHO_SINERGIAS) {
                fila++;
                columna = 0;
                separador = 0;
            }
            if (fila >= filaFinal) {
                escribir(
                        pantalla,
                        filaFinal - 1,
                        0,
                        "+" + (sinergias.size() - i) + " más",
                        ANCHO_SINERGIAS);
                cabenTodas = false;
            } else {
                columna += separador;
                escribir(
                        pantalla,
                        fila,
                        columna,
                        descripcion,
                        ANCHO_SINERGIAS - columna);
                columna += descripcion.length();
            }
        }
    }

    String describirSinergia(VistaPartida.Sinergia activa) {
        int bonificacion = activa.bonificacion();
        String signo = bonificacion > 0 ? "+" : "";
        String descripcion = activa.nombre()
                + " (" + activa.cantidadCampeones() + "): "
                + signo + bonificacion + " "
                + activa.estadistica();
        return descripcion;
    }

    private String describirSinergiaCompacta(VistaPartida.Sinergia activa) {
        int bonificacion = activa.bonificacion();
        String signo = bonificacion > 0 ? "+" : "";
        String estadistica = activa.estadistica();
        if ("MANA_MAXIMO".equals(activa.estadistica())) {
            estadistica = "MANA_MAX";
        } else if ("MANA_POR_ATAQUE".equals(activa.estadistica())) {
            estadistica = "MANA_ATQ";
        }
        String descripcion = activa.nombre()
                + "(" + activa.cantidadCampeones() + "):"
                + signo + bonificacion + " " + estadistica;
        return descripcion;
    }

    private void dibujarEventos(char[][] pantalla, List<String> eventos) {
        int cantidad = Math.min(eventos.size(), CANTIDAD_EVENTOS_VISIBLES);
        int primerEvento = eventos.size() - cantidad;
        for (int i = 0; i < cantidad; i++) {
            escribir(pantalla, 23 + i, 0, eventos.get(primerEvento + i), ANCHO_PANTALLA);
        }
    }

    private void registrarUnidades(VistaCombate combate) {
        for (VistaCombate.Unidad unidad : combate.obtenerUnidades()) {
            if (buscarUnidadExistente(unidad.identificador()) == null) {
                String abreviatura = this.generadorAbreviaturas.generar(
                        unidad.nombre(), unidad.abreviatura());
                this.unidades.add(new UnidadIdentificada(
                        unidad.identificador(), abreviatura));
            }
        }
    }

    private UnidadIdentificada buscarUnidad(int identificador) {
        UnidadIdentificada encontrada = buscarUnidadExistente(identificador);
        if (encontrada == null) {
            throw new IllegalStateException("No se encontró la ficha del campeón.");
        }
        return encontrada;
    }

    private UnidadIdentificada buscarUnidadExistente(int identificador) {
        UnidadIdentificada encontrada = null;
        for (UnidadIdentificada unidad : this.unidades) {
            if (unidad.identificador == identificador) {
                encontrada = unidad;
            }
        }
        return encontrada;
    }

    String generarAbreviatura(String nombre) {
        return this.generadorAbreviaturas.generar(nombre);
    }

    String generarAbreviaturaBase(String nombre) {
        return this.generadorAbreviaturas.generarBase(nombre);
    }

    private void escribir(char[][] pantalla, int fila, int columna, String texto, int maximo) {
        for (int i = 0;
                i < texto.length() && i < maximo && columna + i < ANCHO_PANTALLA;
                i++) {
            pantalla[fila][columna + i] = texto.charAt(i);
        }
    }

    private void mostrarPantalla(char[][] pantalla) {
        StringBuilder bloque = new StringBuilder();
        if (this.usaAnsi) {
            bloque.append("\u001b[2J\u001b[H");
        }
        for (int fila = 0; fila < ALTO_PANTALLA; fila++) {
            bloque.append(pantalla[fila]).append('\n');
        }
        this.salida.print(bloque);
        this.salida.flush();
    }

    private static boolean usaAnsiPorDefecto() {
        String configuracion = System.getProperty("ayed.ansi");
        boolean usaAnsi;
        if (configuracion != null) {
            usaAnsi = Boolean.parseBoolean(configuracion);
        } else {
            String terminal = System.getenv("TERM");
            boolean termCompatible = terminal != null
                    && !terminal.isBlank()
                    && !"dumb".equals(terminal);
            usaAnsi = termCompatible || System.console() != null;
        }
        return usaAnsi;
    }

    private static class UnidadIdentificada {
        private final int identificador;
        private final String abreviatura;

        private UnidadIdentificada(int identificador, String abreviatura) {
            this.identificador = identificador;
            this.abreviatura = abreviatura;
        }
    }
}
