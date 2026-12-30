package org.ayed.aplicacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import org.ayed.tda.matriz.IndiceNoValidoException;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tda.vector.IndiceFueraDeRangoException;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.ejercito.BancoLlenoException;
import org.ayed.tft.ejercito.LimiteDeUnidadesException;
import org.ayed.tft.ejercito.OroInsuficienteException;
import org.ayed.tft.ejercito.ZonaNoPermitidaException;
import org.ayed.tft.objeto.CombinacionNoEncontradaException;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.OfertaVaciaException;

/**
 * Casos de uso de una partida y consultas que entregan proyecciones de lectura.
 * <p>
 * Esta capa coordina el dominio y el repositorio para que cualquier interfaz
 * ejecute los mismos casos de uso sin duplicar reglas.
 * <p>
 * La selección de componentes, las operaciones del ejército, el guardado,
 * la carga y el inicio de combate solo se permiten en preparación. Las
 * recompensas se pueden reclamar durante preparación o al completar la partida.
 * Avanzar ciclos solo se permite durante un combate. Las consultas de la partida
 * y del repositorio están disponibles en cualquier etapa; las consultas de
 * combate requieren que se haya iniciado uno.
 */
public class ServicioPartida {
    private final Partida partida;
    private final RepositorioPartidas repositorioPartidas;
    private final VectorDinamico<Campeon> campeonesDelCombate;
    private final VectorDinamico<Boolean> equiposDelCombate;

    /**
     * Crea el servicio para una partida ya inicializada.
     *
     * @param partida Partida sobre la que se van a ejecutar los casos de uso.
     *                No puede ser nula.
     * @param repositorioPartidas Repositorio para cargar y guardar la partida.
     *                            No puede ser nulo.
     * @throws IllegalArgumentException si la partida o el repositorio son nulos,
     *                                  o si la partida no está en preparación.
     */
    public ServicioPartida(Partida partida, RepositorioPartidas repositorioPartidas) {
        if (partida == null || repositorioPartidas == null) {
            throw new IllegalArgumentException();
        }
        if (partida.obtenerEstado() != EstadoPartida.PREPARACION) {
            throw new IllegalArgumentException(
                    "El servicio debe crearse durante la preparación.");
        }
        this.partida = partida;
        this.repositorioPartidas = repositorioPartidas;
        this.campeonesDelCombate = new VectorDinamico<>();
        this.equiposDelCombate = new VectorDinamico<>();
    }

    /**
     * Obtiene una proyección independiente e inmutable del estado visible de la partida.
     *
     * @return los datos necesarios para presentar la partida.
     */
    public VistaPartida obtenerVistaPartida() {
        Ejercito ejercito = this.partida.obtenerEjercitoJugador();
        List<Optional<VistaPartida.Campeon>> banco = new ArrayList<>();
        List<Optional<VistaPartida.Campeon>> ofertas = new ArrayList<>();
        List<List<Optional<VistaPartida.Campeon>>> tablero = new ArrayList<>();
        List<String> inventario = new ArrayList<>();
        List<VistaPartida.Componente> componentes = new ArrayList<>();
        List<VistaPartida.Sinergia> sinergias = new ArrayList<>();

        for (int indice = 0; indice < ejercito.obtenerCapacidadDelBanco(); indice++) {
            banco.add(Optional.ofNullable(
                    crearVistaCampeon(ejercito.obtenerDelBanco(indice))));
        }
        for (int indice = 0; indice < ejercito.obtenerCantidadOfertas(); indice++) {
            ofertas.add(Optional.ofNullable(
                    crearVistaCampeon(ejercito.obtenerOferta(indice))));
        }
        for (int fila = 0; fila < ejercito.obtenerFilasDelTablero(); fila++) {
            List<Optional<VistaPartida.Campeon>> filaTablero = new ArrayList<>();
            for (int columna = 0; columna < ejercito.obtenerColumnasDelTablero(); columna++) {
                filaTablero.add(Optional.ofNullable(
                        crearVistaCampeon(ejercito.obtenerDelTablero(fila, columna))));
            }
            tablero.add(filaTablero);
        }
        for (int indice = 0; indice < ejercito.obtenerCantidadObjetos(); indice++) {
            inventario.add(ejercito.obtenerObjeto(indice).obtenerNombre());
        }
        VectorDinamico<Componente> componentesDominio =
                this.partida.obtenerConfiguracion().obtenerComponentes();
        for (int indice = 0; indice < componentesDominio.tamanio(); indice++) {
            Componente componente = componentesDominio.obtener(indice);
            componentes.add(new VistaPartida.Componente(
                    componente.obtenerNombre(),
                    componente.obtenerEstadistica().toString(),
                    componente.obtenerBonificacionBase()));
        }
        VectorDinamico<SinergiaActiva> sinergiasDominio =
                this.partida.obtenerSinergiasAliadas();
        for (int indice = 0; indice < sinergiasDominio.tamanio(); indice++) {
            sinergias.add(crearVistaSinergia(sinergiasDominio.obtener(indice)));
        }

        VistaPartida vista = new VistaPartida(
                convertirEstado(this.partida.obtenerEstado()),
                this.partida.obtenerNivelActual(),
                this.partida.obtenerMaximoCombates(),
                this.partida.obtenerComponentesInicialesRestantes(),
                this.partida.hayRecompensaPendiente(),
                ejercito.obtenerOro(),
                ejercito.obtenerCostoRefresco(),
                ejercito.obtenerPrimeraFilaAliada(),
                ejercito.obtenerFilasDelTablero(),
                ejercito.obtenerColumnasDelTablero(),
                banco,
                ofertas,
                tablero,
                inventario,
                componentes,
                sinergias);
        return vista;
    }

