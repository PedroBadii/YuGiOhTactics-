package org.ayed.interfaz;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Locale;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.sinergia.CalculadoraSinergias;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.Tablero;

/**
 * Dibuja el estado del combate en regiones fijas de la terminal.
 */
public class RenderizadorCombateConsola {
    private static final int ANCHO_PANTALLA = 120;
    private static final int ALTO_PANTALLA = 30;
    private static final int ANCHO_CASILLA = 6;
    private static final int CANTIDAD_EVENTOS_VISIBLES = 5;
    private static final int COLUMNA_UNIDADES = 53;
    private static final int ANCHO_UNIDADES = ANCHO_PANTALLA - COLUMNA_UNIDADES;
    private static final int ANCHO_SINERGIAS = COLUMNA_UNIDADES - 1;
    private static final int FILA_SINERGIAS_ALIADAS = 11;
    private static final int FILA_SINERGIAS_ENEMIGAS = 17;
    private static final int FILAS_SINERGIAS_POR_BANDO = 5;

    private final PrintStream salida;
    private final CalculadoraSinergias calculadoraSinergias;
    private final boolean usaAnsi;
    private final VectorDinamico<UnidadIdentificada> unidades;

    public RenderizadorCombateConsola(PrintStream salida, ConfiguracionJuego configuracion) {
        this(
                salida,
                configuracion,
                usaAnsiPorDefecto());
    }

    RenderizadorCombateConsola(
            PrintStream salida,
            ConfiguracionJuego configuracion,
            boolean usaAnsi) {
        if (salida == null || configuracion == null) {
            throw new IllegalArgumentException();
        }
        this.salida = salida;
        this.calculadoraSinergias =
                new CalculadoraSinergias(configuracion.obtenerSinergias());
        this.usaAnsi = usaAnsi;
        this.unidades = new VectorDinamico<>();
    }

    /**
     * Descarta las referencias y abreviaturas del combate anterior.
     */
    public void iniciarCombate() {
        while (this.unidades.tamanio() > 0) {
            this.unidades.eliminar();
        }
    }

    /**
     * Redibuja el tablero, las fichas, las sinergias y los eventos recientes.
     */
    public void renderizar(
            Tablero tablero,
            Combate combate,
            int nivel,
            int ciclo,
            VectorDinamico<String> eventos) {
        if (tablero == null || combate == null || eventos == null || nivel < 1 || ciclo < 0) {
            throw new IllegalArgumentException();
        }

        registrarUnidades(tablero);
        char[][] pantalla = crearPantalla();
        dibujarEncabezados(pantalla, nivel, ciclo);
        dibujarTablero(pantalla, tablero);
        dibujarUnidades(pantalla, combate);
        dibujarSinergias(pantalla);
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
        escribir(pantalla, 23, 0, "-".repeat(ANCHO_PANTALLA), ANCHO_PANTALLA);
        escribir(pantalla, 24, 0, "EVENTOS RECIENTES", ANCHO_PANTALLA);
    }

