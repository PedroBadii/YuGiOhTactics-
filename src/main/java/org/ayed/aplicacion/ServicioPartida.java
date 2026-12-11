package org.ayed.aplicacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.ayed.persistencia.ArchivoNoExistenteException;
import org.ayed.persistencia.ArchivoNoGuardadoException;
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
 * la carga y el inicio de combate solo se permiten en preparación. Avanzar
 * ciclos solo se permite durante un combate. Las consultas de la partida y
 * del repositorio están disponibles en cualquier etapa; las consultas de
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
     * Obtiene una proyección independiente del estado visible de la partida.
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
     *
     * @return el estado visible del combate.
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
                    campeon.obtenerVidaActual(),
                    combate.obtenerEstadisticaEfectiva(campeon, Estadistica.VIDA),
                    obtenerNombreTipo(campeon),
                    obtenerNombreEstrellaGuardiana(campeon),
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

    public EstadoPartidaAplicacion obtenerEstado() {
        EstadoPartidaAplicacion estado = convertirEstado(this.partida.obtenerEstado());
        return estado;
    }

    public int obtenerComponentesInicialesRestantes() {
        int restantes = this.partida.obtenerComponentesInicialesRestantes();
        return restantes;
    }

    public boolean hayRecompensaPendiente() {
        boolean pendiente = this.partida.hayRecompensaPendiente();
        return pendiente;
    }

    public void elegirComponenteInicial(int indice) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            Componente componente =
                    this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
            this.partida.elegirComponenteInicial(componente);
        });
    }

    public void reclamarRecompensaDeVictoria(int indice) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            Componente componente =
                    this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
            this.partida.reclamarRecompensaDeVictoria(componente);
        });
    }

    public void comprar(int oferta) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().comprar(oferta);
        });
    }

    public void refrescarTienda() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().refrescarTienda();
        });
    }

    public void venderDelBanco(int indice) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().venderDelBanco(indice);
        });
    }

    public void desplegar(int indiceBanco, int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().desplegar(indiceBanco, fila, columna);
        });
    }

    public void replegar(int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().replegar(fila, columna);
        });
    }

    public void combinarObjetos(int primero, int segundo) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().combinarObjetosInventario(
                    primero,
                    segundo,
                    this.partida.obtenerConfiguracion().obtenerCombinador());
        });
    }

    public void equiparObjeto(int indiceObjeto, int fila, int columna) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().equiparDesdeInventario(
                    indiceObjeto, fila, columna);
        });
    }

    public void desequiparObjeto(int fila, int columna, int indiceObjeto) {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.obtenerEjercitoJugador().desequiparAlInventario(
                    fila, columna, indiceObjeto);
        });
    }

    public boolean hayPartidaGuardada() {
        boolean hayPartidaGuardada = this.repositorioPartidas.existePartidaGuardada();
        return hayPartidaGuardada;
    }

    public void guardarPartida() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.repositorioPartidas.guardar(this.partida);
        });
    }

    public void cargarPartida() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.repositorioPartidas.cargar(this.partida);
            limpiarIdentidadesCombate();
        });
    }

    public void iniciarCombate() {
        ejecutarCasoDeUso(() -> {
            exigirPreparacion();
            this.partida.iniciarCombate();
            capturarIdentidadesCombate();
        });
    }

    public void avanzarCiclo() {
        ejecutarCasoDeUso(() -> {
            exigirCombateEnCurso();
            this.partida.avanzar();
        });
    }

    public List<EventoCombateAplicacion> obtenerEventosCombateDesde(int indice) {
        VectorDinamico<EventoCombate> eventosDominio = ejecutarConsulta(
                () -> this.partida.obtenerCombateActual().obtenerEventosDesde(indice));
        List<EventoCombateAplicacion> eventos = new ArrayList<>();
        for (int i = 0; i < eventosDominio.tamanio(); i++) {
            eventos.add(convertirEvento(eventosDominio.obtener(i)));
        }
        return List.copyOf(eventos);
    }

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
        EventoCombateAplicacion convertido;
        if (evento instanceof EventoCombate.VictoriaForzada victoria) {
            convertido = new EventoCombateAplicacion.VictoriaForzada(
                    victoria.campeon().obtenerNombre(),
                    victoria.aliado());
        } else if (evento instanceof EventoCombate.Ataque ataque) {
            convertido = new EventoCombateAplicacion.Ataque(
                    ataque.ciclo(),
                    ataque.atacante().obtenerNombre(),
                    ataque.objetivo().obtenerNombre(),
                    ataque.danio(),
                    ataque.vidaActual(),
                    ataque.vidaMaxima());
        } else if (evento instanceof EventoCombate.Movimiento movimiento) {
            convertido = new EventoCombateAplicacion.Movimiento(
                    movimiento.ciclo(),
                    movimiento.campeon().obtenerNombre(),
                    convertirPosicion(movimiento.origen()),
                    convertirPosicion(movimiento.destino()),
                    movimiento.objetivo().obtenerNombre());
        } else if (evento instanceof EventoCombate.SinCamino sinCamino) {
            convertido = new EventoCombateAplicacion.SinCamino(
                    sinCamino.ciclo(),
                    sinCamino.campeon().obtenerNombre(),
                    sinCamino.objetivo().obtenerNombre());
        } else if (evento instanceof EventoCombate.HabilidadLanzada lanzada) {
            convertido = new EventoCombateAplicacion.HabilidadLanzada(
                    lanzada.ciclo(),
                    lanzada.lanzador().obtenerNombre(),
                    lanzada.habilidad().name(),
                    lanzada.objetivo() == null
                            ? null
                            : lanzada.objetivo().obtenerNombre());
        } else if (evento instanceof EventoCombate.HabilidadSinEfecto sinEfecto) {
            convertido = new EventoCombateAplicacion.HabilidadSinEfecto(
                    sinEfecto.ciclo(),
                    sinEfecto.habilidad().name());
        } else if (evento instanceof EventoCombate.DanioPorHabilidad danio) {
            convertido = new EventoCombateAplicacion.DanioPorHabilidad(
                    danio.ciclo(),
                    danio.habilidad().name(),
                    danio.lanzador().obtenerNombre(),
                    danio.afectado().obtenerNombre(),
                    danio.danio(),
                    danio.vidaActual(),
                    danio.vidaMaxima());
        } else if (evento instanceof EventoCombate.CuracionPorHabilidad curacion) {
            convertido = new EventoCombateAplicacion.CuracionPorHabilidad(
                    curacion.ciclo(),
                    curacion.habilidad().name(),
                    curacion.lanzador().obtenerNombre(),
                    curacion.afectado().obtenerNombre(),
                    curacion.curacion(),
                    curacion.vidaActual(),
                    curacion.vidaMaxima());
        } else if (evento instanceof EventoCombate.CambioMana cambio) {
            convertido = new EventoCombateAplicacion.CambioMana(
                    cambio.ciclo(),
                    cambio.campeon().obtenerNombre(),
                    cambio.diferencia(),
                    cambio.motivo().name(),
                    cambio.habilidad() == null ? null : cambio.habilidad().name(),
                    cambio.manaActual(),
                    cambio.manaMaximo());
        } else if (evento instanceof EventoCombate.Derrota derrota) {
            convertido = new EventoCombateAplicacion.Derrota(
                    derrota.ciclo(),
                    derrota.campeon().obtenerNombre());
        } else if (evento instanceof EventoCombate.ContribucionSinergia contribucion) {
            convertido = new EventoCombateAplicacion.ContribucionSinergia(
                    contribucion.campeon().obtenerNombre(),
                    contribucion.sinergia().obtenerNombre(),
                    contribucion.estadistica().name(),
                    contribucion.bonificacion(),
                    contribucion.motivo().name(),
                    contribucion.objetivo() == null
                            ? null
                            : contribucion.objetivo().obtenerNombre(),
                    contribucion.valorContexto());
        } else if (evento instanceof EventoCombate.ResultadoCombate resultado) {
            convertido = new EventoCombateAplicacion.ResultadoCombate(
                    convertirResultado(resultado.resultado()));
        } else {
            throw new IllegalStateException("Tipo de evento de combate no reconocido.");
        }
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
                | ArchivoNoExistenteException
                | ArchivoNoGuardadoException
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
                | ArchivoNoExistenteException
                | ArchivoNoGuardadoException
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
        FalloAplicacion fallo = null;
        CodigoErrorAplicacion codigo = null;
        if (excepcion instanceof FalloAplicacion falloAplicacion) {
            fallo = falloAplicacion;
        } else if (excepcion instanceof PosicionInvalidaException) {
            codigo = CodigoErrorAplicacion.POSICION_INVALIDA;
        } else if (excepcion instanceof OfertaVaciaException) {
            codigo = CodigoErrorAplicacion.OFERTA_VACIA;
        } else if (excepcion instanceof OroInsuficienteException) {
            codigo = CodigoErrorAplicacion.ORO_INSUFICIENTE;
        } else if (excepcion instanceof BancoLlenoException) {
            codigo = CodigoErrorAplicacion.BANCO_LLENO;
        } else if (excepcion instanceof ZonaNoPermitidaException) {
            codigo = CodigoErrorAplicacion.ZONA_NO_PERMITIDA;
        } else if (excepcion instanceof EspacioOcupadoException) {
            codigo = CodigoErrorAplicacion.ESPACIO_OCUPADO;
        } else if (excepcion instanceof LimiteDeUnidadesException) {
            codigo = CodigoErrorAplicacion.LIMITE_DE_UNIDADES;
        } else if (excepcion instanceof CombinacionNoEncontradaException) {
            codigo = CodigoErrorAplicacion.COMBINACION_NO_ENCONTRADA;
        } else if (excepcion instanceof ObjetosLlenosException) {
            codigo = CodigoErrorAplicacion.OBJETOS_LLENO;
        } else if (excepcion instanceof CampeonNoEncontradoException) {
            codigo = CodigoErrorAplicacion.CAMPEON_NO_ENCONTRADO;
        } else if (excepcion instanceof ArchivoNoExistenteException) {
            codigo = CodigoErrorAplicacion.ARCHIVO_NO_EXISTE;
        } else if (excepcion instanceof ArchivoNoGuardadoException) {
            codigo = CodigoErrorAplicacion.ARCHIVO_NO_GUARDADO;
        } else if (excepcion instanceof IndiceFueraDeRangoException
                || excepcion instanceof IndiceNoValidoException) {
            codigo = CodigoErrorAplicacion.ARGUMENTO_INVALIDO;
        } else if (excepcion instanceof IllegalArgumentException) {
            codigo = CodigoErrorAplicacion.ARGUMENTO_INVALIDO;
        } else if (excepcion instanceof IllegalStateException) {
            codigo = CodigoErrorAplicacion.ESTADO_INVALIDO;
        }
        if (fallo == null && codigo != null) {
            fallo = new FalloAplicacion(codigo, excepcion);
        }
        return fallo;
    }

    private VistaPartida.Campeon crearVistaCampeon(Campeon campeon) {
        VistaPartida.Campeon vista = null;
        if (campeon != null) {
            List<String> objetos = new ArrayList<>();
            for (int indice = 0; indice < campeon.obtenerCantidadObjetos(); indice++) {
                Objeto objeto = campeon.obtenerObjeto(indice);
                objetos.add(objeto.obtenerNombre());
            }
            vista = new VistaPartida.Campeon(
                    campeon.obtenerNombre(),
                    campeon.obtenerAbreviatura(),
                    campeon.obtenerRareza().toString(),
                    campeon.obtenerRareza().obtenerCosto(),
                    campeon.obtenerEstrellas(),
                    campeon.obtenerVidaActual(),
                    obtenerNombreEstrellaGuardiana(campeon),
                    obtenerNombreTipo(campeon),
                    objetos);
        }
        return vista;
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
