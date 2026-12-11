package org.ayed.tft.partida;

import java.io.IOException;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.configuracion.DespliegueEnemigo;
import org.ayed.tft.ejercito.Banco;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.sinergia.CalculadoraSinergias;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Tienda;

/**
 * Configuración inicial de una partida y creación de sus combates.
 */
public class Partida {
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int MAXIMO_COMBATES = 10;
    private static final int COMPONENTES_INICIALES = 2;
    private static final int ORO_INICIAL = 10;
    private static final int[] ORO_POR_VICTORIA =
            {20, 25, 30, 40, 50, 65, 80, 100, 120, 145};

    private final ConfiguracionJuego configuracion;
    private final RNG rng;
    private final int ciclosMaximos;
    private Ejercito ejercitoJugador;
    private int nivelActual;
    private EstadoPartida estado;
    private Combate combateActual;
    private Tablero tableroCombateActual;
    private Resultado resultadoUltimoCombate;
    private int componentesInicialesElegidos;
    private boolean recompensaPendiente;

    /**
     * Crea una partida usando una configuración ya cargada.
     *
     * @throws IllegalArgumentException si la configuración o el RNG son nulos,
     *                                  o el límite de ciclos no es positivo.
     */
    public Partida(ConfiguracionJuego configuracion, RNG rng, int ciclosMaximos) {
        if (configuracion == null || rng == null || ciclosMaximos <= 0) {
            throw new IllegalArgumentException();
        }
        this.configuracion = configuracion;
        this.rng = rng;
        this.ciclosMaximos = ciclosMaximos;
        Tienda tienda = new Tienda(configuracion.obtenerCatalogo(), rng);
        Banco banco = new Banco(CAPACIDAD_BANCO);
        Tablero tableroJugador = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);
        this.ejercitoJugador = new Ejercito(tienda, banco, tableroJugador);
        this.ejercitoJugador.agregarOro(ORO_INICIAL);
        this.nivelActual = 1;
        this.estado = EstadoPartida.PREPARACION;
        this.combateActual = null;
        this.tableroCombateActual = null;
        this.resultadoUltimoCombate = null;
        this.componentesInicialesElegidos = 0;
        this.recompensaPendiente = false;
    }

    /**
     * Carga la configuración de producción e inicializa una partida.
     *
     * @throws IOException si no se pueden leer los recursos de configuración.
     * @throws IllegalArgumentException si la configuración cargada es inválida.
     */
    public static Partida cargarDesdeArchivos(RNG rng, int ciclosMaximos) throws IOException {
        ConfiguracionJuego configuracion = new CargadorConfiguracion().cargar();
        Partida partida = new Partida(configuracion, rng, ciclosMaximos);
        return partida;
    }

    /**
     * Restaura el ejército y el nivel de una partida guardada.
     * <p>
     * Solamente se puede restaurar durante la fase de preparación. Al hacerlo se
     * descartan el combate y el resultado anteriores.
     *
     * @param ejercito Ejército recuperado. No puede ser nulo.
     * @throws IllegalArgumentException si el ejército es nulo o su nivel no es válido.
     * @throws IllegalStateException    si la partida no está en preparación.
     */
    public void restaurarEjercito(Ejercito ejercito) {
        if (ejercito == null) {
            throw new IllegalArgumentException();
        }
        if (this.estado != EstadoPartida.PREPARACION) {
            throw new IllegalStateException("Solo se puede cargar durante la preparación.");
        }
        int nivelCargado = ejercito.obtenerNivel();
        if (nivelCargado < 1 || nivelCargado > MAXIMO_COMBATES) {
            throw new IllegalArgumentException("El nivel guardado no es válido.");
        }
        this.ejercitoJugador = ejercito;
        this.nivelActual = nivelCargado;
        this.combateActual = null;
        this.tableroCombateActual = null;
        this.resultadoUltimoCombate = null;
        this.componentesInicialesElegidos = COMPONENTES_INICIALES;
        this.recompensaPendiente = false;
    }

    /**
     * Obtiene la fuente de aleatoriedad de la partida.
     *
     * @return el RNG de la partida.
     */
    public RNG obtenerRng() {
        return this.rng;
    }

    /**
     * Obtiene la configuración que utiliza la partida.
     */
    public ConfiguracionJuego obtenerConfiguracion() {
        return this.configuracion;
    }

    /**
     * Obtiene el ejército aliado para la fase de preparación.
     */
    public Ejercito obtenerEjercitoJugador() {
        return this.ejercitoJugador;
    }

    /**
     * Calcula las sinergias activas de los campeones aliados desplegados.
     *
     * @return las sinergias activas del ejército aliado.
     */
    public VectorDinamico<SinergiaActiva> obtenerSinergiasAliadas() {
        VectorDinamico<Campeon> aliados = new VectorDinamico<>();
        int primeraFilaAliada = this.ejercitoJugador.obtenerPrimeraFilaAliada();
        for (int fila = primeraFilaAliada;
                fila < this.ejercitoJugador.obtenerFilasDelTablero();
                fila++) {
            for (int columna = 0;
                    columna < this.ejercitoJugador.obtenerColumnasDelTablero();
                    columna++) {
                Campeon campeon = this.ejercitoJugador.obtenerDelTablero(fila, columna);
                if (campeon != null) {
                    aliados.agregar(campeon);
                }
            }
        }
        CalculadoraSinergias calculadora =
                new CalculadoraSinergias(this.configuracion.obtenerSinergias());
        VectorDinamico<SinergiaActiva> activas = calculadora.calcular(aliados);
        return activas;
    }

    /**
     * Obtiene el nivel/combate que se está preparando.
     */
    public int obtenerNivelActual() {
        return this.nivelActual;
    }

    /**
     * Obtiene la cantidad máxima de combates de una partida.
     *
     * @return la cantidad máxima de combates.
     */
    public int obtenerMaximoCombates() {
        return MAXIMO_COMBATES;
    }

    /**
     * Obtiene la cantidad de componentes iniciales que elige el jugador.
     *
     * @return la cantidad de componentes iniciales.
     */
    public int obtenerComponentesIniciales() {
        return COMPONENTES_INICIALES;
    }

    /**
     * Obtiene cuántos componentes iniciales faltan elegir.
     *
     * @return la cantidad de elecciones iniciales pendientes.
     */
    public int obtenerComponentesInicialesRestantes() {
        int restantes = COMPONENTES_INICIALES - this.componentesInicialesElegidos;
        if (restantes < 0) {
            restantes = 0;
        }
        return restantes;
    }

    /**
     * Agrega al inventario un componente elegido como parte del equipamiento
     * inicial.
     *
     * @param componente Componente elegido. No puede ser nulo.
     * @throws IllegalArgumentException si el componente es nulo.
     * @throws IllegalStateException    si la partida no está en preparación o ya
     *                                  se eligieron todos los componentes iniciales.
     */
    public void elegirComponenteInicial(Componente componente) {
        if (componente == null) {
            throw new IllegalArgumentException();
        }
        if (this.estado != EstadoPartida.PREPARACION) {
            throw new IllegalStateException(
                    "Los componentes iniciales solo se eligen durante la preparación.");
        }
        if (this.componentesInicialesElegidos >= COMPONENTES_INICIALES) {
            throw new IllegalStateException("Ya se eligieron todos los componentes iniciales.");
        }
        this.ejercitoJugador.agregarObjeto(componente);
        this.componentesInicialesElegidos++;
    }

    /**
     * Indica si hay una recompensa de victoria sin reclamar.
     *
     * @return true si el jugador ganó el último combate y todavía no eligió su
     *         recompensa.
     */
    public boolean hayRecompensaPendiente() {
        return this.recompensaPendiente;
    }

    /**
     * Agrega al inventario el componente elegido como recompensa por la victoria
     * del último combate.
     *
     * @param componente Componente elegido. No puede ser nulo.
     * @throws IllegalArgumentException si el componente es nulo.
     * @throws IllegalStateException    si no hay una recompensa pendiente.
     */
    public void reclamarRecompensaDeVictoria(Componente componente) {
        if (componente == null) {
            throw new IllegalArgumentException();
        }
        if (!this.recompensaPendiente) {
            throw new IllegalStateException("No hay una recompensa pendiente.");
        }
        this.ejercitoJugador.agregarObjeto(componente);
        this.recompensaPendiente = false;
    }

    /**
     * Obtiene la etapa actual de la partida.
     */
    public EstadoPartida obtenerEstado() {
        return this.estado;
    }

    /**
     * Obtiene el combate actual, si ya fue iniciado.
     *
     * @throws IllegalStateException si todavía no se inició ningún combate.
     */
    public Combate obtenerCombateActual() {
        if (this.combateActual == null) {
            throw new IllegalStateException("Todavía no se inició un combate.");
        }
        return this.combateActual;
    }

    /**
     * Obtiene el tablero del combate actual, si ya fue iniciado.
     *
     * @throws IllegalStateException si todavía no se inició ningún combate.
     */
    public Tablero obtenerTableroCombateActual() {
        if (this.tableroCombateActual == null) {
            throw new IllegalStateException("Todavía no se inició un combate.");
        }
        return this.tableroCombateActual;
    }

    /**
     * Obtiene el resultado del último combate finalizado.
     *
     * @throws IllegalStateException si todavía no terminó ningún combate.
     */
    public Resultado obtenerResultadoUltimoCombate() {
        if (this.resultadoUltimoCombate == null) {
            throw new IllegalStateException("Todavía no terminó ningún combate.");
        }
        return this.resultadoUltimoCombate;
    }

    /**
     * Inicia el combate correspondiente al nivel actual.
     *
     * @throws IllegalStateException si la partida no está en preparación.
     */
    public void iniciarCombate() {
        if (this.estado != EstadoPartida.PREPARACION) {
            throw new IllegalStateException("La partida no está en preparación.");
        }
        this.tableroCombateActual = construirTableroCombate(this.nivelActual);
        this.combateActual = crearCombate(this.tableroCombateActual);
        this.estado = EstadoPartida.COMBATE;
    }

    /**
     * Avanza un ciclo del combate y aplica el resultado cuando termina.
     *
     * @throws IllegalStateException si no hay un combate en curso.
     */
    public void avanzar() {
        if (this.estado != EstadoPartida.COMBATE) {
            throw new IllegalStateException("No hay un combate en curso.");
        }
        this.combateActual.avanzar();
        actualizarEstadoDesdeCombate();
    }

    /**
     * Resuelve el combate actual hasta que termine.
     *
     * @return el resultado final del combate.
     * @throws IllegalStateException si no hay un combate en curso.
     */
    public Resultado resolverCombate() {
        if (this.estado != EstadoPartida.COMBATE) {
            throw new IllegalStateException("No hay un combate en curso.");
        }
        while (this.estado == EstadoPartida.COMBATE) {
            avanzar();
        }
        Resultado resultado = this.resultadoUltimoCombate;
        return resultado;
    }

    /**
     * Crea el combate indicado con los campeones aliados desplegados y el ejército
     * enemigo definido en los archivos de configuración.
     *
     * @param numeroCombate Número de combate configurado; debe ser positivo.
     * @return el combate listo para avanzar.
     * @throws IllegalArgumentException si el número es inválido o algún despliegue
     *                                  enemigo queda fuera de la mitad superior.
     * @throws IllegalStateException si falta alguno de los dos ejércitos.
     */
    public Combate crearCombate(int numeroCombate) {
        Tablero tableroCombate = construirTableroCombate(numeroCombate);
        Combate combate = crearCombate(tableroCombate);
        return combate;
    }

    private Combate crearCombate(Tablero tableroCombate) {
        CalculadoraSinergias calculadora =
                new CalculadoraSinergias(this.configuracion.obtenerSinergias());
        Combate combate = new Combate(
                tableroCombate, this.rng, this.ciclosMaximos, calculadora, false);
        return combate;
    }

    Tablero construirTableroCombate(int numeroCombate) {
        if (numeroCombate < 1) {
            throw new IllegalArgumentException();
        }

        Tablero tableroCombate = new Tablero(
                this.ejercitoJugador.obtenerFilasDelTablero(),
                this.ejercitoJugador.obtenerColumnasDelTablero());
        int cantidadAliados = agregarAliados(tableroCombate);
        int cantidadEnemigos = agregarEnemigos(tableroCombate, numeroCombate);
        if (cantidadAliados == 0 || cantidadEnemigos == 0) {
            throw new IllegalStateException(
                    "El combate debe tener al menos un campeón por cada bando.");
        }
        return tableroCombate;
    }

    private int agregarAliados(Tablero tablero) {
        int cantidad = 0;
        int primeraFilaAliada = tablero.obtenerFilas() / 2;
        for (int fila = primeraFilaAliada; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = this.ejercitoJugador.obtenerDelTablero(fila, columna);
                if (campeon != null) {
                    tablero.colocar(fila, columna, campeon);
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    private int agregarEnemigos(Tablero tablero, int numeroCombate) {
        int cantidad = 0;
        boolean hayIncorporacionNueva = false;
        int primeraFilaAliada = tablero.obtenerFilas() / 2;
        VectorDinamico<DespliegueEnemigo> despliegues =
                this.configuracion.obtenerDesplieguesEnemigos();
        for (int i = 0; i < despliegues.tamanio(); i++) {
            DespliegueEnemigo despliegue = despliegues.obtener(i);
            if (despliegue.obtenerCombate() <= numeroCombate) {
                validarPosicionEnemiga(tablero, despliegue, primeraFilaAliada);
                Campeon campeon = new Campeon(
                        this.configuracion.obtenerCatalogo().obtener(
                                despliegue.obtenerCampeon()));
                for (int estrella = 1; estrella < despliegue.obtenerEstrellas(); estrella++) {
                    campeon.subirEstrella();
                }
                tablero.colocar(
                        despliegue.obtenerFila(),
                        despliegue.obtenerColumna(),
                        campeon);
                cantidad++;
                if (despliegue.obtenerCombate() == numeroCombate) {
                    hayIncorporacionNueva = true;
                }
            }
        }
        if (!hayIncorporacionNueva) {
            throw new IllegalStateException(
                    "No está configurada la incorporación enemiga para este combate.");
        }
        return cantidad;
    }

    private void actualizarEstadoDesdeCombate() {
        Resultado resultado = this.combateActual.obtenerResultado();
        if (resultado != Resultado.EN_CURSO) {
            this.resultadoUltimoCombate = resultado;
            if (resultado == Resultado.GANAN_ENEMIGOS) {
                this.estado = EstadoPartida.PERDIDA;
            } else {
                if (resultado == Resultado.GANAN_ALIADOS) {
                    this.ejercitoJugador.agregarOro(
                            ORO_POR_VICTORIA[this.nivelActual - 1]);
                    this.recompensaPendiente = true;
                }
                if (this.nivelActual == MAXIMO_COMBATES) {
                    this.estado = EstadoPartida.COMPLETADA;
                } else {
                    this.ejercitoJugador.subirNivel();
                    this.nivelActual++;
                    this.estado = EstadoPartida.PREPARACION;
                }
            }
        }
    }

    private void validarPosicionEnemiga(
            Tablero tablero,
            DespliegueEnemigo despliegue,
            int primeraFilaAliada) {
        if (!tablero.esPosicionValida(
                    despliegue.obtenerFila(), despliegue.obtenerColumna())
                || despliegue.obtenerFila() >= primeraFilaAliada) {
            throw new IllegalArgumentException(
                    "El despliegue enemigo debe estar en la mitad superior del tablero.");
        }
    }
}