    /**
     * Obtiene una proyección del combate actual sin exponer sus objetos internos.
     * Está disponible desde que se inicia un combate, incluso si ya terminó.
     *
     * @return el estado visible del combate.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si todavía no
     *                         se inició ningún combate.
     */
    public VistaCombate obtenerVistaCombate() {
        Combate combate = ejecutarConsulta(this.partida::obtenerCombateActual);
        Tablero tablero = combate.obtenerTablero();
        List<List<Integer>> casillas = crearCasillasVacias(
                tablero.obtenerFilas(), tablero.obtenerColumnas());
        List<VistaCombate.Unidad> unidades = new ArrayList<>();

        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null) {
                    int identificador = obtenerIdentificadorCampeon(campeon);
                    casillas.get(fila).set(columna, identificador);
                }
            }
        }
        for (int indice = 0; indice < this.campeonesDelCombate.tamanio(); indice++) {
            Campeon campeon = this.campeonesDelCombate.obtener(indice);
            int filaActual = -1;
            int columnaActual = -1;
            for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
                for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                    if (tablero.obtener(fila, columna) == campeon) {
                        filaActual = fila;
                        columnaActual = columna;
                    }
                }
            }
            unidades.add(new VistaCombate.Unidad(
                    indice,
                    filaActual,
                    columnaActual,
                    this.equiposDelCombate.obtener(indice),
                    campeon.obtenerNombre(),
                    campeon.obtenerAbreviatura(),
                    campeon.obtenerRareza().toString(),
                    campeon.obtenerEstrellas(),
                    campeon.obtenerVidaActual(),
                    campeon.obtenerMana(),
                    obtenerNombreTipo(campeon),
                    obtenerNombreEstrellaGuardiana(campeon),
                    obtenerNombreHabilidad(campeon),
                    crearEstadisticasCampeon(
                            estadistica ->
                                    combate.obtenerEstadisticaEfectiva(campeon, estadistica)),
                    obtenerNombresObjetos(campeon),
                    campeon.estaVivo()));
        }
        List<VistaPartida.Sinergia> sinergiasAliadas =
                crearVistasSinergia(combate.obtenerSinergiasAliadas());
        List<VistaPartida.Sinergia> sinergiasEnemigas =
                crearVistasSinergia(combate.obtenerSinergiasEnemigas());
        VistaCombate vista = new VistaCombate(
                this.partida.obtenerNivelActual(),
                combate.obtenerCicloActual(),
                casillas,
                unidades,
                sinergiasAliadas,
                sinergiasEnemigas);
        return vista;
    }

    /**
     * Obtiene la etapa actual de la partida.
     *
     * @return la etapa, independientemente de que haya un combate en curso.
     */
    public EstadoPartidaAplicacion obtenerEstado() {
        EstadoPartidaAplicacion estado = convertirEstado(this.partida.obtenerEstado());
        return estado;
    }

    /**
     * Obtiene cuántos componentes iniciales faltan elegir.
     *
     * @return la cantidad pendiente de selección.
     */
    public int obtenerComponentesInicialesRestantes() {
        int restantes = this.partida.obtenerComponentesInicialesRestantes();
        return restantes;
    }

    /**
     * Indica si hay una recompensa de victoria pendiente de reclamar.
     *
     * @return {@code true} si hay una recompensa pendiente.
     */
    public boolean hayRecompensaPendiente() {
        boolean pendiente = this.partida.hayRecompensaPendiente();
        return pendiente;
    }

    /**
     * Elige un componente inicial de la configuración.
     *
     * @param indice índice del componente en la configuración.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está
     *                         en preparación o ya se eligieron todos los componentes;
     *                         con {@code ARGUMENTO_INVALIDO} si el índice no es válido.
     */
    public void elegirComponenteInicial(int indice) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            Componente componente =
                    this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
            this.partida.elegirComponenteInicial(componente);
        });
    }

    /**
     * Reclama una recompensa de victoria de la configuración.
     *
     * @param indice índice del componente elegido como recompensa.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está
     *                         en preparación ni se completó la partida, o no
     *                         hay recompensa pendiente;
     *                         con {@code ARGUMENTO_INVALIDO} si el índice no es válido.
     */
    public void reclamarRecompensaDeVictoria(int indice) {
        ejecutarCasoDeUso(() -> {
            EstadoPartidaAplicacion estado = obtenerEstado();
            if (estado != EstadoPartidaAplicacion.PREPARACION
                    && estado != EstadoPartidaAplicacion.COMPLETADA) {
                throw new FalloAplicacion(
                        CodigoErrorAplicacion.ESTADO_INVALIDO,
                        new IllegalStateException(
                                "La recompensa solo se reclama en preparación "
                                        + "o al completar la partida."));
            }
            Componente componente =
                    this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
            this.partida.reclamarRecompensaDeVictoria(componente);
        });
    }

    /**
     * Compra una unidad de una oferta de la tienda.
     *
     * @param oferta índice de la oferta.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar oferta inválida o vacía,
     *                         oro insuficiente o banco lleno.
     */
    public void comprar(int oferta) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().comprar(oferta);
        });
    }

    /**
     * Paga el costo vigente para generar nuevas ofertas.
     *
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación, o {@code ORO_INSUFICIENTE} si falta oro.
     */
    public void refrescarTienda() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().refrescarTienda();
        });
    }

    /**
     * Vende una unidad ubicada en el banco.
     *
     * @param indice índice de la posición ocupada del banco.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación, o {@code POSICION_INVALIDA} si el índice
     *                         no identifica una unidad del banco.
     */
    public void venderDelBanco(int indice) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().venderDelBanco(indice);
        });
    }

    /**
     * Vende una unidad desplegada en el tablero.
     *
     * @param fila fila aliada de la unidad.
     * @param columna columna de la unidad.
     * @throws FalloAplicacion si no se está en preparación, la posición es inválida
     *                         o la unidad no pertenece a la zona aliada.
     */
    public void venderDelTablero(int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().venderDelTablero(fila, columna);
        });
    }

    /**
     * Despliega una unidad del banco en una casilla aliada.
     *
     * @param indiceBanco índice de la unidad en el banco.
     * @param fila fila aliada de destino.
     * @param columna columna de destino.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar posición inválida,
     *                         zona no permitida, casilla ocupada o límite de unidades.
     */
    public void desplegar(int indiceBanco, int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().desplegar(indiceBanco, fila, columna);
        });
    }

    /**
     * Devuelve al banco una unidad desplegada.
     *
     * @param fila fila aliada de la unidad.
     * @param columna columna de la unidad.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar posición inválida,
     *                         zona no permitida o banco lleno.
     */
    public void replegar(int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().replegar(fila, columna);
        });
    }

    /**
     * Devuelve una unidad al espacio indicado del banco.
     *
     * @param fila fila aliada de la unidad.
     * @param columna columna de la unidad.
     * @param indiceBanco espacio libre de destino en el banco.
     * @throws FalloAplicacion si no se está en preparación o alguna posición es inválida.
     */
    public void replegar(int fila, int columna, int indiceBanco) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().replegar(fila, columna, indiceBanco);
        });
    }

    /**
     * Mueve una unidad entre casillas de la zona aliada.
     *
     * @param filaOrigen fila de origen.
     * @param columnaOrigen columna de origen.
     * @param filaDestino fila de destino.
     * @param columnaDestino columna de destino.
     * @throws FalloAplicacion si no se está en preparación o el movimiento no es válido.
     */
    public void moverEnTablero(
            int filaOrigen,
            int columnaOrigen,
            int filaDestino,
            int columnaDestino) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().moverEnTablero(
                    filaOrigen,
                    columnaOrigen,
                    filaDestino,
                    columnaDestino);
        });
    }

    /**
     * Combina dos objetos del inventario según las recetas configuradas.
     *
     * @param primero índice del primer objeto.
     * @param segundo índice del segundo objeto; debe ser distinto de {@code primero}.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar argumento inválido,
     *                         posición inválida o combinación inexistente.
     */
    public void combinarObjetos(int primero, int segundo) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().combinarObjetosInventario(
                    primero,
                    segundo,
                    this.partida.obtenerConfiguracion().obtenerCombinador());
        });
    }

    /**
     * Equipa a una unidad aliada un objeto del inventario.
     *
     * @param indiceObjeto índice del objeto en el inventario.
     * @param fila fila aliada de la unidad.
     * @param columna columna de la unidad.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar posición inválida,
     *                         zona no permitida o máximo de objetos alcanzado.
     */
    public void equiparObjeto(int indiceObjeto, int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().equiparDesdeInventario(
                    indiceObjeto, fila, columna);
        });
    }

    /**
     * Devuelve al inventario un objeto equipado en una unidad aliada.
     *
     * @param fila fila aliada de la unidad.
     * @param columna columna de la unidad.
     * @param indiceObjeto índice del objeto equipado.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación; también puede informar posición inválida
     *                         o zona no permitida.
     */
    public void desequiparObjeto(int fila, int columna, int indiceObjeto) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().desequiparAlInventario(
                    fila, columna, indiceObjeto);
        });
    }

    /**
     * Indica si existe una partida guardada en el repositorio configurado.
     *
     * @return {@code true} si existe una partida guardada.
     */
    public boolean hayPartidaGuardada() {
        boolean hayPartidaGuardada = this.repositorioPartidas.existePartidaGuardada();
        return hayPartidaGuardada;
    }

    /**
     * Guarda el estado actual de la partida.
     *
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación, o {@code ARCHIVO_NO_GUARDADO} si falla
     *                         la escritura.
     */
    public void guardarPartida() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.repositorioPartidas.guardar(this.partida);
        });
    }

    /**
     * Restaura la partida desde el repositorio y descarta las identidades del combate
     * mantenidas por este servicio.
     *
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación, {@code ARCHIVO_NO_EXISTE} si no hay guardado,
     *                         o {@code ARCHIVO_NO_GUARDADO} si no puede leerse.
     */
    public void cargarPartida() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.repositorioPartidas.cargar(this.partida);
            limpiarIdentidadesCombate();
        });
    }

    /**
     * Inicia el combate correspondiente al nivel actual.
     *
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no se está en
     *                         preparación o no puede construirse el combate.
     */
    public void iniciarCombate() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.iniciarCombate();
            capturarIdentidadesCombate();
        });
    }

    /**
     * Avanza un ciclo del combate en curso.
     *
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si no hay un
     *                         combate en curso.
     */
    public void avanzarCiclo() {
        ejecutarCasoDeUso(() -> {
            exigirCombateEnCurso();
            this.partida.avanzar();
        });
    }

    /**
     * Obtiene una copia inmutable de los eventos del combate desde un índice.
     *
     * @param indice índice inicial inclusivo; puede ser igual al total de eventos.
     * @return eventos posteriores o iguales al índice, convertidos a datos de aplicación.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si todavía no se inició
     *                         un combate, o {@code ARGUMENTO_INVALIDO} si el índice
     *                         no está entre cero y la cantidad de eventos.
     */
    public List<EventoCombateAplicacion> obtenerEventosCombateDesde(int indice) {
        VectorDinamico<EventoCombate> eventosDominio = ejecutarConsulta(
                () -> this.partida.obtenerCombateActual().obtenerEventosDesde(indice));
        List<EventoCombateAplicacion> eventos = new ArrayList<>();
        for (int i = 0; i < eventosDominio.tamanio(); i++) {
            eventos.add(convertirEvento(eventosDominio.obtener(i)));
        }
        return List.copyOf(eventos);
    }

    /**
     * Obtiene el resultado del combate finalizado más reciente.
     *
     * @return el resultado del último combate.
     * @throws FalloAplicacion con código {@code ESTADO_INVALIDO} si todavía no terminó
     *                         ningún combate.
     */
    public ResultadoCombateAplicacion obtenerResultadoUltimoCombate() {
        Resultado resultadoDominio = ejecutarConsulta(this.partida::obtenerResultadoUltimoCombate);
        ResultadoCombateAplicacion resultado = convertirResultado(resultadoDominio);
        return resultado;
    }

    private EstadoPartidaAplicacion convertirEstado(EstadoPartida estado) {
        EstadoPartidaAplicacion convertido = switch (estado) {
            case PREPARACION -> EstadoPartidaAplicacion.PREPARACION;
            case COMBATE -> EstadoPartidaAplicacion.COMBATE;
            case COMPLETADA -> EstadoPartidaAplicacion.COMPLETADA;
            case PERDIDA -> EstadoPartidaAplicacion.PERDIDA;
        };
        return convertido;
    }

    private ResultadoCombateAplicacion convertirResultado(Resultado resultado) {
        ResultadoCombateAplicacion convertido = switch (resultado) {
            case EN_CURSO -> ResultadoCombateAplicacion.EN_CURSO;
            case GANAN_ALIADOS -> ResultadoCombateAplicacion.GANAN_ALIADOS;
            case GANAN_ENEMIGOS -> ResultadoCombateAplicacion.GANAN_ENEMIGOS;
            case EMPATE -> ResultadoCombateAplicacion.EMPATE;
        };
        return convertido;
    }

    private void exigirPreparacion() {
        exigirEtapa(EstadoPartidaAplicacion.PREPARACION);
    }

    private void exigirCombateEnCurso() {
        exigirEtapa(EstadoPartidaAplicacion.COMBATE);
    }

    private void exigirEtapa(EstadoPartidaAplicacion esperada) {
        EstadoPartidaAplicacion actual = obtenerEstado();
        if (actual != esperada) {
            throw new FalloAplicacion(
                    CodigoErrorAplicacion.ESTADO_INVALIDO,
                    new IllegalStateException(
                            "La operación requiere la etapa " + esperada + "."));
        }
    }

    private EventoCombateAplicacion convertirEvento(EventoCombate evento) {
        EventoCombateAplicacion convertido = switch (evento) {
            case EventoCombate.VictoriaForzada victoria ->
                    new EventoCombateAplicacion.VictoriaForzada(
                            victoria.campeon().obtenerNombre(),
                            victoria.aliado(),
                            obtenerIdentificadorCampeon(victoria.campeon()));
            case EventoCombate.Ataque ataque ->
                    new EventoCombateAplicacion.Ataque(
                            ataque.ciclo(),
                            ataque.atacante().obtenerNombre(),
                            ataque.objetivo().obtenerNombre(),
                            ataque.danio(),
                            ataque.vidaActual(),
                            ataque.vidaMaxima(),
                            obtenerIdentificadorCampeon(ataque.atacante()),
                            obtenerIdentificadorCampeon(ataque.objetivo()));
            case EventoCombate.Movimiento movimiento ->
                    new EventoCombateAplicacion.Movimiento(
                            movimiento.ciclo(),
                            movimiento.campeon().obtenerNombre(),
                            convertirPosicion(movimiento.origen()),
                            convertirPosicion(movimiento.destino()),
                            movimiento.objetivo().obtenerNombre(),
                            obtenerIdentificadorCampeon(movimiento.campeon()),
                            obtenerIdentificadorCampeon(movimiento.objetivo()));
            case EventoCombate.SinCamino sinCamino ->
                    new EventoCombateAplicacion.SinCamino(
                            sinCamino.ciclo(),
                            sinCamino.campeon().obtenerNombre(),
                            sinCamino.objetivo().obtenerNombre(),
                            obtenerIdentificadorCampeon(sinCamino.campeon()),
                            obtenerIdentificadorCampeon(sinCamino.objetivo()));
            case EventoCombate.HabilidadLanzada lanzada ->
                    new EventoCombateAplicacion.HabilidadLanzada(
                            lanzada.ciclo(),
                            lanzada.lanzador().obtenerNombre(),
                            lanzada.habilidad().name(),
                            lanzada.objetivo() == null
                                    ? null
                                    : lanzada.objetivo().obtenerNombre(),
                            obtenerIdentificadorCampeon(lanzada.lanzador()),
                            obtenerIdentificadorCampeonOpcional(lanzada.objetivo()));
            case EventoCombate.HabilidadSinEfecto sinEfecto ->
                    new EventoCombateAplicacion.HabilidadSinEfecto(
                            sinEfecto.ciclo(),
                            sinEfecto.habilidad().name());
            case EventoCombate.DanioPorHabilidad danio ->
                    new EventoCombateAplicacion.DanioPorHabilidad(
                            danio.ciclo(),
                            danio.habilidad().name(),
                            danio.lanzador().obtenerNombre(),
                            danio.afectado().obtenerNombre(),
                            danio.danio(),
                            danio.vidaActual(),
                            danio.vidaMaxima(),
                            obtenerIdentificadorCampeon(danio.lanzador()),
                            obtenerIdentificadorCampeon(danio.afectado()));
            case EventoCombate.CuracionPorHabilidad curacion ->
                    new EventoCombateAplicacion.CuracionPorHabilidad(
                            curacion.ciclo(),
                            curacion.habilidad().name(),
                            curacion.lanzador().obtenerNombre(),
                            curacion.afectado().obtenerNombre(),
                            curacion.curacion(),
                            curacion.vidaActual(),
                            curacion.vidaMaxima(),
                            obtenerIdentificadorCampeon(curacion.lanzador()),
                            obtenerIdentificadorCampeon(curacion.afectado()));
            case EventoCombate.CambioMana cambio ->
                    new EventoCombateAplicacion.CambioMana(
                            cambio.ciclo(),
                            cambio.campeon().obtenerNombre(),
                            cambio.diferencia(),
                            cambio.motivo().name(),
                            cambio.habilidad() == null ? null : cambio.habilidad().name(),
                            cambio.manaActual(),
                            cambio.manaMaximo(),
                            obtenerIdentificadorCampeon(cambio.campeon()));
            case EventoCombate.Derrota derrota ->
                    new EventoCombateAplicacion.Derrota(
                            derrota.ciclo(),
                            derrota.campeon().obtenerNombre(),
                            obtenerIdentificadorCampeon(derrota.campeon()));
            case EventoCombate.ContribucionSinergia contribucion ->
                    new EventoCombateAplicacion.ContribucionSinergia(
                            contribucion.campeon().obtenerNombre(),
                            contribucion.sinergia().obtenerNombre(),
                            contribucion.estadistica().name(),
                            contribucion.bonificacion(),
                            contribucion.motivo().name(),
                            contribucion.objetivo() == null
                                    ? null
                                    : contribucion.objetivo().obtenerNombre(),
                            contribucion.valorContexto(),
                            obtenerIdentificadorCampeon(contribucion.campeon()),
                            obtenerIdentificadorCampeonOpcional(contribucion.objetivo()));
            case EventoCombate.ResultadoCombate resultado ->
                    new EventoCombateAplicacion.ResultadoCombate(
                            convertirResultado(resultado.resultado()));
        };
        return convertido;
    }

    private EventoCombateAplicacion.Posicion convertirPosicion(
            org.ayed.tft.tablero.Posicion posicion) {
        EventoCombateAplicacion.Posicion convertida =
                new EventoCombateAplicacion.Posicion(
                        posicion.obtenerFila(),
                        posicion.obtenerColumna());
        return convertida;
    }

    private void ejecutarCasoDeUso(Runnable operacion) {
        try {
            operacion.run();
        } catch (PosicionInvalidaException
                | OfertaVaciaException
                | OroInsuficienteException
                | BancoLlenoException
                | ZonaNoPermitidaException
                | EspacioOcupadoException
                | LimiteDeUnidadesException
                | CombinacionNoEncontradaException
                | ObjetosLlenosException
                | CampeonNoEncontradoException
                | IndiceFueraDeRangoException
                | IndiceNoValidoException
                | FalloAplicacion
                | IllegalArgumentException
                | IllegalStateException excepcion) {
            throw traducirFallo(excepcion);
        }
    }

    private <T> T ejecutarConsulta(Supplier<T> consulta) {
        T resultado = null;
        try {
            resultado = consulta.get();
        } catch (PosicionInvalidaException
                | OfertaVaciaException
                | OroInsuficienteException
                | BancoLlenoException
                | ZonaNoPermitidaException
                | EspacioOcupadoException
                | LimiteDeUnidadesException
                | CombinacionNoEncontradaException
                | ObjetosLlenosException
                | CampeonNoEncontradoException
                | IndiceFueraDeRangoException
                | IndiceNoValidoException
                | FalloAplicacion
                | IllegalArgumentException
                | IllegalStateException excepcion) {
            throw traducirFallo(excepcion);
        }
        return resultado;
    }

    private FalloAplicacion traducirFallo(RuntimeException excepcion) {
        FalloAplicacion fallo;
        if (excepcion instanceof FalloAplicacion falloAplicacion) {
            fallo = falloAplicacion;
        } else {
            CodigoErrorAplicacion codigo = switch (excepcion) {
                case PosicionInvalidaException ignorada ->
                        CodigoErrorAplicacion.POSICION_INVALIDA;
                case OfertaVaciaException ignorada -> CodigoErrorAplicacion.OFERTA_VACIA;
                case OroInsuficienteException ignorada -> CodigoErrorAplicacion.ORO_INSUFICIENTE;
                case BancoLlenoException ignorada -> CodigoErrorAplicacion.BANCO_LLENO;
                case ZonaNoPermitidaException ignorada -> CodigoErrorAplicacion.ZONA_NO_PERMITIDA;
                case EspacioOcupadoException ignorada -> CodigoErrorAplicacion.ESPACIO_OCUPADO;
                case LimiteDeUnidadesException ignorada -> CodigoErrorAplicacion.LIMITE_DE_UNIDADES;
                case CombinacionNoEncontradaException ignorada ->
                        CodigoErrorAplicacion.COMBINACION_NO_ENCONTRADA;
                case ObjetosLlenosException ignorada -> CodigoErrorAplicacion.OBJETOS_LLENO;
                case CampeonNoEncontradoException ignorada ->
                        CodigoErrorAplicacion.CAMPEON_NO_ENCONTRADO;
                case IndiceFueraDeRangoException ignorada ->
                        CodigoErrorAplicacion.ARGUMENTO_INVALIDO;
                case IndiceNoValidoException ignorada ->
                        CodigoErrorAplicacion.ARGUMENTO_INVALIDO;
                case IllegalArgumentException ignorada ->
                        CodigoErrorAplicacion.ARGUMENTO_INVALIDO;
                case IllegalStateException ignorada -> CodigoErrorAplicacion.ESTADO_INVALIDO;
                default -> throw new IllegalStateException(
                        "Tipo de error de aplicación no reconocido.", excepcion);
            };
            fallo = new FalloAplicacion(codigo, excepcion);
        }
        return fallo;
    }

    private VistaPartida.Campeon crearVistaCampeon(Campeon campeon) {
        VistaPartida.Campeon vista = null;
        if (campeon != null) {
            vista = new VistaPartida.Campeon(
                    campeon.obtenerNombre(),
                    campeon.obtenerAbreviatura(),
                    campeon.obtenerRareza().toString(),
                    campeon.obtenerRareza().obtenerCosto(),
                    campeon.obtenerEstrellas(),
                    campeon.obtenerVidaActual(),
                    campeon.obtenerMana(),
                    obtenerNombreEstrellaGuardiana(campeon),
                    obtenerNombreTipo(campeon),
                    obtenerNombreHabilidad(campeon),
                    crearEstadisticasCampeon(campeon::obtenerEstadistica),
                    obtenerNombresObjetos(campeon));
        }
        return vista;
    }

    private List<String> obtenerNombresObjetos(Campeon campeon) {
        List<String> objetos = new ArrayList<>();
        for (int indice = 0; indice < campeon.obtenerCantidadObjetos(); indice++) {
            Objeto objeto = campeon.obtenerObjeto(indice);
            objetos.add(objeto.obtenerNombre());
        }
        return objetos;
    }

    private EstadisticasCampeon crearEstadisticasCampeon(
            ToIntFunction<Estadistica> obtenerValor) {
        EstadisticasCampeon estadisticas = new EstadisticasCampeon(
                obtenerValor.applyAsInt(Estadistica.VIDA),
                obtenerValor.applyAsInt(Estadistica.DANIO),
                obtenerValor.applyAsInt(Estadistica.RANGO),
                obtenerValor.applyAsInt(Estadistica.CADENCIA),
                obtenerValor.applyAsInt(Estadistica.MANA_MAXIMO),
                obtenerValor.applyAsInt(Estadistica.MANA_POR_ATAQUE));
        return estadisticas;
    }

    private String obtenerNombreHabilidad(Campeon campeon) {
        String nombre = null;
        if (campeon.tieneHabilidadAsignada()) {
            nombre = campeon.obtenerHabilidad().obtenerTipo().name();
        }
        return nombre;
    }

    private VistaPartida.Sinergia crearVistaSinergia(SinergiaActiva sinergia) {
        VistaPartida.Sinergia vista = new VistaPartida.Sinergia(
                sinergia.obtenerNombre(),
                sinergia.obtenerCantidadCampeones(),
                sinergia.obtenerNivel(),
                sinergia.obtenerBonificacion(),
                sinergia.obtenerEstadisticaBonificada().toString());
        return vista;
    }

    private List<VistaPartida.Sinergia> crearVistasSinergia(
            VectorDinamico<SinergiaActiva> sinergiasDominio) {
        List<VistaPartida.Sinergia> sinergias = new ArrayList<>();
        for (int indice = 0; indice < sinergiasDominio.tamanio(); indice++) {
            sinergias.add(crearVistaSinergia(sinergiasDominio.obtener(indice)));
        }
        return sinergias;
    }

    private List<List<Integer>> crearCasillasVacias(int filas, int columnas) {
        List<List<Integer>> casillas = new ArrayList<>();
        for (int fila = 0; fila < filas; fila++) {
            List<Integer> filaCasillas = new ArrayList<>();
            for (int columna = 0; columna < columnas; columna++) {
                filaCasillas.add(-1);
            }
            casillas.add(filaCasillas);
        }
        return casillas;
    }

    private void capturarIdentidadesCombate() {
        limpiarIdentidadesCombate();
        Combate combate = this.partida.obtenerCombateActual();
        Tablero tablero = combate.obtenerTablero();
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null) {
                    this.campeonesDelCombate.agregar(campeon);
                    this.equiposDelCombate.agregar(combate.esAliado(campeon));
                }
            }
        }
    }

    private void limpiarIdentidadesCombate() {
        while (this.campeonesDelCombate.tamanio() > 0) {
            this.campeonesDelCombate.eliminar();
        }
        while (this.equiposDelCombate.tamanio() > 0) {
            this.equiposDelCombate.eliminar();
        }
    }

    private int obtenerIdentificadorCampeon(Campeon campeon) {
        int identificador = -1;
        for (int indice = 0; indice < this.campeonesDelCombate.tamanio(); indice++) {
            if (this.campeonesDelCombate.obtener(indice) == campeon) {
                identificador = indice;
            }
        }
        if (identificador < 0) {
            throw new IllegalStateException("El tablero contiene una unidad ajena al combate.");
        }
        return identificador;
    }

    private Integer obtenerIdentificadorCampeonOpcional(Campeon campeon) {
        Integer identificador = null;
        if (campeon != null) {
            identificador = obtenerIdentificadorCampeon(campeon);
        }
        return identificador;
    }

    private String obtenerNombreEstrellaGuardiana(Campeon campeon) {
        String nombre = campeon.obtenerEstrellaGuardiana() == null
                ? "-"
                : campeon.obtenerEstrellaGuardiana().obtenerNombre();
        return nombre;
    }

    private String obtenerNombreTipo(Campeon campeon) {
        String nombre = campeon.obtenerTipo() == null
                ? "-"
                : campeon.obtenerTipo().obtenerNombre();
        return nombre;
    }
}