    private void dibujarTablero(char[][] pantalla, Tablero tablero) {
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            int filaPantalla = fila + 3;
            escribir(pantalla, filaPantalla, 0, String.format(Locale.ROOT, "%2d ", fila), 3);
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                String ficha = campeon == null
                        ? "[    ]"
                        : "[" + buscarUnidad(campeon).abreviatura + "]";
                escribir(
                        pantalla,
                        filaPantalla,
                        3 + columna * ANCHO_CASILLA,
                        ficha,
                        ANCHO_CASILLA);
            }
        }
    }

    private void dibujarUnidades(char[][] pantalla, Combate combate) {
        for (int i = 0; i < this.unidades.tamanio() && i < 20; i++) {
            UnidadIdentificada unidad = this.unidades.obtener(i);
            Campeon campeon = unidad.campeon;
            int vidaMaxima = combate.obtenerEstadisticaEfectiva(campeon, Estadistica.VIDA);
            String nombreTipo = campeon.obtenerTipo() == null
                    ? "-"
                    : campeon.obtenerTipo().obtenerNombre();
            String nombreEstrella = campeon.obtenerEstrellaGuardiana() == null
                    ? "-"
                    : campeon.obtenerEstrellaGuardiana().obtenerNombre();
            String equipo = unidad.esAliada ? "A" : "E";
            String estado = campeon.estaVivo() ? "" : " KO";
            String descripcion = String.format(
                    Locale.ROOT,
                    "%s %-4s %s %d/%d %s/%s%s",
                    equipo,
                    unidad.abreviatura,
                    campeon.obtenerNombre(),
                    campeon.obtenerVidaActual(),
                    vidaMaxima,
                    nombreTipo,
                    nombreEstrella,
                    estado);
            escribir(pantalla, i + 3, COLUMNA_UNIDADES, descripcion, ANCHO_UNIDADES);
        }
    }

    private void dibujarSinergias(char[][] pantalla) {
        VectorDinamico<Campeon> aliados = obtenerCampeones(true);
        VectorDinamico<Campeon> enemigos = obtenerCampeones(false);
        VectorDinamico<SinergiaActiva> sinergiasAliadas =
                this.calculadoraSinergias.calcular(aliados);
        VectorDinamico<SinergiaActiva> sinergiasEnemigas =
                this.calculadoraSinergias.calcular(enemigos);
        escribirSinergias(
                pantalla,
                FILA_SINERGIAS_ALIADAS + 1,
                sinergiasAliadas);
        escribirSinergias(
                pantalla,
                FILA_SINERGIAS_ENEMIGAS + 1,
                sinergiasEnemigas);
    }

    private void escribirSinergias(
            char[][] pantalla,
            int filaInicial,
            VectorDinamico<SinergiaActiva> sinergias) {
        int fila = filaInicial;
        int columna = 0;
        int filaFinal = filaInicial + FILAS_SINERGIAS_POR_BANDO;
        boolean cabenTodas = true;
        if (sinergias.tamanio() == 0) {
            escribir(pantalla, fila, 0, "Ninguna activa.", ANCHO_SINERGIAS);
            fila++;
        }
        for (int i = 0; i < sinergias.tamanio() && cabenTodas; i++) {
            SinergiaActiva activa = sinergias.obtener(i);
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
                        "+" + (sinergias.tamanio() - i) + " más",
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

    String describirSinergia(SinergiaActiva activa) {
        int bonificacion = activa.obtenerBonificacion();
        String signo = bonificacion > 0 ? "+" : "";
        String descripcion = activa.obtenerNombre()
                + " (" + activa.obtenerCantidadCampeones() + "): "
                + signo + bonificacion + " "
                + activa.obtenerEstadisticaBonificada();
        return descripcion;
    }

    private String describirSinergiaCompacta(SinergiaActiva activa) {
        int bonificacion = activa.obtenerBonificacion();
        String signo = bonificacion > 0 ? "+" : "";
        String estadistica = activa.obtenerEstadisticaBonificada().name();
        if (activa.obtenerEstadisticaBonificada() == Estadistica.MANA_MAXIMO) {
            estadistica = "MANA_MAX";
        } else if (activa.obtenerEstadisticaBonificada() == Estadistica.MANA_POR_ATAQUE) {
            estadistica = "MANA_ATQ";
        }
        String descripcion = activa.obtenerNombre()
                + "(" + activa.obtenerCantidadCampeones() + "):"
                + signo + bonificacion + " " + estadistica;
        return descripcion;
    }

    private VectorDinamico<Campeon> obtenerCampeones(boolean aliados) {
        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        for (int i = 0; i < this.unidades.tamanio(); i++) {
            UnidadIdentificada unidad = this.unidades.obtener(i);
            if (unidad.esAliada == aliados) {
                campeones.agregar(unidad.campeon);
            }
        }
        return campeones;
    }

    private void dibujarEventos(char[][] pantalla, VectorDinamico<String> eventos) {
        int cantidad = Math.min(eventos.tamanio(), CANTIDAD_EVENTOS_VISIBLES);
        int primerEvento = eventos.tamanio() - cantidad;
        for (int i = 0; i < cantidad; i++) {
            escribir(pantalla, 25 + i, 0, eventos.obtener(primerEvento + i), ANCHO_PANTALLA);
        }
    }

    private void registrarUnidades(Tablero tablero) {
        int primeraFilaAliada = tablero.obtenerFilas() / 2;
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null && buscarUnidadExistente(campeon) == null) {
                    String abreviatura = generarAbreviatura(campeon.obtenerNombre());
                    boolean esAliada = fila >= primeraFilaAliada;
                    this.unidades.agregar(
                            new UnidadIdentificada(campeon, abreviatura, esAliada));
                }
            }
        }
    }

    private UnidadIdentificada buscarUnidad(Campeon campeon) {
        UnidadIdentificada encontrada = buscarUnidadExistente(campeon);
        if (encontrada == null) {
            throw new IllegalStateException("No se encontró la ficha del campeón.");
        }
        return encontrada;
    }

    private UnidadIdentificada buscarUnidadExistente(Campeon campeon) {
        UnidadIdentificada encontrada = null;
        for (int i = 0; i < this.unidades.tamanio(); i++) {
            UnidadIdentificada unidad = this.unidades.obtener(i);
            if (unidad.campeon == campeon) {
                encontrada = unidad;
            }
        }
        return encontrada;
    }

    String generarAbreviatura(String nombre) {
        String base = generarAbreviaturaBase(nombre);
        String abreviatura = base;
        int numero = 1;
        while (existeAbreviatura(abreviatura)) {
            String sufijo = String.format(Locale.ROOT, "%02d", numero);
            int longitudPrefijo = ANCHO_CASILLA - 2 - sufijo.length();
            String prefijo = base.substring(0, Math.min(longitudPrefijo, base.length()));
            abreviatura = prefijo + sufijo;
            numero++;
        }
        return abreviatura;
    }

    String generarAbreviaturaBase(String nombre) {
        String[] palabras = nombre.split("(?=[A-Z])");
        StringBuilder base = new StringBuilder();
        int caracteresIniciales = Math.min(2, palabras[0].length());
        base.append(palabras[0], 0, caracteresIniciales);
        for (int i = 1; i < palabras.length && base.length() < 4; i++) {
            base.append(palabras[i].charAt(0));
        }
        for (int i = palabras.length - 1; i >= 0 && base.length() < 4; i--) {
            int inicio = i == 0 ? caracteresIniciales : 1;
            for (int j = inicio; j < palabras[i].length() && base.length() < 4; j++) {
                base.append(palabras[i].charAt(j));
            }
        }
        return String.format(Locale.ROOT, "%-4s", base.toString().toUpperCase(Locale.ROOT));
    }

    private boolean existeAbreviatura(String abreviatura) {
        boolean existe = false;
        for (int i = 0; i < this.unidades.tamanio(); i++) {
            if (this.unidades.obtener(i).abreviatura.equals(abreviatura)) {
                existe = true;
            }
        }
        return existe;
    }

    private void escribir(char[][] pantalla, int fila, int columna, String texto, int maximo) {
        for (int i = 0;
                i < texto.length() && i < maximo && columna + i < ANCHO_PANTALLA;
                i++) {
            pantalla[fila][columna + i] = texto.charAt(i);
        }
    }

    private void mostrarPantalla(char[][] pantalla) {
        if (this.usaAnsi) {
            this.salida.print("\u001b[2J\u001b[H");
        }
        for (int fila = 0; fila < ALTO_PANTALLA; fila++) {
            this.salida.print(pantalla[fila]);
            if (fila < ALTO_PANTALLA - 1) {
                this.salida.println();
            }
        }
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
        private final Campeon campeon;
        private final String abreviatura;
        private final boolean esAliada;

        private UnidadIdentificada(Campeon campeon, String abreviatura, boolean esAliada) {
            this.campeon = campeon;
            this.abreviatura = abreviatura;
            this.esAliada = esAliada;
        }
    }
}
