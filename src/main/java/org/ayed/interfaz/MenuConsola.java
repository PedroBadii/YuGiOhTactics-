package org.ayed.interfaz;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.BancoLlenoException;
import org.ayed.tft.ejercito.ArchivoNoGuardadoException;
import org.ayed.tft.ejercito.ArchivoNoExistenteException;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.ejercito.LimiteDeUnidadesException;
import org.ayed.tft.ejercito.OroInsuficienteException;
import org.ayed.tft.ejercito.ZonaNoPermitidaException;
import org.ayed.tft.objeto.CombinacionNoEncontradaException;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.sinergia.CalculadoraSinergias;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.CampeonNoEncontradoException;

/**
 * Interfaz de texto para preparar ejércitos y jugar la partida.
 */
public class MenuConsola {
    private static final int CANTIDAD_COMPONENTES_INICIALES = 2;
    private static final long DURACION_CICLO_MS_PREDETERMINADA = 1000;
    private static final long DURACION_RESULTADO_MS = 1000;
    private static final int ANCHO_PANEL_TABLERO = 59;
    private static final Path RUTA_PARTIDA = Path.of("partidas", "partida.save");
    private static final int ORO_PARA_REFRESCAR = 2;

    private final Partida partida;
    private final Scanner entrada;
    private final PrintStream salida;
    private final RenderizadorCombateConsola renderizadorCombate;
    private final RegistroCombateArchivo registroCombate;
    private final long duracionCicloMs;
    private final Path rutaPartida;
    private final VectorDinamico<String> eventosRecientes;
    private int cantidadEventosProcesados;
    private boolean finEntrada;
    private boolean registroCombateDisponible;
    private boolean esperaInterrumpida;
    private String mensajeErrorRegistro;

    public MenuConsola(Partida partida) {
        this(partida, new Scanner(System.in), System.out);
    }

    public MenuConsola(Partida partida, Scanner entrada, PrintStream salida) {
        this(partida, entrada, salida, new RegistroCombateArchivo());
    }

    MenuConsola(
            Partida partida,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate) {
        this(
                partida,
                entrada,
                salida,
                registroCombate,
                obtenerDuracionCicloMs(),
                RUTA_PARTIDA);
    }

    MenuConsola(
            Partida partida,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate,
            long duracionCicloMs) {
        this(partida, entrada, salida, registroCombate, duracionCicloMs, RUTA_PARTIDA);
    }

    MenuConsola(
            Partida partida,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate,
            long duracionCicloMs,
            Path rutaPartida) {
        if (partida == null
                || entrada == null
                || salida == null
                || registroCombate == null
                || rutaPartida == null) {
            throw new IllegalArgumentException();
        }
        if (duracionCicloMs < 0) {
            throw new IllegalArgumentException("La duración del ciclo no puede ser negativa.");
        }
        this.partida = partida;
        this.entrada = entrada;
        this.salida = salida;
        this.renderizadorCombate = new RenderizadorCombateConsola(
                salida, partida.obtenerConfiguracion());
        this.registroCombate = registroCombate;
        this.duracionCicloMs = duracionCicloMs;
        this.rutaPartida = rutaPartida;
        this.eventosRecientes = new VectorDinamico<>();
        this.cantidadEventosProcesados = 0;
        this.finEntrada = false;
        this.registroCombateDisponible = true;
        this.esperaInterrumpida = false;
        this.mensajeErrorRegistro = null;
    }

    /**
     * Ejecuta la fase de preparación y los combates hasta terminar o recibir salida.
     */
    public void ejecutar() {
        boolean continuar = seleccionarModoInicial();
        while (continuar && !partidaFinalizada()) {
            if (partida.obtenerEstado() == EstadoPartida.PREPARACION) {
                mostrarPreparacion();
                int opcion = leerNumero("Opción: ");
                if (finEntrada || opcion == 0) {
                    continuar = false;
                } else {
                    procesarOpcion(opcion);
                }
            }
        }
        mostrarFinPartida();
    }

