package org.ayed.interfaz;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaCombate;
import org.ayed.aplicacion.VistaPartida;
import org.ayed.persistencia.ArchivoNoExistenteException;
import org.ayed.persistencia.ArchivoNoGuardadoException;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.ejercito.BancoLlenoException;
import org.ayed.tft.ejercito.LimiteDeUnidadesException;
import org.ayed.tft.ejercito.OroInsuficienteException;
import org.ayed.tft.ejercito.ZonaNoPermitidaException;
import org.ayed.tft.objeto.CombinacionNoEncontradaException;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.CampeonNoEncontradoException;

/**
 * Interfaz de texto para preparar ejércitos y jugar la partida.
 */
public class MenuConsola {
    private static final long DURACION_CICLO_MS_PREDETERMINADA = 1000;
    private static final long DURACION_RESULTADO_MS = 1000;
    private static final int ANCHO_PANEL_TABLERO = 59;
    private static final Path RUTA_PARTIDA = Path.of("partidas", "partida.save");

    private final ServicioPartida servicio;
    private final Scanner entrada;
    private final PrintStream salida;
    private final RenderizadorCombateConsola renderizadorCombate;
    private final RegistroCombateArchivo registroCombate;
    private final long duracionCicloMs;
    private final Path rutaPartida;
    private final List<String> eventosRecientes;
    private int cantidadEventosProcesados;
    private boolean finEntrada;
    private boolean registroCombateDisponible;
    private boolean esperaInterrumpida;
    private String mensajeErrorRegistro;

    public MenuConsola(ServicioPartida servicio) {
        this(servicio, new Scanner(System.in), System.out);
    }

    public MenuConsola(ServicioPartida servicio, Scanner entrada, PrintStream salida) {
        this(servicio, entrada, salida, new RegistroCombateArchivo());
    }

    MenuConsola(
            ServicioPartida servicio,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate) {
        this(
                servicio,
                entrada,
                salida,
                registroCombate,
                obtenerDuracionCicloMs(),
                RUTA_PARTIDA);
    }

    MenuConsola(
            ServicioPartida servicio,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate,
            long duracionCicloMs) {
        this(servicio, entrada, salida, registroCombate, duracionCicloMs, RUTA_PARTIDA);
    }

