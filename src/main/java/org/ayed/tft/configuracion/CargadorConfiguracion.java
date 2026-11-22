package org.ayed.tft.configuracion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.habilidad.ConfiguracionHabilidad;
import org.ayed.tft.habilidad.FabricaHabilidades;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.sinergia.CategoriaSinergia;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.sinergia.SinergiaConfigurada;
import org.ayed.tft.tienda.Catalogo;

/**
 * Lee los archivos de configuración del juego desde los recursos de la aplicación.
 */
public class CargadorConfiguracion {
    private static final String ENCABEZADO_CAMPEONES =
            "nombre;abreviatura;rareza;vida;danio;rango;cadencia;manaMaximo;manaPorAtaque";
    private static final String ENCABEZADO_COMPONENTES = "nombre;estadistica;bonificacion";
    private static final String ENCABEZADO_COMBINACIONES =
            "componente1;componente2;objetoResultante";
    private static final String ENCABEZADO_SINERGIAS =
            "id;nombre;categoria;estadistica;cantidadMinima;bonificacion;ventajaContra";
    private static final String ENCABEZADO_ASIGNACIONES =
            "campeon;estrellaGuardiana;tipo;habilidad";
    private static final String ENCABEZADO_HABILIDADES =
            "habilidad;rareza;parametro1;parametro2";
    private static final String ENCABEZADO_EJERCITOS_ENEMIGOS =
            "combate;campeon;fila;columna;estrellas";

    private final String prefijoRecursos;

    /**
     * Crea un cargador para los recursos ubicados en {@code config/}.
     */
    public CargadorConfiguracion() {
        this("config/");
    }

    /**
     * Crea un cargador con un directorio relativo a la raíz del classpath.
     *
     * @param directorio Directorio de configuración.
     * @throws IllegalArgumentException si el directorio es nulo o vacío.
     */
    public CargadorConfiguracion(String directorio) {
        if (directorio == null || directorio.trim().isEmpty()) {
            throw new IllegalArgumentException();
        }
        String normalizado = directorio.trim();
        if (!normalizado.endsWith("/")) {
            normalizado += "/";
        }
        this.prefijoRecursos = normalizado;
    }

    /**
     * Lee y valida todos los archivos de configuración del juego.
     *
     * @return los datos de juego cargados.
     * @throws IOException si no se puede leer algún recurso.
     * @throws IllegalArgumentException si algún archivo tiene datos inválidos o
     *                                  referencias faltantes.
     */
    public ConfiguracionJuego cargar() throws IOException {
        VectorDinamico<FilaCsv> filasCampeones =
                leerFilas("campeones.csv", ENCABEZADO_CAMPEONES, 9);
        VectorDinamico<FilaCsv> filasComponentes =
                leerFilas("componentes.csv", ENCABEZADO_COMPONENTES, 3);
        VectorDinamico<FilaCsv> filasCombinaciones =
                leerFilas("combinaciones.csv", ENCABEZADO_COMBINACIONES, 3);
        VectorDinamico<FilaCsv> filasSinergias =
                leerFilas("sinergias.csv", ENCABEZADO_SINERGIAS, 7);
        VectorDinamico<FilaCsv> filasAsignaciones =
                leerFilas("asignaciones_campeones.csv", ENCABEZADO_ASIGNACIONES, 4);
        VectorDinamico<FilaCsv> filasHabilidades =
                leerFilas("parametros_habilidades.csv", ENCABEZADO_HABILIDADES, 4);
        VectorDinamico<FilaCsv> filasEjercitos =
                leerFilas("ejercitos_enemigos.csv", ENCABEZADO_EJERCITOS_ENEMIGOS, 5);
        if (filasCampeones.tamanio() == 0) {
            throw error("campeones.csv", 1, "el catálogo no puede estar vacío");
        }

        VectorDinamico<Componente> componentes = cargarComponentes(filasComponentes);
        if (componentes.tamanio() != 5) {
            throw error("componentes.csv", 1, "deben definirse exactamente cinco componentes");
        }
        Combinador combinador = cargarCombinaciones(filasCombinaciones, componentes);
        validarCombinacionesCompletas(componentes, filasCombinaciones);
        VectorDinamico<SinergiaConfigurada> sinergias = cargarSinergias(filasSinergias);
        validarVentajas(sinergias);
        VectorDinamico<AsignacionCampeon> asignaciones = cargarAsignaciones(filasAsignaciones);
        VectorDinamico<ConfiguracionHabilidad> parametros =
                cargarParametrosHabilidades(filasHabilidades);
        FabricaHabilidades fabrica;
        try {
            fabrica = new FabricaHabilidades(parametros);
        } catch (IllegalArgumentException excepcion) {
            throw error(
                    "parametros_habilidades.csv",
                    1,
                    "configuración de parámetros inválida: " + excepcion.getMessage());
        }
        Catalogo catalogo = cargarCatalogo(filasCampeones, asignaciones, sinergias, fabrica);
        validarAsignacionesUsadas(asignaciones, catalogo);
        VectorDinamico<DespliegueEnemigo> desplieguesEnemigos =
                cargarDesplieguesEnemigos(filasEjercitos, catalogo);

        VectorDinamico<Sinergia> sinergiasJuego = new VectorDinamico<>();
        for (int i = 0; i < sinergias.tamanio(); i++) {
            sinergiasJuego.agregar(sinergias.obtener(i));
        }
        ConfiguracionJuego configuracion =
                new ConfiguracionJuego(
                        catalogo,
                        componentes,
                        combinador,
                        sinergiasJuego,
                        desplieguesEnemigos);
        return configuracion;
    }