    private boolean seleccionarModoInicial() {
        boolean continuar = true;
        boolean iniciado = false;
        while (continuar && !iniciado) {
            salida.println("1 Nueva partida  2 Cargar partida  0 Salir");
            int opcion = leerNumero("Opción: ");
            if (finEntrada || opcion == 0) {
                continuar = false;
                iniciado = true;
            } else if (opcion == 1) {
                iniciarRegistroPartidaNueva();
                continuar = seleccionarComponentesIniciales();
                iniciado = true;
            } else if (opcion == 2) {
                iniciado = cargarPartida();
            } else {
                salida.println("Opción inválida.");
            }
        }
        return continuar;
    }

    private boolean partidaFinalizada() {
        boolean finalizada = partida.obtenerEstado() == EstadoPartida.COMPLETADA
                || partida.obtenerEstado() == EstadoPartida.PERDIDA;
        return finalizada;
    }

    private boolean seleccionarComponentesIniciales() {
        boolean continuar = true;
        for (int i = 0; i < CANTIDAD_COMPONENTES_INICIALES && continuar; i++) {
            mostrarComponentes();
            int indice = leerIndice(
                    1,
                    partida.obtenerConfiguracion().obtenerComponentes().tamanio(),
                    "Elegí el componente inicial " + (i + 1) + ": ");
            if (indice < 0) {
                continuar = false;
            } else {
                Componente componente =
                        partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
                partida.obtenerEjercitoJugador().agregarObjeto(componente);
                salida.println("Agregaste " + componente.obtenerNombre() + ".");
            }
        }
        return continuar;
    }

