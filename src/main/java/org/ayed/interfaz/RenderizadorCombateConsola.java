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
    private static final int ANCHO_PANTALLA = 160;
    private static final int ALTO_PANTALLA = 34;
    private static final int ANCHO_CASILLA = 6;
    private static final int CANTIDAD_EVENTOS_VISIBLES = 8;
    private static final int COLUMNA_UNIDADES = 58;
    private static final int COLUMNA_SINERGIAS = 122;

    private final PrintStream salida;
    private final CalculadoraSinergias calculadoraSinergias;
    private final boolean usaAnsi;
    private final VectorDinamico<UnidadIdentificada> unidades;

    public RenderizadorCombateConsola(PrintStream salida, ConfiguracionJuego configuracion) {
        this(
                salida,
                configuracion,
                System.console() != null && !"dumb".equals(System.getenv("TERM")));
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
            pantalla[fila][COLUMNA_UNIDADES - 1] = '|';
            pantalla[fila][COLUMNA_SINERGIAS - 1] = '|';
        }
        return pantalla;
    }

    private void dibujarEncabezados(char[][] pantalla, int nivel, int ciclo) {
        escribir(pantalla, 0, 0, "COMBATE | NIVEL " + nivel + " | CICLO " + ciclo, 55);
        escribir(pantalla, 1, 0, "TABLERO 8x8", 55);
        escribir(pantalla, 1, COLUMNA_UNIDADES, "UNIDADES | PV actuales/max | TIPO/EG", 62);
        escribir(pantalla, 1, COLUMNA_SINERGIAS, "SINERGIAS ACTIVAS", 38);
        escribir(pantalla, 2, 0, "     0     1     2     3     4     5     6     7", 55);
        escribir(pantalla, 2, COLUMNA_UNIDADES, "EQUIPO ID   NOMBRE | PV | TIPO/EG", 62);
        escribir(pantalla, 2, COLUMNA_SINERGIAS, "ALIADAS", 38);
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
            escribir(pantalla, i + 3, COLUMNA_UNIDADES, descripcion, 62);
        }
    }

    private void dibujarSinergias(char[][] pantalla) {
        VectorDinamico<Campeon> aliados = obtenerCampeones(true);
        VectorDinamico<Campeon> enemigos = obtenerCampeones(false);
        VectorDinamico<SinergiaActiva> sinergiasAliadas =
                this.calculadoraSinergias.calcular(aliados);
        VectorDinamico<SinergiaActiva> sinergiasEnemigas =
                this.calculadoraSinergias.calcular(enemigos);
        int fila = 3;

        fila = escribirSinergias(pantalla, fila, sinergiasAliadas);
        if (fila < 22) {
            escribir(pantalla, fila, COLUMNA_SINERGIAS, "ENEMIGAS", 38);
            fila++;
        }
        escribirSinergias(pantalla, fila, sinergiasEnemigas);
    }

    private int escribirSinergias(
            char[][] pantalla,
            int filaInicial,
            VectorDinamico<SinergiaActiva> sinergias) {
        int fila = filaInicial;
        if (sinergias.tamanio() == 0 && fila < 23) {
            escribir(pantalla, fila, COLUMNA_SINERGIAS, "Ninguna activa.", 38);
            fila++;
        }
        for (int i = 0; i < sinergias.tamanio() && fila < 23; i++) {
            SinergiaActiva activa = sinergias.obtener(i);
            escribir(pantalla, fila, COLUMNA_SINERGIAS, describirSinergia(activa), 38);
            fila++;
        }
        return fila;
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
            this.salida.println(pantalla[fila]);
        }
        this.salida.flush();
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