    private VectorDinamico<DespliegueEnemigo> cargarDesplieguesEnemigos(
            VectorDinamico<FilaCsv> filas,
            Catalogo catalogo) {
        VectorDinamico<DespliegueEnemigo> despliegues = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaCsv fila = filas.obtener(i);
            int combate = parsearEntero(fila.columnas[0], "ejercitos_enemigos.csv", fila.numeroLinea);
            String nombreCampeon = exigirTexto(
                    fila.columnas[1], "ejercitos_enemigos.csv", fila.numeroLinea);
            int filaTablero = parsearEntero(
                    fila.columnas[2], "ejercitos_enemigos.csv", fila.numeroLinea);
            int columnaTablero = parsearEntero(
                    fila.columnas[3], "ejercitos_enemigos.csv", fila.numeroLinea);
            int estrellas = parsearEntero(
                    fila.columnas[4], "ejercitos_enemigos.csv", fila.numeroLinea);

            if (!existeCampeon(catalogo, nombreCampeon)) {
                throw error(
                        "ejercitos_enemigos.csv",
                        fila.numeroLinea,
                        "campeón inexistente: " + nombreCampeon);
            }
            if (combate < 1 || filaTablero < 0 || columnaTablero < 0
                    || estrellas < 1 || estrellas > 3) {
                throw error(
                        "ejercitos_enemigos.csv",
                        fila.numeroLinea,
                        "combate, posición o estrellas fuera de rango");
            }
            validarPosicionEnemigaDisponible(
                    despliegues, filaTablero, columnaTablero, fila.numeroLinea);
            validarNivelDisponible(despliegues, combate, fila.numeroLinea);
            despliegues.agregar(new DespliegueEnemigo(
                    combate, nombreCampeon, filaTablero, columnaTablero, estrellas));
        }
        validarNivelesEnemigosContiguos(despliegues);
        return despliegues;
    }

    private boolean existeCampeon(Catalogo catalogo, String nombre) {
        boolean existe = false;
        for (int i = 0; i < catalogo.obtenerCantidad(); i++) {
            if (catalogo.obtenerPorIndice(i).obtenerNombre().equals(nombre)) {
                existe = true;
            }
        }
        return existe;
    }

    private void validarPosicionEnemigaDisponible(
            VectorDinamico<DespliegueEnemigo> despliegues,
            int fila,
            int columna,
            int numeroLinea) {
        for (int i = 0; i < despliegues.tamanio(); i++) {
            DespliegueEnemigo despliegue = despliegues.obtener(i);
            if (despliegue.obtenerFila() == fila
                    && despliegue.obtenerColumna() == columna) {
                throw error(
                        "ejercitos_enemigos.csv",
                        numeroLinea,
                        "dos campeones enemigos no pueden compartir posición");
            }
        }
    }

    private void validarNivelDisponible(
            VectorDinamico<DespliegueEnemigo> despliegues,
            int combate,
            int numeroLinea) {
        for (int i = 0; i < despliegues.tamanio(); i++) {
            if (despliegues.obtener(i).obtenerCombate() == combate) {
                throw error(
                        "ejercitos_enemigos.csv",
                        numeroLinea,
                        "debe incorporarse exactamente un campeón por combate");
            }
        }
    }

    private void validarNivelesEnemigosContiguos(
            VectorDinamico<DespliegueEnemigo> despliegues) {
        int nivelMaximo = 0;
        for (int i = 0; i < despliegues.tamanio(); i++) {
            if (despliegues.obtener(i).obtenerCombate() > nivelMaximo) {
                nivelMaximo = despliegues.obtener(i).obtenerCombate();
            }
        }
        if (nivelMaximo == 0) {
            throw error("ejercitos_enemigos.csv", 1, "debe configurarse al menos un campeón");
        }
        for (int nivel = 1; nivel <= nivelMaximo; nivel++) {
            boolean existeNivel = false;
            for (int i = 0; i < despliegues.tamanio(); i++) {
                if (despliegues.obtener(i).obtenerCombate() == nivel) {
                    existeNivel = true;
                }
            }
            if (!existeNivel) {
                throw error(
                        "ejercitos_enemigos.csv",
                        1,
                        "falta un campeón para el combate " + nivel);
            }
        }
    }

    private VectorDinamico<FilaCsv> leerFilas(
            String nombreArchivo,
            String encabezadoEsperado,
            int cantidadColumnas) throws IOException {
        String ruta = this.prefijoRecursos + nombreArchivo;
        InputStream recurso = CargadorConfiguracion.class.getClassLoader()
                .getResourceAsStream(ruta);
        if (recurso == null) {
            throw new IOException("No se encontró el recurso de configuración: " + ruta);
        }

        VectorDinamico<FilaCsv> filas = new VectorDinamico<>();
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(recurso, StandardCharsets.UTF_8))) {
            String encabezado = lector.readLine();
            if (!encabezadoEsperado.equals(encabezado)) {
                throw error(nombreArchivo, 1, "encabezado inválido");
            }

            String linea;
            int numeroLinea = 1;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (!linea.trim().isEmpty()) {
                    String[] columnas = linea.split(";", -1);
                    if (columnas.length != cantidadColumnas) {
                        throw error(nombreArchivo, numeroLinea, "cantidad de columnas inválida");
                    }
                    for (int i = 0; i < columnas.length; i++) {
                        columnas[i] = columnas[i].trim();
                    }
                    filas.agregar(new FilaCsv(columnas, numeroLinea));
                }
            }
        }
        return filas;
    }

    private VectorDinamico<Componente> cargarComponentes(VectorDinamico<FilaCsv> filas) {
        VectorDinamico<Componente> componentes = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaCsv fila = filas.obtener(i);
            String nombre = exigirTexto(fila.columnas[0], "componentes.csv", fila.numeroLinea);
            if (buscarComponente(componentes, nombre) != null) {
                throw error("componentes.csv", fila.numeroLinea, "nombre de componente duplicado");
            }

            Estadistica estadistica = parsearEstadistica(
                    fila.columnas[1], "componentes.csv", fila.numeroLinea);
            int bonificacion = parsearEntero(
                    fila.columnas[2], "componentes.csv", fila.numeroLinea);
            componentes.agregar(new Componente(nombre, estadistica, bonificacion));
        }
        return componentes;
    }

    private Combinador cargarCombinaciones(
            VectorDinamico<FilaCsv> filas,
            VectorDinamico<Componente> componentes) {
        Combinador combinador = new Combinador();
        VectorDinamico<String> claves = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaCsv fila = filas.obtener(i);
            Componente primero = buscarComponente(componentes, fila.columnas[0]);
            Componente segundo = buscarComponente(componentes, fila.columnas[1]);
            String nombreObjeto = exigirTexto(
                    fila.columnas[2], "combinaciones.csv", fila.numeroLinea);
            if (primero == null || segundo == null) {
                throw error(
                        "combinaciones.csv",
                        fila.numeroLinea,
                        "la combinación referencia un componente inexistente");
            }
            String clave = generarClave(primero.obtenerNombre(), segundo.obtenerNombre());
            if (contiene(claves, clave)) {
                throw error("combinaciones.csv", fila.numeroLinea, "par de componentes duplicado");
            }
            claves.agregar(clave);
            combinador.agregar(primero, segundo, nombreObjeto);
        }
        return combinador;
    }

    private void validarCombinacionesCompletas(
            VectorDinamico<Componente> componentes,
            VectorDinamico<FilaCsv> filas) {
        int cantidadEsperada = componentes.tamanio() * (componentes.tamanio() + 1) / 2;
        if (filas.tamanio() != cantidadEsperada) {
            throw error(
                    "combinaciones.csv",
                    1,
                    "debe existir una combinación para cada par no ordenado de componentes");
        }
    }

    private VectorDinamico<SinergiaConfigurada> cargarSinergias(VectorDinamico<FilaCsv> filas) {
        VectorDinamico<FilaSinergia> filasParseadas = parsearFilasSinergia(filas);
        VectorDinamico<SinergiaConfigurada> sinergias = agruparSinergias(filasParseadas);
        return sinergias;
    }

    private VectorDinamico<FilaSinergia> parsearFilasSinergia(VectorDinamico<FilaCsv> filas) {
        VectorDinamico<FilaSinergia> filasParseadas = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            filasParseadas.agregar(parsearFilaSinergia(filas.obtener(i)));
        }
        return filasParseadas;
    }

    private FilaSinergia parsearFilaSinergia(FilaCsv fila) {
        String identificador = exigirTexto(
                fila.columnas[0], "sinergias.csv", fila.numeroLinea);
        String nombre = exigirTexto(fila.columnas[1], "sinergias.csv", fila.numeroLinea);
        CategoriaSinergia categoria = parsearCategoria(
                fila.columnas[2], "sinergias.csv", fila.numeroLinea);
        Estadistica estadistica = parsearEstadistica(
                fila.columnas[3], "sinergias.csv", fila.numeroLinea);
        int cantidadMinima = parsearEntero(
                fila.columnas[4], "sinergias.csv", fila.numeroLinea);
        int bonificacion = parsearEntero(
                fila.columnas[5], "sinergias.csv", fila.numeroLinea);
        FilaSinergia filaSinergia = new FilaSinergia(
                identificador,
                nombre,
                categoria,
                estadistica,
                cantidadMinima,
                bonificacion,
                fila.columnas[6],
                fila.numeroLinea);
        return filaSinergia;
    }

    private VectorDinamico<SinergiaConfigurada> agruparSinergias(
            VectorDinamico<FilaSinergia> filasParseadas) {
        VectorDinamico<SinergiaConfigurada> sinergias = new VectorDinamico<>();
        VectorDinamico<String> identificadoresProcesados = new VectorDinamico<>();
        for (int i = 0; i < filasParseadas.tamanio(); i++) {
            FilaSinergia primera = filasParseadas.obtener(i);
            if (!contiene(identificadoresProcesados, primera.identificador)) {
                sinergias.agregar(crearSinergia(primera, filasParseadas));
                identificadoresProcesados.agregar(primera.identificador);
            }
        }
        return sinergias;
    }

    private SinergiaConfigurada crearSinergia(
            FilaSinergia primera,
            VectorDinamico<FilaSinergia> filas) {
        int cantidadFilas = contarFilas(filas, primera.identificador);
        int[] cantidadesMinimas = new int[cantidadFilas];
        int[] bonificaciones = new int[cantidadFilas];
        int posicion = 0;
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaSinergia fila = filas.obtener(i);
            if (fila.identificador.equals(primera.identificador)) {
                validarConsistencia(primera, fila);
                cantidadesMinimas[posicion] = fila.cantidadMinima;
                bonificaciones[posicion] = fila.bonificacion;
                posicion++;
            }
        }

        SinergiaConfigurada sinergia;
        try {
            sinergia = new SinergiaConfigurada(
                    primera.identificador,
                    primera.nombre,
                    primera.categoria,
                    primera.estadistica,
                    cantidadesMinimas,
                    bonificaciones,
                    primera.ventajaContra);
        } catch (IllegalArgumentException excepcion) {
            throw error("sinergias.csv", primera.numeroLinea, "definición de sinergia inválida");
        }
        return sinergia;
    }

    private void validarConsistencia(FilaSinergia primera, FilaSinergia otra) {
        if (!primera.nombre.equals(otra.nombre)
                || primera.categoria != otra.categoria
                || primera.estadistica != otra.estadistica
                || !primera.ventajaContra.equals(otra.ventajaContra)) {
            throw error("sinergias.csv", otra.numeroLinea, "datos inconsistentes para el mismo id");
        }
    }

    private int contarFilas(VectorDinamico<FilaSinergia> filas, String identificador) {
        int cantidad = 0;
        for (int i = 0; i < filas.tamanio(); i++) {
            if (filas.obtener(i).identificador.equals(identificador)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private VectorDinamico<AsignacionCampeon> cargarAsignaciones(VectorDinamico<FilaCsv> filas) {
        VectorDinamico<AsignacionCampeon> asignaciones = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaCsv fila = filas.obtener(i);
            String campeon = exigirTexto(
                    fila.columnas[0], "asignaciones_campeones.csv", fila.numeroLinea);
            for (int j = 0; j < asignaciones.tamanio(); j++) {
                if (asignaciones.obtener(j).campeon.equals(campeon)) {
                    throw error(
                            "asignaciones_campeones.csv",
                            fila.numeroLinea,
                            "asignación duplicada para el campeón " + campeon);
                }
            }
            String estrella = exigirTexto(
                    fila.columnas[1], "asignaciones_campeones.csv", fila.numeroLinea);
            String tipo = exigirTexto(
                    fila.columnas[2], "asignaciones_campeones.csv", fila.numeroLinea);
            String habilidad = exigirTexto(
                    fila.columnas[3], "asignaciones_campeones.csv", fila.numeroLinea);
            asignaciones.agregar(new AsignacionCampeon(
                    campeon, estrella, tipo, habilidad, fila.numeroLinea));
        }
        return asignaciones;
    }

    private VectorDinamico<ConfiguracionHabilidad> cargarParametrosHabilidades(
            VectorDinamico<FilaCsv> filas) {
        VectorDinamico<ConfiguracionHabilidad> configuraciones = new VectorDinamico<>();
        for (int i = 0; i < filas.tamanio(); i++) {
            FilaCsv fila = filas.obtener(i);
            String identificador = exigirTexto(
                    fila.columnas[0], "parametros_habilidades.csv", fila.numeroLinea);
            Rareza rareza = parsearRareza(
                    fila.columnas[1], "parametros_habilidades.csv", fila.numeroLinea);
            int parametro1 = parsearParametroOpcional(
                    fila.columnas[2], "parametros_habilidades.csv", fila.numeroLinea);
            int parametro2 = parsearParametroOpcional(
                    fila.columnas[3], "parametros_habilidades.csv", fila.numeroLinea);
            try {
                configuraciones.agregar(new ConfiguracionHabilidad(
                        identificador, rareza, parametro1, parametro2));
            } catch (IllegalArgumentException excepcion) {
                throw error(
                        "parametros_habilidades.csv",
                        fila.numeroLinea,
                        "parámetros inválidos");
            }
        }
        return configuraciones;
    }

    private Catalogo cargarCatalogo(
            VectorDinamico<FilaCsv> filasCampeones,
            VectorDinamico<AsignacionCampeon> asignaciones,
            VectorDinamico<SinergiaConfigurada> sinergias,
            FabricaHabilidades fabrica) {
        Catalogo catalogo = new Catalogo();
        VectorDinamico<String> nombres = new VectorDinamico<>();
        VectorDinamico<String> abreviaturas = new VectorDinamico<>();
        for (int i = 0; i < filasCampeones.tamanio(); i++) {
            FilaCsv fila = filasCampeones.obtener(i);
            String nombre = exigirTexto(fila.columnas[0], "campeones.csv", fila.numeroLinea);
            String abreviatura = exigirAbreviatura(
                    fila.columnas[1], "campeones.csv", fila.numeroLinea);
            if (contiene(nombres, nombre)) {
                throw error("campeones.csv", fila.numeroLinea, "nombre de campeón duplicado");
            }
            nombres.agregar(nombre);
            if (contiene(abreviaturas, abreviatura)) {
                throw error(
                        "campeones.csv",
                        fila.numeroLinea,
                        "abreviatura duplicada: " + abreviatura);
            }
            abreviaturas.agregar(abreviatura);

            Rareza rareza = parsearRareza(fila.columnas[2], "campeones.csv", fila.numeroLinea);
            int vida = parsearEntero(fila.columnas[3], "campeones.csv", fila.numeroLinea);
            int danio = parsearEntero(fila.columnas[4], "campeones.csv", fila.numeroLinea);
            int rango = parsearEntero(fila.columnas[5], "campeones.csv", fila.numeroLinea);
            int cadencia = parsearEntero(fila.columnas[6], "campeones.csv", fila.numeroLinea);
            int manaMaximo = parsearEntero(fila.columnas[7], "campeones.csv", fila.numeroLinea);
            int manaPorAtaque = parsearEntero(fila.columnas[8], "campeones.csv", fila.numeroLinea);
            Estadisticas estadisticas;
            try {
                estadisticas = new Estadisticas(
                        vida, danio, rango, cadencia, manaMaximo, manaPorAtaque);
            } catch (IllegalArgumentException excepcion) {
                throw error("campeones.csv", fila.numeroLinea, "estadísticas inválidas");
            }

            AsignacionCampeon asignacion = buscarAsignacion(asignaciones, nombre);
            if (asignacion == null) {
                throw error(
                        "asignaciones_campeones.csv",
                        1,
                        "falta asignación de habilidad y sinergias para " + nombre);
            }
            SinergiaConfigurada estrella = buscarSinergia(
                    sinergias,
                    asignacion.estrella,
                    CategoriaSinergia.ESTRELLA_GUARDIANA,
                    asignacion.numeroLinea);
            SinergiaConfigurada tipo = buscarSinergia(
                    sinergias,
                    asignacion.tipo,
                    CategoriaSinergia.TIPO,
                    asignacion.numeroLinea);
            VectorDinamico<Sinergia> sinergiasCampeon = new VectorDinamico<>();
            sinergiasCampeon.agregar(estrella);
            sinergiasCampeon.agregar(tipo);

            Campeon campeon;
            try {
                campeon = Campeon.conSinergiasConfiguradas(
                        nombre,
                        rareza,
                        estadisticas,
                        sinergiasCampeon,
                        fabrica.crear(asignacion.habilidad, rareza),
                        abreviatura);
            } catch (IllegalArgumentException excepcion) {
                throw error(
                        "asignaciones_campeones.csv",
                        asignacion.numeroLinea,
                        "habilidad o asignación inválida para " + nombre + ": "
                                + excepcion.getMessage());
            }
            catalogo.agregar(campeon);
        }
        return catalogo;
    }

    private SinergiaConfigurada buscarSinergia(
            VectorDinamico<SinergiaConfigurada> sinergias,
            String identificador,
            CategoriaSinergia categoria,
            int numeroLinea) {
        SinergiaConfigurada encontrada = null;
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaConfigurada sinergia = sinergias.obtener(i);
            if (sinergia.obtenerIdentificador().equals(identificador)
                    && sinergia.obtenerCategoria() == categoria) {
                encontrada = sinergia;
            }
        }
        if (encontrada == null) {
            throw error(
                    "asignaciones_campeones.csv",
                    numeroLinea,
                    "sinergia inexistente o de categoría incorrecta: " + identificador);
        }
        return encontrada;
    }

    private AsignacionCampeon buscarAsignacion(
            VectorDinamico<AsignacionCampeon> asignaciones,
            String nombreCampeon) {
        AsignacionCampeon encontrada = null;
        for (int i = 0; i < asignaciones.tamanio(); i++) {
            if (asignaciones.obtener(i).campeon.equals(nombreCampeon)) {
                encontrada = asignaciones.obtener(i);
            }
        }
        return encontrada;
    }

    private void validarAsignacionesUsadas(VectorDinamico<AsignacionCampeon> asignaciones, Catalogo catalogo) {
        for (int i = 0; i < asignaciones.tamanio(); i++) {
            AsignacionCampeon asignacion = asignaciones.obtener(i);
            boolean existe = false;
            for (int j = 0; j < catalogo.obtenerCantidad(); j++) {
                if (catalogo.obtenerPorIndice(j).obtenerNombre().equals(asignacion.campeon)) {
                    existe = true;
                }
            }
            if (!existe) {
                throw error(
                        "asignaciones_campeones.csv",
                        asignacion.numeroLinea,
                        "campeón inexistente: " + asignacion.campeon);
            }
        }
    }

    private void validarVentajas(VectorDinamico<SinergiaConfigurada> sinergias) {
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaConfigurada sinergia = sinergias.obtener(i);
            if (sinergia.obtenerCategoria() == CategoriaSinergia.ESTRELLA_GUARDIANA) {
                boolean existeVentaja = false;
                for (int j = 0; j < sinergias.tamanio(); j++) {
                    SinergiaConfigurada posibleVentaja = sinergias.obtener(j);
                    if (posibleVentaja.obtenerCategoria()
                                    == CategoriaSinergia.ESTRELLA_GUARDIANA
                            && posibleVentaja.obtenerIdentificador()
                                    .equals(sinergia.obtenerVentajaContra())) {
                        existeVentaja = true;
                    }
                }
                if (!existeVentaja) {
                    throw new IllegalArgumentException(
                            "sinergias.csv: ventaja no definida para "
                                    + sinergia.obtenerIdentificador());
                }
            }
        }
    }

    private Componente buscarComponente(VectorDinamico<Componente> componentes, String nombre) {
        Componente encontrado = null;
        for (int i = 0; i < componentes.tamanio(); i++) {
            if (componentes.obtener(i).obtenerNombre().equals(nombre)) {
                encontrado = componentes.obtener(i);
            }
        }
        return encontrado;
    }

    private String generarClave(String primero, String segundo) {
        String clave;
        if (primero.compareTo(segundo) <= 0) {
            clave = primero + "-" + segundo;
        } else {
            clave = segundo + "-" + primero;
        }
        return clave;
    }

    private boolean contiene(VectorDinamico<String> valores, String buscado) {
        boolean encontrado = false;
        for (int i = 0; i < valores.tamanio(); i++) {
            if (valores.obtener(i).equals(buscado)) {
                encontrado = true;
            }
        }
        return encontrado;
    }

    private String exigirTexto(String valor, String archivo, int numeroLinea) {
        String texto = valor;
        if (texto == null || texto.isEmpty()) {
            throw error(archivo, numeroLinea, "campo obligatorio vacío");
        }
        return texto;
    }

    private String exigirAbreviatura(String valor, String archivo, int numeroLinea) {
        String abreviatura = exigirTexto(valor, archivo, numeroLinea);
        if (!abreviatura.matches("[A-Z0-9]{4}")) {
            throw error(
                    archivo,
                    numeroLinea,
                    "la abreviatura debe tener cuatro caracteres alfanuméricos en mayúscula");
        }
        return abreviatura;
    }

    private int parsearEntero(String valor, String archivo, int numeroLinea) {
        int numero;
        try {
            numero = Integer.parseInt(valor);
        } catch (NumberFormatException excepcion) {
            throw error(archivo, numeroLinea, "entero inválido: " + valor);
        }
        return numero;
    }

    private int parsearParametroOpcional(String valor, String archivo, int numeroLinea) {
        int parametro = 0;
        if (!valor.isEmpty()) {
            parametro = parsearEntero(valor, archivo, numeroLinea);
        }
        return parametro;
    }

    private Rareza parsearRareza(String valor, String archivo, int numeroLinea) {
        Rareza rareza;
        try {
            rareza = Rareza.valueOf(valor);
        } catch (IllegalArgumentException excepcion) {
            throw error(archivo, numeroLinea, "rareza desconocida: " + valor);
        }
        return rareza;
    }

    private Estadistica parsearEstadistica(String valor, String archivo, int numeroLinea) {
        Estadistica estadistica;
        try {
            estadistica = Estadistica.valueOf(valor);
        } catch (IllegalArgumentException excepcion) {
            throw error(archivo, numeroLinea, "estadística desconocida: " + valor);
        }
        return estadistica;
    }

    private CategoriaSinergia parsearCategoria(String valor, String archivo, int numeroLinea) {
        CategoriaSinergia categoria;
        try {
            categoria = CategoriaSinergia.valueOf(valor);
        } catch (IllegalArgumentException excepcion) {
            throw error(archivo, numeroLinea, "categoría de sinergia desconocida: " + valor);
        }
        return categoria;
    }

    private IllegalArgumentException error(String archivo, int numeroLinea, String mensaje) {
        IllegalArgumentException excepcion =
                new IllegalArgumentException(archivo + ":" + numeroLinea + ": " + mensaje);
        return excepcion;
    }

    private static class FilaCsv {
        private final String[] columnas;
        private final int numeroLinea;

        private FilaCsv(String[] columnas, int numeroLinea) {
            this.columnas = columnas;
            this.numeroLinea = numeroLinea;
        }
    }

    private static class FilaSinergia {
        private final String identificador;
        private final String nombre;
        private final CategoriaSinergia categoria;
        private final Estadistica estadistica;
        private final int cantidadMinima;
        private final int bonificacion;
        private final String ventajaContra;
        private final int numeroLinea;

        private FilaSinergia(
                String identificador,
                String nombre,
                CategoriaSinergia categoria,
                Estadistica estadistica,
                int cantidadMinima,
                int bonificacion,
                String ventajaContra,
                int numeroLinea) {
            this.identificador = identificador;
            this.nombre = nombre;
            this.categoria = categoria;
            this.estadistica = estadistica;
            this.cantidadMinima = cantidadMinima;
            this.bonificacion = bonificacion;
            this.ventajaContra = ventajaContra;
            this.numeroLinea = numeroLinea;
        }
    }

    private static class AsignacionCampeon {
        private final String campeon;
        private final String estrella;
        private final String tipo;
        private final String habilidad;
        private final int numeroLinea;

        private AsignacionCampeon(
                String campeon,
                String estrella,
                String tipo,
                String habilidad,
                int numeroLinea) {
            this.campeon = campeon;
            this.estrella = estrella;
            this.tipo = tipo;
            this.habilidad = habilidad;
            this.numeroLinea = numeroLinea;
        }
    }
}