    private void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> comprarCampeon();
            case 2 -> refrescarTienda();
            case 3 -> venderCampeon();
            case 4 -> desplegarCampeon();
            case 5 -> replegarCampeon();
            case 6 -> combinarComponentes();
            case 7 -> equiparObjeto();
            case 8 -> desequiparObjeto();
            case 9 -> iniciarCombate();
            case 10 -> mostrarSinergiasAliadas();
            case 11 -> guardarPartida();
            case 12 -> cargarPartida();
            default -> salida.println("Opción inválida.");
        }
    }

    private void mostrarPreparacion() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        String[][] abreviaturas = obtenerAbreviaturasTablero(ejercito);
        salida.println();
        salida.println("------------------------------------------------------------");
        salida.println("=== PREPARACIÓN | Nivel " + partida.obtenerNivelActual()
                + " | Oro " + ejercito.obtenerOro() + " ===");
        mostrarTableroYBanco(ejercito, abreviaturas);
        mostrarPanelesInferiores(ejercito, abreviaturas);
        salida.println("1 Comprar  2 Refrescar (" + ORO_PARA_REFRESCAR + " oro)"
                + "  3 Vender  4 Desplegar  5 Replegar");
        salida.println("6 Combinar componentes  7 Equipar objeto  8 Desequipar objeto");
        salida.println("9 Combatir  10 Ver sinergias  11 Guardar partida"
                + "  12 Cargar partida  0 Salir");
    }

    private void mostrarBanco() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        salida.println("Banco:");
        for (int i = 0; i < ejercito.obtenerCapacidadDelBanco(); i++) {
            Campeon campeon = ejercito.obtenerDelBanco(i);
            String descripcion = campeon == null ? "(vacío)" : describirCampeon(campeon);
            salida.println("  " + (i + 1) + ". " + descripcion);
        }
    }

    private void mostrarPanelesInferiores(Ejercito ejercito, String[][] abreviaturas) {
        VectorDinamico<String> lineasIzquierda =
                obtenerLineasCampeonesYTienda(ejercito, abreviaturas);
        VectorDinamico<String> lineasDerecha = obtenerLineasInventario(ejercito);
        int anchoColumnaIzquierda = ANCHO_PANEL_TABLERO;
        int cantidadLineas = Math.max(lineasIzquierda.tamanio(), lineasDerecha.tamanio());
        for (int i = 0; i < lineasIzquierda.tamanio(); i++) {
            anchoColumnaIzquierda = Math.max(
                    anchoColumnaIzquierda,
                    lineasIzquierda.obtener(i).length() + 8);
        }
        for (int i = 0; i < cantidadLineas; i++) {
            String lineaIzquierda = i < lineasIzquierda.tamanio()
                    ? lineasIzquierda.obtener(i)
                    : "";
            String lineaDerecha = i < lineasDerecha.tamanio()
                    ? lineasDerecha.obtener(i)
                    : "";
            salida.printf(
                    "%-" + anchoColumnaIzquierda + "s%s%n",
                    lineaIzquierda,
                    lineaDerecha);
        }
    }

    private VectorDinamico<String> obtenerLineasCampeonesYTienda(
            Ejercito ejercito, String[][] abreviaturas) {
        VectorDinamico<String> lineas = new VectorDinamico<>();
        agregarLineasCampeonesDesplegados(ejercito, abreviaturas, lineas);
        lineas.agregar("Tienda:");
        for (int i = 0; i < ejercito.obtenerCantidadOfertas(); i++) {
            Campeon campeon = ejercito.obtenerOferta(i);
            if (campeon == null) {
                lineas.agregar("  " + (i + 1) + ". (vacía)");
            } else {
                lineas.agregar(describirOfertaTienda(i, campeon));
            }
        }
        return lineas;
    }

    private String describirOfertaTienda(int indice, Campeon campeon) {
        String estrellaGuardiana = campeon.obtenerEstrellaGuardiana() == null
                ? "sin estrella guardiana"
                : campeon.obtenerEstrellaGuardiana().obtenerNombre();
        String tipo = campeon.obtenerTipo() == null
                ? "sin tipo"
                : campeon.obtenerTipo().obtenerNombre();
        String descripcion = "  " + (indice + 1) + ". " + campeon.obtenerNombre()
                + " [estrella guardiana: " + estrellaGuardiana
                + ", tipo: " + tipo
                + ", " + campeon.obtenerRareza()
                + ", " + campeon.obtenerRareza().obtenerCosto() + " oro]";
        return descripcion;
    }

    private void agregarLineasCampeonesDesplegados(
            Ejercito ejercito, String[][] abreviaturas, VectorDinamico<String> lineas) {
        lineas.agregar("Campeones desplegados:");
        String campeonPendiente = null;
        int cantidadCampeones = 0;
        for (int fila = ejercito.obtenerFilasDelTablero() / 2;
                fila < ejercito.obtenerFilasDelTablero();
                fila++) {
            for (int columna = 0;
                    columna < ejercito.obtenerColumnasDelTablero();
                    columna++) {
                Campeon campeon = ejercito.obtenerDelTablero(fila, columna);
                if (campeon != null) {
                    String descripcion = describirCampeonDesplegado(
                            campeon, abreviaturas[fila][columna]);
                    if (campeonPendiente == null) {
                        campeonPendiente = descripcion;
                    } else {
                        lineas.agregar("  " + campeonPendiente + " | " + descripcion);
                        campeonPendiente = null;
                    }
                    cantidadCampeones++;
                }
            }
        }
        if (campeonPendiente != null) {
            lineas.agregar("  " + campeonPendiente);
        }
        if (cantidadCampeones == 0) {
            lineas.agregar("  (ninguno)");
        }
    }

    private String describirCampeonDesplegado(Campeon campeon, String abreviatura) {
        String descripcion = campeon.obtenerNombre()
                + " [" + abreviatura + "]"
                + " (" + campeon.obtenerEstrellas()
                + (campeon.obtenerEstrellas() == 1 ? " estrella" : " estrellas");
        if (campeon.obtenerCantidadObjetos() == 0) {
            descripcion += "; sin objeto)";
        } else {
            descripcion += "; objetos: ";
            for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
                if (i > 0) {
                    descripcion += ", ";
                }
                descripcion += campeon.obtenerObjeto(i).obtenerNombre();
            }
            descripcion += ")";
        }
        return descripcion;
    }

    private VectorDinamico<String> obtenerLineasInventario(Ejercito ejercito) {
        VectorDinamico<String> lineas = new VectorDinamico<>();
        lineas.agregar("Inventario:");
        if (ejercito.obtenerCantidadObjetos() == 0) {
            lineas.agregar("  (vacío)");
        } else {
            for (int i = 0; i < ejercito.obtenerCantidadObjetos(); i++) {
                lineas.agregar("  " + (i + 1) + ". "
                        + ejercito.obtenerObjeto(i).obtenerNombre());
            }
        }
        return lineas;
    }

    private void mostrarTableroYBanco(Ejercito ejercito, String[][] abreviaturas) {
        salida.printf("%-" + ANCHO_PANEL_TABLERO + "s%s%n", "Tablero aliado:", "Banco:");
        salida.printf(
                "%-" + ANCHO_PANEL_TABLERO + "s%s%n",
                describirColumnasTablero(ejercito.obtenerColumnasDelTablero()),
                "Posición / campeón");
        int cantidadFilas = Math.max(
                ejercito.obtenerFilasDelTablero(),
                ejercito.obtenerCapacidadDelBanco());
        for (int fila = 0; fila < cantidadFilas; fila++) {
            String descripcionTablero = fila < ejercito.obtenerFilasDelTablero()
                    ? describirFilaTablero(ejercito, fila, abreviaturas)
                    : "";
            String descripcionBanco = "";
            if (fila < ejercito.obtenerCapacidadDelBanco()) {
                Campeon campeon = ejercito.obtenerDelBanco(fila);
                String descripcion = campeon == null ? "(vacío)" : describirCampeon(campeon);
                descripcionBanco = (fila + 1) + ". " + descripcion;
            }
            salida.printf(
                    "%-" + ANCHO_PANEL_TABLERO + "s%s%n",
                    descripcionTablero,
                    descripcionBanco);
        }
    }

    private String describirColumnasTablero(int cantidadColumnas) {
        StringBuilder descripcion = new StringBuilder("   ");
        for (int columna = 0; columna < cantidadColumnas; columna++) {
            descripcion.append(String.format(Locale.ROOT, "%3d   ", columna));
        }
        return descripcion.toString();
    }

    private String describirFilaTablero(
            Ejercito ejercito, int fila, String[][] abreviaturas) {
        StringBuilder descripcion = new StringBuilder(
                String.format(Locale.ROOT, "%2d ", fila));
        for (int columna = 0; columna < ejercito.obtenerColumnasDelTablero(); columna++) {
            Campeon campeon = ejercito.obtenerDelTablero(fila, columna);
            if (campeon == null) {
                descripcion.append("[    ]");
            } else {
                descripcion.append(
                        String.format(
                                Locale.ROOT,
                                "[%-4s]",
                                abreviaturas[fila][columna]));
            }
        }
        return descripcion.toString();
    }

    private String[][] obtenerAbreviaturasTablero(Ejercito ejercito) {
        String[][] abreviaturas =
                new String[ejercito.obtenerFilasDelTablero()][ejercito.obtenerColumnasDelTablero()];
        GeneradorAbreviaturas generador = new GeneradorAbreviaturas();
        for (int fila = 0; fila < ejercito.obtenerFilasDelTablero(); fila++) {
            for (int columna = 0;
                    columna < ejercito.obtenerColumnasDelTablero();
                    columna++) {
                Campeon campeon = ejercito.obtenerDelTablero(fila, columna);
                if (campeon != null) {
                    abreviaturas[fila][columna] = generador.generar(
                            campeon.obtenerNombre(), campeon.obtenerAbreviatura());
                }
            }
        }
        return abreviaturas;
    }

    private void mostrarTableroCombate(int ciclo) {
        renderizadorCombate.renderizar(
                partida.obtenerTableroCombateActual(),
                partida.obtenerCombateActual(),
                partida.obtenerNivelActual(),
                ciclo,
                eventosRecientes);
    }

    private String describirCampeon(Campeon campeon) {
        String descripcion = campeon.obtenerNombre()
                + " (" + campeon.obtenerRareza()
                + ", " + campeon.obtenerEstrellas() + " estrella(s)"
                + ", " + campeon.obtenerVidaActual() + " PV)";
        for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
            descripcion += " [" + campeon.obtenerObjeto(i).obtenerNombre() + "]";
        }
        return descripcion;
    }

    private void mostrarInventario() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        VectorDinamico<String> lineas = obtenerLineasInventario(ejercito);
        for (int i = 0; i < lineas.tamanio(); i++) {
            salida.println(lineas.obtener(i));
        }
    }

    private void mostrarComponentes() {
        VectorDinamico<Componente> componentes =
                partida.obtenerConfiguracion().obtenerComponentes();
        salida.println("Componentes disponibles:");
        for (int i = 0; i < componentes.tamanio(); i++) {
            Componente componente = componentes.obtener(i);
            salida.println("  " + (i + 1) + ". " + componente.obtenerNombre()
                    + " (" + (componente.obtenerBonificacionBase() >= 0 ? "+" : "")
                    + componente.obtenerBonificacionBase() + " "
                    + componente.obtenerEstadistica() + ")");
        }
    }

    private void comprarCampeon() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        int indice = leerIndice(1, ejercito.obtenerCantidadOfertas(), "Oferta a comprar: ");
        if (indice >= 0) {
            try {
                ejercito.comprar(indice);
                salida.println("Compra realizada.");
            } catch (PosicionInvalidaException | OfertaVaciaException
                    | OroInsuficienteException | BancoLlenoException excepcion) {
                salida.println("No se pudo comprar: " + excepcion.getMessage());
            }
        }
    }

    private void refrescarTienda() {
        try {
            partida.obtenerEjercitoJugador().refrescarTienda();
            salida.println("Tienda refrescada.");
        } catch (OroInsuficienteException excepcion) {
            salida.println("No alcanza el oro para refrescar la tienda.");
        }
    }

    private void venderCampeon() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        mostrarBanco();
        int indice = leerIndice(1, ejercito.obtenerCapacidadDelBanco(), "Campeón a vender: ");
        if (indice >= 0) {
            try {
                ejercito.venderDelBanco(indice);
                salida.println("Campeón vendido; recuperaste oro y objetos.");
            } catch (PosicionInvalidaException excepcion) {
                salida.println("No se pudo vender: " + excepcion.getMessage());
            }
        }
    }

    private void desplegarCampeon() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        mostrarBanco();
        int indice = leerIndice(1, ejercito.obtenerCapacidadDelBanco(), "Campeón del banco: ");
        if (indice >= 0) {
            int fila = leerCoordenada(
                    ejercito.obtenerFilasDelTablero() / 2,
                    ejercito.obtenerFilasDelTablero() - 1,
                    "Fila aliada: ");
            int columna = leerCoordenada(
                    0, ejercito.obtenerColumnasDelTablero() - 1, "Columna: ");
            if (fila >= 0 && columna >= 0) {
                try {
                    ejercito.desplegar(indice, fila, columna);
                    salida.println("Campeón desplegado.");
                } catch (PosicionInvalidaException | ZonaNoPermitidaException
                        | EspacioOcupadoException | LimiteDeUnidadesException excepcion) {
                    salida.println("No se pudo desplegar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void replegarCampeon() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        int fila = leerCoordenada(
                ejercito.obtenerFilasDelTablero() / 2,
                ejercito.obtenerFilasDelTablero() - 1,
                "Fila del campeón: ");
        int columna = leerCoordenada(
                0, ejercito.obtenerColumnasDelTablero() - 1, "Columna: ");
        if (fila >= 0 && columna >= 0) {
            try {
                ejercito.replegar(fila, columna);
                salida.println("Campeón replegado.");
            } catch (PosicionInvalidaException | ZonaNoPermitidaException
                    | BancoLlenoException excepcion) {
                salida.println("No se pudo replegar: " + excepcion.getMessage());
            }
        }
    }

    private void combinarComponentes() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        mostrarInventario();
        if (ejercito.obtenerCantidadObjetos() < 2) {
            salida.println("Necesitás dos componentes en el inventario.");
        } else {
            int primero = leerIndice(
                    1, ejercito.obtenerCantidadObjetos(), "Primer componente: ");
            int segundo = leerIndice(
                    1, ejercito.obtenerCantidadObjetos(), "Segundo componente: ");
            if (primero >= 0 && segundo >= 0) {
                try {
                    ejercito.combinarObjetosInventario(
                            primero,
                            segundo,
                            partida.obtenerConfiguracion().obtenerCombinador());
                    salida.println("Componentes combinados.");
                } catch (PosicionInvalidaException | IllegalArgumentException
                        | CombinacionNoEncontradaException excepcion) {
                    salida.println("No se pudieron combinar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void equiparObjeto() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        mostrarInventario();
        if (ejercito.obtenerCantidadObjetos() == 0) {
            salida.println("El inventario está vacío.");
        } else {
            int indiceObjeto = leerIndice(
                    1, ejercito.obtenerCantidadObjetos(), "Objeto a equipar: ");
            int fila = leerCoordenada(
                    ejercito.obtenerFilasDelTablero() / 2,
                    ejercito.obtenerFilasDelTablero() - 1,
                    "Fila del campeón: ");
            int columna = leerCoordenada(
                    0, ejercito.obtenerColumnasDelTablero() - 1, "Columna: ");
            if (indiceObjeto >= 0 && fila >= 0 && columna >= 0) {
                try {
                    ejercito.equiparDesdeInventario(indiceObjeto, fila, columna);
                    salida.println("Objeto equipado.");
                } catch (PosicionInvalidaException | ZonaNoPermitidaException
                        | ObjetosLlenosException excepcion) {
                    salida.println("No se pudo equipar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void desequiparObjeto() {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        int fila = leerCoordenada(
                ejercito.obtenerFilasDelTablero() / 2,
                ejercito.obtenerFilasDelTablero() - 1,
                "Fila del campeón: ");
        int columna = leerCoordenada(
                0, ejercito.obtenerColumnasDelTablero() - 1, "Columna: ");
        if (fila >= 0 && columna >= 0) {
            Campeon campeon = ejercito.obtenerDelTablero(fila, columna);
            if (campeon == null) {
                salida.println("No hay un campeón en esa casilla.");
            } else if (campeon.obtenerCantidadObjetos() == 0) {
                salida.println("El campeón no tiene objetos equipados.");
            } else {
                mostrarObjetosEquipados(campeon);
                int indiceObjeto = leerIndice(
                        1, campeon.obtenerCantidadObjetos(), "Objeto a desequipar: ");
                if (indiceObjeto >= 0) {
                    try {
                        ejercito.desequiparAlInventario(fila, columna, indiceObjeto);
                        salida.println("Objeto devuelto al inventario.");
                    } catch (PosicionInvalidaException | ZonaNoPermitidaException excepcion) {
                        salida.println("No se pudo desequipar: " + excepcion.getMessage());
                    }
                }
            }
        }
    }

    private void mostrarObjetosEquipados(Campeon campeon) {
        salida.println("Objetos equipados:");
        for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
            salida.println("  " + (i + 1) + ". " + campeon.obtenerObjeto(i).obtenerNombre());
        }
    }

    private void mostrarSinergiasAliadas() {
        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        int primeraFilaAliada = ejercito.obtenerFilasDelTablero() / 2;
        for (int fila = primeraFilaAliada; fila < ejercito.obtenerFilasDelTablero(); fila++) {
            for (int columna = 0; columna < ejercito.obtenerColumnasDelTablero(); columna++) {
                Campeon campeon = ejercito.obtenerDelTablero(fila, columna);
                if (campeon != null) {
                    campeones.agregar(campeon);
                }
            }
        }
        VectorDinamico<SinergiaActiva> activas =
                new CalculadoraSinergias(
                        partida.obtenerConfiguracion().obtenerSinergias()).calcular(campeones);
        salida.println("Sinergias aliadas:");
        if (activas.tamanio() == 0) {
            salida.println("  Ninguna activa.");
        } else {
            for (int i = 0; i < activas.tamanio(); i++) {
                SinergiaActiva sinergia = activas.obtener(i);
                salida.println("  " + sinergia.obtenerNombre() + ": "
                        + sinergia.obtenerCantidadCampeones() + " campeón(es), nivel "
                        + sinergia.obtenerNivel() + ", +"
                        + sinergia.obtenerBonificacion() + " "
                        + sinergia.obtenerEstadisticaBonificada());
            }
        }
    }

    private void guardarPartida() {
        try {
            Path directorio = this.rutaPartida.getParent();
            if (directorio != null) {
                Files.createDirectories(directorio);
            }
            partida.guardar(this.rutaPartida.toString());
            salida.println("Partida guardada en " + this.rutaPartida + ".");
        } catch (IOException | IllegalArgumentException | IllegalStateException
                | ArchivoNoGuardadoException excepcion) {
            salida.println(
                    "No se pudo guardar la partida en " + this.rutaPartida + ": "
                            + excepcion.getMessage());
        }
    }

    private boolean cargarPartida() {
        boolean cargada = false;
        if (!Files.exists(this.rutaPartida)) {
            salida.println(
                    "No hay una partida guardada en " + this.rutaPartida
                            + ". Usá la opción 11 para guardar una.");
        } else {
            try {
                partida.cargar(this.rutaPartida.toString());
                salida.println("Partida cargada desde " + this.rutaPartida + ".");
                cargada = true;
            } catch (ArchivoNoExistenteException | CampeonNoEncontradoException
                    | IllegalArgumentException | IllegalStateException excepcion) {
                salida.println(
                        "No se pudo cargar la partida desde " + this.rutaPartida + ": "
                                + excepcion.getMessage());
            }
        }
        return cargada;
    }

    private void iniciarCombate() {
        try {
            partida.iniciarCombate();
            renderizadorCombate.iniciarCombate();
            while (eventosRecientes.tamanio() > 0) {
                eventosRecientes.eliminar();
            }
            this.cantidadEventosProcesados = 0;
            if (this.mensajeErrorRegistro != null) {
                agregarEventoReciente(this.mensajeErrorRegistro);
            }
            registrarInicioCombate(partida.obtenerNivelActual());
            agregarEventoReciente("Comienza el combate " + partida.obtenerNivelActual() + ".");
            agregarEventosDeCombate();
            mostrarTableroCombate(0);
            int ciclos = 0;
            boolean estadoFinalMostrado = false;
            while (partida.obtenerEstado() == EstadoPartida.COMBATE) {
                partida.avanzar();
                ciclos++;
                boolean huboEventos = agregarEventosDeCombate();
                if (huboEventos) {
                    mostrarTableroCombate(ciclos);
                    boolean combateFinalizado =
                            partida.obtenerEstado() != EstadoPartida.COMBATE;
                    esperarDuracionCiclo(combateFinalizado);
                    if (combateFinalizado) {
                        estadoFinalMostrado = true;
                    }
                }
            }
            boolean huboEventosFinales = agregarEventosDeCombate();
            if (huboEventosFinales) {
                mostrarTableroCombate(ciclos);
                esperarDuracionCiclo(true);
                estadoFinalMostrado = true;
            }
            Resultado resultado = partida.obtenerResultadoUltimoCombate();
            if (!estadoFinalMostrado) {
                mostrarTableroCombate(ciclos);
            }
            mostrarResultadoCombate(resultado);
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            salida.println("No se pudo iniciar el combate: " + excepcion.getMessage());
        }
    }

    private boolean agregarEventosDeCombate() {
        VectorDinamico<String> nuevosEventos =
                partida.obtenerCombateActual().obtenerEventosDesde(this.cantidadEventosProcesados);
        for (int i = 0; i < nuevosEventos.tamanio(); i++) {
            agregarEventoReciente(nuevosEventos.obtener(i));
        }
        if (this.registroCombateDisponible) {
            try {
                this.registroCombate.registrarEventos(nuevosEventos);
            } catch (IOException excepcion) {
                informarErrorRegistro(excepcion);
            }
        }
        this.cantidadEventosProcesados += nuevosEventos.tamanio();
        boolean hayEventos = nuevosEventos.tamanio() > 0;
        return hayEventos;
    }

    private void esperarDuracionCiclo(boolean combateFinalizado) {
        long duracion = this.duracionCicloMs;
        if (combateFinalizado && duracion > 0) {
            duracion = Math.max(duracion, DURACION_RESULTADO_MS);
        }
        if (duracion > 0 && !this.esperaInterrumpida) {
            try {
                Thread.sleep(duracion);
            } catch (InterruptedException excepcion) {
                Thread.currentThread().interrupt();
                this.esperaInterrumpida = true;
                salida.println("Se interrumpió la espera de visualización del combate.");
            }
        }
    }

    private static long obtenerDuracionCicloMs() {
        String configuracion = System.getProperty("ayed.duracionCicloMs");
        long duracion = DURACION_CICLO_MS_PREDETERMINADA;
        if (configuracion != null) {
            try {
                duracion = Long.parseLong(configuracion);
            } catch (NumberFormatException excepcion) {
                throw new IllegalArgumentException(
                        "La propiedad ayed.duracionCicloMs debe ser un entero no negativo.",
                        excepcion);
            }
        }
        if (duracion < 0) {
            throw new IllegalArgumentException(
                    "La propiedad ayed.duracionCicloMs debe ser un entero no negativo.");
        }
        return duracion;
    }

    private void iniciarRegistroPartidaNueva() {
        this.registroCombateDisponible = true;
        try {
            this.registroCombate.iniciarPartidaNueva();
        } catch (IOException excepcion) {
            informarErrorRegistro(excepcion);
        }
    }

    private void registrarInicioCombate(int numero) {
        if (this.registroCombateDisponible) {
            try {
                this.registroCombate.iniciarCombate(numero);
            } catch (IOException excepcion) {
                informarErrorRegistro(excepcion);
            }
        }
    }

    private void informarErrorRegistro(IOException excepcion) {
        this.registroCombateDisponible = false;
        this.mensajeErrorRegistro =
                "No se pudo guardar el registro en "
                        + this.registroCombate.obtenerRuta() + ": "
                        + excepcion.getMessage();
        salida.println(this.mensajeErrorRegistro);
        agregarEventoReciente(this.mensajeErrorRegistro);
    }

    private void agregarEventoReciente(String evento) {
        if (eventosRecientes.tamanio() == 8) {
            eventosRecientes.eliminar(0);
        }
        eventosRecientes.agregar(evento);
    }

    private void mostrarResultadoCombate(Resultado resultado) {
        salida.println(describirResultado(resultado));
        if (resultado == Resultado.GANAN_ALIADOS) {
            entregarComponentePorVictoria();
        }
    }

    private String describirResultado(Resultado resultado) {
        String descripcion;
        if (resultado == Resultado.GANAN_ALIADOS) {
            descripcion = "¡Victoria! Ganaste la recompensa de oro y un componente.";
        } else if (resultado == Resultado.GANAN_ENEMIGOS) {
            descripcion = "Derrota. La partida terminó.";
        } else {
            descripcion = "Empate. Avanzás al siguiente nivel sin recompensa.";
        }
        return descripcion;
    }

    private void entregarComponentePorVictoria() {
        mostrarComponentes();
        int indice = leerIndice(
                1,
                partida.obtenerConfiguracion().obtenerComponentes().tamanio(),
                "Elegí tu componente de recompensa: ");
        if (indice >= 0) {
            Componente componente =
                    partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
            partida.obtenerEjercitoJugador().agregarObjeto(componente);
            salida.println("Recibiste " + componente.obtenerNombre() + ".");
        }
    }

    private int leerIndice(int minimo, int maximo, String mensaje) {
        int indice = -1;
        boolean valido = false;
        if (maximo < minimo) {
            salida.println("No hay opciones disponibles.");
        }
        while (!valido && !finEntrada && maximo >= minimo) {
            int eleccion = leerNumero(mensaje);
            if (!finEntrada && eleccion >= minimo && eleccion <= maximo) {
                indice = eleccion - 1;
                valido = true;
            } else if (!finEntrada) {
                salida.println("Ingresá un número entre " + minimo + " y " + maximo + ".");
            }
        }
        return indice;
    }

    private int leerCoordenada(int minimo, int maximo, String mensaje) {
        int coordenada = -1;
        boolean valida = false;
        while (!valida && !finEntrada) {
            int eleccion = leerNumero(mensaje);
            if (!finEntrada && eleccion >= minimo && eleccion <= maximo) {
                coordenada = eleccion;
                valida = true;
            } else if (!finEntrada) {
                salida.println("Ingresá una coordenada entre " + minimo + " y " + maximo + ".");
            }
        }
        return coordenada;
    }

    private int leerNumero(String mensaje) {
        int numero = 0;
        boolean leido = false;
        while (!leido && !finEntrada) {
            salida.print(mensaje);
            if (!entrada.hasNextLine()) {
                finEntrada = true;
            } else {
                String linea = entrada.nextLine().trim();
                try {
                    numero = Integer.parseInt(linea);
                    leido = true;
                } catch (NumberFormatException excepcion) {
                    salida.println("Ingresá un número válido.");
                }
            }
        }
        return numero;
    }

    private String leerTexto(String mensaje) {
        String texto = "";
        if (!finEntrada) {
            salida.print(mensaje);
            if (entrada.hasNextLine()) {
                texto = entrada.nextLine().trim();
            } else {
                finEntrada = true;
            }
        }
        return texto;
    }

    private void mostrarFinPartida() {
        if (partida.obtenerEstado() == EstadoPartida.COMPLETADA) {
            salida.println("¡Completaste los diez combates!");
        } else if (partida.obtenerEstado() == EstadoPartida.PERDIDA) {
            salida.println("Partida finalizada. Podés comenzar otra partida.");
        } else if (finEntrada) {
            salida.println("Partida pausada al salir del menú.");
        } else {
            salida.println("Saliste de la partida.");
        }
    }
}