    MenuConsola(
            ServicioPartida servicio,
            Scanner entrada,
            PrintStream salida,
            RegistroCombateArchivo registroCombate,
            long duracionCicloMs,
            Path rutaPartida) {
        if (servicio == null
                || entrada == null
                || salida == null
                || registroCombate == null
                || rutaPartida == null) {
            throw new IllegalArgumentException();
        }
        if (duracionCicloMs < 0) {
            throw new IllegalArgumentException("La duración del ciclo no puede ser negativa.");
        }
        this.servicio = servicio;
        this.entrada = entrada;
        this.salida = salida;
        this.renderizadorCombate = new RenderizadorCombateConsola(salida);
        this.registroCombate = registroCombate;
        this.duracionCicloMs = duracionCicloMs;
        this.rutaPartida = rutaPartida;
        this.eventosRecientes = new ArrayList<>();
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
            if (servicio.obtenerEstado() == EstadoPartida.PREPARACION) {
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
        EstadoPartida estado = servicio.obtenerEstado();
        boolean finalizada = estado == EstadoPartida.COMPLETADA
                || estado == EstadoPartida.PERDIDA;
        return finalizada;
    }

    private boolean seleccionarComponentesIniciales() {
        boolean continuar = true;
        int componenteActual = 1;
        while (servicio.obtenerComponentesInicialesRestantes() > 0 && continuar) {
            mostrarComponentes();
            VistaPartida vista = servicio.obtenerVistaPartida();
            int indice = leerIndice(
                    1,
                    vista.obtenerComponentes().size(),
                    "Elegí el componente inicial " + componenteActual + ": ");
            if (indice < 0) {
                continuar = false;
            } else {
                VistaPartida.Componente componente = vista.obtenerComponentes().get(indice);
                servicio.elegirComponenteInicial(indice);
                salida.println("Agregaste " + componente.nombre() + ".");
                componenteActual++;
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
        VistaPartida vista = servicio.obtenerVistaPartida();
        String[][] abreviaturas = obtenerAbreviaturasTablero(vista);
        salida.println();
        salida.println("------------------------------------------------------------");
        salida.println("=== PREPARACIÓN | Nivel " + vista.obtenerNivelActual()
                + " | Oro " + vista.obtenerOro() + " ===");
        mostrarTableroYBanco(vista, abreviaturas);
        mostrarPanelesInferiores(vista, abreviaturas);
        salida.println();
        salida.println("1 Comprar  2 Refrescar (" + vista.obtenerCostoRefresco() + " oro)"
                + "  3 Vender  4 Desplegar  5 Replegar");
        salida.println("6 Combinar componentes  7 Equipar objeto  8 Desequipar objeto");
        salida.println("9 Combatir  10 Ver sinergias  11 Guardar partida"
                + "  12 Cargar partida  0 Salir");
    }

    private void mostrarBanco() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        salida.println("Banco:");
        for (int i = 0; i < vista.obtenerBanco().size(); i++) {
            VistaPartida.Campeon campeon = vista.obtenerBanco().get(i).orElse(null);
            String descripcion = campeon == null ? "(vacío)" : describirCampeon(campeon);
            salida.println("  " + (i + 1) + ". " + descripcion);
        }
    }

    private void mostrarPanelesInferiores(VistaPartida vista, String[][] abreviaturas) {
        VectorDinamico<String> lineasIzquierda =
                obtenerLineasCampeonesYTienda(vista, abreviaturas);
        int filaTienda = 0;
        while (filaTienda < lineasIzquierda.tamanio()
                && !"Tienda:".equals(lineasIzquierda.obtener(filaTienda))) {
            filaTienda++;
        }
        for (int i = 0; i < filaTienda; i++) {
            salida.println(lineasIzquierda.obtener(i));
        }

        VectorDinamico<String> lineasDerecha = obtenerLineasInventario(vista);
        int anchoColumnaTienda = ANCHO_PANEL_TABLERO;
        for (int i = filaTienda; i < lineasIzquierda.tamanio(); i++) {
            anchoColumnaTienda = Math.max(
                    anchoColumnaTienda,
                    lineasIzquierda.obtener(i).length() + 8);
        }
        int cantidadLineas = Math.max(
                lineasIzquierda.tamanio() - filaTienda,
                lineasDerecha.tamanio());
        for (int i = 0; i < cantidadLineas; i++) {
            int fila = filaTienda + i;
            String lineaIzquierda = fila < lineasIzquierda.tamanio()
                    ? lineasIzquierda.obtener(fila)
                    : "";
            String lineaDerecha = i < lineasDerecha.tamanio()
                    ? lineasDerecha.obtener(i)
                    : "";
            salida.printf(
                    "%-" + anchoColumnaTienda + "s%s%n",
                    lineaIzquierda,
                    lineaDerecha);
        }
    }

    private VectorDinamico<String> obtenerLineasCampeonesYTienda(
            VistaPartida vista, String[][] abreviaturas) {
        VectorDinamico<String> lineas = new VectorDinamico<>();
        agregarLineasCampeonesDesplegados(vista, abreviaturas, lineas);
        lineas.agregar("");
        lineas.agregar("Tienda:");
        for (int i = 0; i < vista.obtenerOfertas().size(); i++) {
            VistaPartida.Campeon campeon = vista.obtenerOfertas().get(i).orElse(null);
            if (campeon == null) {
                lineas.agregar("  " + (i + 1) + ". (vacía)");
            } else {
                lineas.agregar(describirOfertaTienda(i, campeon));
            }
        }
        return lineas;
    }

    private String describirOfertaTienda(int indice, VistaPartida.Campeon campeon) {
        String estrellaGuardiana = "-".equals(campeon.estrellaGuardiana())
                ? "sin estrella guardiana"
                : campeon.estrellaGuardiana();
        String tipo = "-".equals(campeon.tipo()) ? "sin tipo" : campeon.tipo();
        String descripcion = "  " + (indice + 1) + ". " + campeon.nombre()
                + " [estrella guardiana: " + estrellaGuardiana
                + ", tipo: " + tipo
                + ", " + campeon.rareza()
                + ", " + campeon.costo() + " oro]";
        return descripcion;
    }

    private void agregarLineasCampeonesDesplegados(
            VistaPartida vista, String[][] abreviaturas, VectorDinamico<String> lineas) {
        lineas.agregar("Campeones desplegados:");
        String campeonPendiente = null;
        int cantidadCampeones = 0;
        for (int fila = vista.obtenerPrimeraFilaAliada();
                fila < vista.obtenerCantidadFilas();
                fila++) {
            for (int columna = 0;
                    columna < vista.obtenerCantidadColumnas();
                    columna++) {
                VistaPartida.Campeon campeon =
                        vista.obtenerCampeonEnTablero(fila, columna).orElse(null);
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

    private String describirCampeonDesplegado(
            VistaPartida.Campeon campeon, String abreviatura) {
        String descripcion = campeon.nombre()
                + " [" + abreviatura + "]"
                + " (" + campeon.estrellas()
                + (campeon.estrellas() == 1 ? " estrella" : " estrellas");
        if (campeon.objetos().isEmpty()) {
            descripcion += "; sin objeto)";
        } else {
            descripcion += "; objetos: ";
            for (int i = 0; i < campeon.objetos().size(); i++) {
                if (i > 0) {
                    descripcion += ", ";
                }
                descripcion += campeon.objetos().get(i);
            }
            descripcion += ")";
        }
        return descripcion;
    }

    private VectorDinamico<String> obtenerLineasInventario(VistaPartida vista) {
        VectorDinamico<String> lineas = new VectorDinamico<>();
        lineas.agregar("Inventario:");
        if (vista.obtenerInventario().isEmpty()) {
            lineas.agregar("  (vacío)");
        } else {
            for (int i = 0; i < vista.obtenerInventario().size(); i++) {
                lineas.agregar("  " + (i + 1) + ". "
                        + vista.obtenerInventario().get(i));
            }
        }
        return lineas;
    }

    private void mostrarTableroYBanco(VistaPartida vista, String[][] abreviaturas) {
        salida.printf("%-" + ANCHO_PANEL_TABLERO + "s%s%n", "Tablero aliado:", "Banco:");
        salida.printf(
                "%-" + ANCHO_PANEL_TABLERO + "s%s%n",
                describirColumnasTablero(vista.obtenerCantidadColumnas()),
                "Posición / campeón");
        int cantidadFilas = Math.max(
                vista.obtenerCantidadFilas(),
                vista.obtenerBanco().size());
        for (int fila = 0; fila < cantidadFilas; fila++) {
            String descripcionTablero = fila < vista.obtenerCantidadFilas()
                    ? describirFilaTablero(vista, fila, abreviaturas)
                    : "";
            String descripcionBanco = "";
            if (fila < vista.obtenerBanco().size()) {
                VistaPartida.Campeon campeon = vista.obtenerBanco().get(fila).orElse(null);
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
            VistaPartida vista, int fila, String[][] abreviaturas) {
        StringBuilder descripcion = new StringBuilder(
                String.format(Locale.ROOT, "%2d ", fila));
        for (int columna = 0; columna < vista.obtenerCantidadColumnas(); columna++) {
            VistaPartida.Campeon campeon =
                    vista.obtenerCampeonEnTablero(fila, columna).orElse(null);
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

    private String[][] obtenerAbreviaturasTablero(VistaPartida vista) {
        String[][] abreviaturas =
                new String[vista.obtenerCantidadFilas()][vista.obtenerCantidadColumnas()];
        GeneradorAbreviaturas generador = new GeneradorAbreviaturas();
        for (int fila = 0; fila < vista.obtenerCantidadFilas(); fila++) {
            for (int columna = 0;
                    columna < vista.obtenerCantidadColumnas();
                    columna++) {
                VistaPartida.Campeon campeon =
                        vista.obtenerCampeonEnTablero(fila, columna).orElse(null);
                if (campeon != null) {
                    abreviaturas[fila][columna] = generador.generar(
                            campeon.nombre(), campeon.abreviatura());
                }
            }
        }
        return abreviaturas;
    }

    private void mostrarTableroCombate() {
        VistaCombate vista = servicio.obtenerVistaCombate();
        renderizadorCombate.renderizar(vista, this.eventosRecientes);
    }

    private String describirCampeon(VistaPartida.Campeon campeon) {
        String descripcion = campeon.nombre()
                + " (" + campeon.rareza()
                + ", " + campeon.estrellas() + " estrella(s)"
                + ", " + campeon.vidaActual() + " PV)";
        for (String objeto : campeon.objetos()) {
            descripcion += " [" + objeto + "]";
        }
        return descripcion;
    }

    private void mostrarInventario() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        VectorDinamico<String> lineas = obtenerLineasInventario(vista);
        for (int i = 0; i < lineas.tamanio(); i++) {
            salida.println(lineas.obtener(i));
        }
    }

    private void mostrarComponentes() {
        List<VistaPartida.Componente> componentes =
                servicio.obtenerVistaPartida().obtenerComponentes();
        salida.println("Componentes disponibles:");
        for (int i = 0; i < componentes.size(); i++) {
            VistaPartida.Componente componente = componentes.get(i);
            salida.println("  " + (i + 1) + ". " + componente.nombre()
                    + " (" + (componente.bonificacion() >= 0 ? "+" : "")
                    + componente.bonificacion() + " "
                    + componente.estadistica() + ")");
        }
    }

    private void comprarCampeon() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        int indice = leerIndice(1, vista.obtenerOfertas().size(), "Oferta a comprar: ");
        if (indice >= 0) {
            try {
                servicio.comprar(indice);
                salida.println("Compra realizada.");
            } catch (PosicionInvalidaException | OfertaVaciaException
                    | OroInsuficienteException | BancoLlenoException excepcion) {
                salida.println("No se pudo comprar: " + excepcion.getMessage());
            }
        }
    }

    private void refrescarTienda() {
        try {
            servicio.refrescarTienda();
            salida.println("Tienda refrescada.");
        } catch (OroInsuficienteException excepcion) {
            salida.println("No alcanza el oro para refrescar la tienda.");
        }
    }

    private void venderCampeon() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        mostrarBanco();
        int indice = leerIndice(1, vista.obtenerBanco().size(), "Campeón a vender: ");
        if (indice >= 0) {
            try {
                servicio.venderDelBanco(indice);
                salida.println("Campeón vendido; recuperaste oro y objetos.");
            } catch (PosicionInvalidaException excepcion) {
                salida.println("No se pudo vender: " + excepcion.getMessage());
            }
        }
    }

    private void desplegarCampeon() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        mostrarBanco();
        int indice = leerIndice(1, vista.obtenerBanco().size(), "Campeón del banco: ");
        if (indice >= 0) {
            int fila = leerCoordenada(
                    vista.obtenerPrimeraFilaAliada(),
                    vista.obtenerCantidadFilas() - 1,
                    "Fila aliada: ");
            int columna = leerCoordenada(
                    0, vista.obtenerCantidadColumnas() - 1, "Columna: ");
            if (fila >= 0 && columna >= 0) {
                try {
                    servicio.desplegar(indice, fila, columna);
                    salida.println("Campeón desplegado.");
                } catch (PosicionInvalidaException | ZonaNoPermitidaException
                        | EspacioOcupadoException | LimiteDeUnidadesException excepcion) {
                    salida.println("No se pudo desplegar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void replegarCampeon() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        int fila = leerCoordenada(
                vista.obtenerPrimeraFilaAliada(),
                vista.obtenerCantidadFilas() - 1,
                "Fila del campeón: ");
        int columna = leerCoordenada(
                0, vista.obtenerCantidadColumnas() - 1, "Columna: ");
        if (fila >= 0 && columna >= 0) {
            try {
                servicio.replegar(fila, columna);
                salida.println("Campeón replegado.");
            } catch (PosicionInvalidaException | ZonaNoPermitidaException
                    | BancoLlenoException excepcion) {
                salida.println("No se pudo replegar: " + excepcion.getMessage());
            }
        }
    }

    private void combinarComponentes() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        mostrarInventario();
        if (vista.obtenerInventario().size() < 2) {
            salida.println("Necesitás dos componentes en el inventario.");
        } else {
            int primero = leerIndice(
                    1, vista.obtenerInventario().size(), "Primer componente: ");
            int segundo = leerIndice(
                    1, vista.obtenerInventario().size(), "Segundo componente: ");
            if (primero >= 0 && segundo >= 0) {
                try {
                    servicio.combinarObjetos(primero, segundo);
                    salida.println("Componentes combinados.");
                } catch (PosicionInvalidaException | IllegalArgumentException
                        | CombinacionNoEncontradaException excepcion) {
                    salida.println("No se pudieron combinar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void equiparObjeto() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        mostrarInventario();
        if (vista.obtenerInventario().isEmpty()) {
            salida.println("El inventario está vacío.");
        } else {
            int indiceObjeto = leerIndice(
                    1, vista.obtenerInventario().size(), "Objeto a equipar: ");
            int fila = leerCoordenada(
                    vista.obtenerPrimeraFilaAliada(),
                    vista.obtenerCantidadFilas() - 1,
                    "Fila del campeón: ");
            int columna = leerCoordenada(
                    0, vista.obtenerCantidadColumnas() - 1, "Columna: ");
            if (indiceObjeto >= 0 && fila >= 0 && columna >= 0) {
                try {
                    servicio.equiparObjeto(indiceObjeto, fila, columna);
                    salida.println("Objeto equipado.");
                } catch (PosicionInvalidaException | ZonaNoPermitidaException
                        | ObjetosLlenosException excepcion) {
                    salida.println("No se pudo equipar: " + excepcion.getMessage());
                }
            }
        }
    }

    private void desequiparObjeto() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        int fila = leerCoordenada(
                vista.obtenerPrimeraFilaAliada(),
                vista.obtenerCantidadFilas() - 1,
                "Fila del campeón: ");
        int columna = leerCoordenada(
                0, vista.obtenerCantidadColumnas() - 1, "Columna: ");
        if (fila >= 0 && columna >= 0) {
            VistaPartida.Campeon campeon =
                    vista.obtenerCampeonEnTablero(fila, columna).orElse(null);
            if (campeon == null) {
                salida.println("No hay un campeón en esa casilla.");
            } else if (campeon.objetos().isEmpty()) {
                salida.println("El campeón no tiene objetos equipados.");
            } else {
                mostrarObjetosEquipados(campeon);
                int indiceObjeto = leerIndice(
                        1, campeon.objetos().size(), "Objeto a desequipar: ");
                if (indiceObjeto >= 0) {
                    try {
                        servicio.desequiparObjeto(fila, columna, indiceObjeto);
                        salida.println("Objeto devuelto al inventario.");
                    } catch (PosicionInvalidaException | ZonaNoPermitidaException excepcion) {
                        salida.println("No se pudo desequipar: " + excepcion.getMessage());
                    }
                }
            }
        }
    }

    private void mostrarObjetosEquipados(VistaPartida.Campeon campeon) {
        salida.println("Objetos equipados:");
        for (int i = 0; i < campeon.objetos().size(); i++) {
            salida.println("  " + (i + 1) + ". " + campeon.objetos().get(i));
        }
    }

    private void mostrarSinergiasAliadas() {
        List<VistaPartida.Sinergia> activas =
                servicio.obtenerVistaPartida().obtenerSinergiasAliadas();
        salida.println("Sinergias aliadas:");
        if (activas.isEmpty()) {
            salida.println("  Ninguna activa.");
        } else {
            for (VistaPartida.Sinergia sinergia : activas) {
                salida.println("  " + sinergia.nombre() + ": "
                        + sinergia.cantidadCampeones() + " campeón(es), nivel "
                        + sinergia.nivel() + ", +"
                        + sinergia.bonificacion() + " "
                        + sinergia.estadistica());
            }
        }
    }

    private void guardarPartida() {
        try {
            Path directorio = this.rutaPartida.getParent();
            if (directorio != null) {
                Files.createDirectories(directorio);
            }
            servicio.guardarPartida(this.rutaPartida.toString());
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
                servicio.cargarPartida(this.rutaPartida.toString());
                this.cantidadEventosProcesados = 0;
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
            servicio.iniciarCombate();
            renderizadorCombate.iniciarCombate();
            this.eventosRecientes.clear();
            this.cantidadEventosProcesados = 0;
            if (this.mensajeErrorRegistro != null) {
                agregarEventoReciente(this.mensajeErrorRegistro);
            }
            int nivel = servicio.obtenerVistaPartida().obtenerNivelActual();
            registrarInicioCombate(nivel);
            agregarEventoReciente("Comienza el combate " + nivel + ".");
            agregarEventosDeCombate();
            mostrarTableroCombate();
            renderizadorCombate.separarCiclos();
            boolean estadoFinalMostrado = false;
            while (servicio.obtenerEstado() == EstadoPartida.COMBATE) {
                servicio.avanzarCiclo();
                boolean huboEventos = agregarEventosDeCombate();
                if (huboEventos) {
                    mostrarTableroCombate();
                    renderizadorCombate.separarCiclos();
                    boolean combateFinalizado =
                            servicio.obtenerEstado() != EstadoPartida.COMBATE;
                    esperarDuracionCiclo(combateFinalizado);
                    if (combateFinalizado) {
                        estadoFinalMostrado = true;
                    }
                }
            }
            boolean huboEventosFinales = agregarEventosDeCombate();
            if (huboEventosFinales) {
                mostrarTableroCombate();
                esperarDuracionCiclo(true);
                estadoFinalMostrado = true;
            }
            Resultado resultado = servicio.obtenerResultadoUltimoCombate();
            if (!estadoFinalMostrado) {
                mostrarTableroCombate();
            }
            salida.println();
            if (resultado == Resultado.GANAN_ALIADOS) {
                entregarComponentePorVictoria();
            }
        } catch (IllegalArgumentException | IllegalStateException excepcion) {
            salida.println("No se pudo iniciar el combate: " + excepcion.getMessage());
        }
    }

    private boolean agregarEventosDeCombate() {
        VectorDinamico<EventoCombate> nuevosEventos =
                servicio.obtenerEventosCombateDesde(this.cantidadEventosProcesados);
        for (int i = 0; i < nuevosEventos.tamanio(); i++) {
            agregarEventoReciente(FormateadorEventos.formatear(nuevosEventos.obtener(i)));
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
        if (this.eventosRecientes.size() == 8) {
            this.eventosRecientes.remove(0);
        }
        this.eventosRecientes.add(evento);
    }

    private void entregarComponentePorVictoria() {
        if (servicio.hayRecompensaPendiente()) {
            mostrarComponentes();
            List<VistaPartida.Componente> componentes =
                    servicio.obtenerVistaPartida().obtenerComponentes();
            int indice = leerIndice(
                    1,
                    componentes.size(),
                    "Elegí tu componente de recompensa: ");
            if (indice >= 0) {
                VistaPartida.Componente componente = componentes.get(indice);
                servicio.reclamarRecompensaDeVictoria(indice);
                salida.println("Recibiste " + componente.nombre() + ".");
            }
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

    private void mostrarFinPartida() {
        VistaPartida vista = servicio.obtenerVistaPartida();
        if (vista.obtenerEstado() == EstadoPartida.COMPLETADA) {
            salida.println("¡Completaste los " + vista.obtenerMaximoCombates() + " combates!");
        } else if (vista.obtenerEstado() == EstadoPartida.PERDIDA) {
            salida.println("Partida finalizada. Podés comenzar otra partida.");
        } else if (finEntrada) {
            salida.println("Partida pausada al salir del menú.");
        } else {
            salida.println("Saliste de la partida.");
        }
    }
}
