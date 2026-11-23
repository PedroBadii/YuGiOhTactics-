package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.ResultadoRecorrido;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.sinergia.CalculadoraSinergias;
import org.ayed.tft.sinergia.CategoriaSinergia;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.sinergia.SinergiaConfigurada;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.habilidad.Habilidad;
import org.ayed.tft.tablero.Posicion;
import org.ayed.tft.tablero.Tablero;

/**
 * Combate entre los campeones desplegados sobre un tablero.
 * <p>
 * Al comenzar, los campeones de la mitad superior del tablero forman el bando
 * enemigo y los de la mitad inferior el bando aliado. Cada campeón conserva su
 * bando durante todo el combate, aunque se desplace a la otra mitad.
 * <p>
 * El combate avanza en ciclos discretos. Un campeón vuelve a actuar recién
 * cuando pasaron tantos ciclos como indica su cadencia, de modo que ningún
 * campeón puede quedar postergado indefinidamente.
 */
public class Combate {
    private final Tablero tablero;
    private final RNG rng;
    private final int ciclosMaximos;
    //uso una colaPrioridad ordenar los ataques
    private ColaPrioridad<TurnoCampeon> colaTurnos;
    private final VectorDinamico<TurnoCampeon> turnos;
    private final VectorDinamico<SinergiaActiva> sinergiasAliadas;
    private final VectorDinamico<SinergiaActiva> sinergiasEnemigas;
    private final VectorDinamico<String> eventos;
    private int cicloActual;
    private Resultado resultadoForzado;
    private boolean resultadoRegistrado;
    private boolean posicionesCapturadas;
    private final boolean restaurarPosicionesAlTerminar;

    /**
     * Constructor de Combate.
     * <p>
     * Todos los campeones del tablero quedan con la vida completa y sin maná, de
     * modo que el desgaste de un combate anterior no se arrastra al siguiente.
     *
     * @param tablero       Tablero con los campeones ya desplegados.
     *                      No puede ser nulo.
     * @param rng           Fuente de aleatoriedad del combate.
     *                      No puede ser nula.
     * @param ciclosMaximos Cantidad de ciclos tras los cuales el combate empata.
     *                      Debe ser mayor a cero.
     * @throws IllegalArgumentException si el tablero o la fuente de aleatoriedad son
     *                                  nulos o los ciclos no son mayores a cero.
     */
    public Combate(Tablero tablero, RNG rng, int ciclosMaximos) {
        this(tablero, rng, ciclosMaximos, new CalculadoraSinergias());
    }

    /**
     * Crea un combate que calcula las sinergias con las definiciones recibidas.
     *
     * @param tablero Tablero con los campeones ya desplegados.
     * @param rng Fuente de aleatoriedad del combate.
     * @param ciclosMaximos Cantidad de ciclos tras los cuales el combate empata.
     * @param calculadora Calculadora configurada. No puede ser nula.
     * @throws IllegalArgumentException si algún argumento es inválido.
     */
    public Combate(
            Tablero tablero,
            RNG rng,
            int ciclosMaximos,
            CalculadoraSinergias calculadora) {
        this(tablero, rng, ciclosMaximos, calculadora, true);
    }

    /**
     * Crea un combate indicando si las fichas deben volver a su casilla original
     * cuando termina. La partida usa {@code false} porque ya trabaja sobre un
     * tablero de combate separado del tablero de preparación.
     */
    public Combate(
            Tablero tablero,
            RNG rng,
            int ciclosMaximos,
            CalculadoraSinergias calculadora,
            boolean restaurarPosicionesAlTerminar) {
        if (tablero == null || rng == null || ciclosMaximos <= 0 || calculadora == null) {
            throw new IllegalArgumentException();
        }

        this.tablero = tablero;
        this.rng = rng;
        this.ciclosMaximos = ciclosMaximos;
        this.restaurarPosicionesAlTerminar = restaurarPosicionesAlTerminar;

        //creo el comparador de turnos para que los campeones ataquen
        Comparador<TurnoCampeon> comparadorTurnos = new Comparador<TurnoCampeon>() {
            @Override
            public int comparar(TurnoCampeon t1, TurnoCampeon t2) {
                int resultado;
                if (t1.proximoCiclo < t2.proximoCiclo) {
                    // INVERTIDO: Para que la Cola lo ponga arriba de todo (Max-Heap),
                    // le decimos que el número menor tiene MAYOR prioridad (1)
                    resultado = 1;
                } else if (t1.proximoCiclo > t2.proximoCiclo) {
                    resultado = -1;
                } else {
                    resultado = 0;  // Empate de turnos
                }
                return resultado;
            }
        };
        this.colaTurnos = new ColaPrioridad<>(comparadorTurnos);
        this.turnos = new VectorDinamico<>();
        this.eventos = new VectorDinamico<>();
        this.resultadoRegistrado = false;
        this.posicionesCapturadas = false;

        VectorDinamico<Campeon> aliados = new VectorDinamico<>();
        VectorDinamico<Campeon> enemigos = new VectorDinamico<>();
        int filas = tablero.obtenerFilas();
        int columnas = tablero.obtenerColumnas();
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                Campeon campeon = tablero.obtener(i, j);
                if (campeon != null) {
                    if (i >= filas / 2) {
                        aliados.agregar(campeon);
                    } else {
                        enemigos.agregar(campeon);
                    }
                }
            }
        }

        this.sinergiasAliadas = calculadora.calcular(aliados);
        this.sinergiasEnemigas = calculadora.calcular(enemigos);
        agregarTurnos(enemigos, false, this.sinergiasEnemigas);
        agregarTurnos(aliados, true, this.sinergiasAliadas);
    }

    private void agregarTurnos(
            VectorDinamico<Campeon> campeones,
            boolean esAliado,
            VectorDinamico<SinergiaActiva> sinergias) {
        for (int i = 0; i < campeones.tamanio(); i++) {
            Campeon campeon = campeones.obtener(i);
            int bonificacionVida = obtenerBonificacionTipo(sinergias, Estadistica.VIDA);
            campeon.reiniciar(bonificacionVida);
            int cadencia = obtenerEstadisticaEnCombate(
                    campeon, Estadistica.CADENCIA, sinergias);
            TurnoCampeon turno = new TurnoCampeon(campeon, esAliado, cadencia);
            this.turnos.agregar(turno);
            this.colaTurnos.agregar(turno);
            registrarContribucionesTipo(
                    turno,
                    Estadistica.VIDA,
                    " al inicio; vida máxima " + campeon.obtenerEstadistica(
                            Estadistica.VIDA, bonificacionVida));
            registrarContribucionesTipo(
                    turno,
                    Estadistica.CADENCIA,
                    " al inicio; intervalo de " + describirCiclos(cadencia));
        }
    }

    /**
     * Obtiene una copia de los eventos registrados durante este combate.
     *
     * @return los eventos en orden cronológico.
     */
    public VectorDinamico<String> obtenerEventosDesde(int indice) {
        if (indice < 0 || indice > this.eventos.tamanio()) {
            throw new IllegalArgumentException();
        }
        VectorDinamico<String> copia = new VectorDinamico<>();
        for (int i = indice; i < this.eventos.tamanio(); i++) {
            copia.agregar(this.eventos.obtener(i));
        }
        return copia;
    }

    /**
     * Obtiene el valor de una estadística durante este combate, incluyendo las
     * bonificaciones activas del bando del campeón.
     *
     * @param campeon Campeón que participa en este combate.
     *                No puede ser nulo ni ajeno al combate.
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor efectivo durante el combate.
     * @throws IllegalArgumentException si el campeón o la estadística no son válidos.
     */
    public int obtenerEstadisticaEfectiva(Campeon campeon, Estadistica estadistica) {
        if (campeon == null || estadistica == null) {
            throw new IllegalArgumentException();
        }
        TurnoCampeon turno = obtenerTurno(campeon);
        int estadisticaEfectiva = obtenerEstadisticaEnCombate(
                campeon, estadistica, obtenerSinergias(turno));
        return estadisticaEfectiva;
    }

    /**
     * Fuerza la victoria del bando original del campeón.
     *
     * @param campeon Campeón cuyo bando gana. No puede ser nulo, ajeno al combate
     *                ni estar derrotado.
     * @throws IllegalArgumentException si el campeón es nulo o ajeno al combate.
     * @throws IllegalStateException si el campeón fue derrotado.
     */
    public void forzarVictoria(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException();
        }
        TurnoCampeon turno = obtenerTurno(campeon);
        if (!campeon.estaVivo()) {
            throw new IllegalStateException();
        }
        if (this.resultadoForzado == null) {
            if (turno.esAliado) {
                this.resultadoForzado = Resultado.GANAN_ALIADOS;
            } else {
                this.resultadoForzado = Resultado.GANAN_ENEMIGOS;
            }
            registrarEvento(
                    "La habilidad de " + campeon.obtenerNombre()
                            + " fuerza la victoria de "
                            + (turno.esAliado ? "los aliados." : "los enemigos."));
        }
    }

    /**
     * Aumenta el maná de todos los campeones vivos del bando original del lanzador,
     * incluido el lanzador.
     *
     * @param lanzador Campeón cuyo bando recibe el maná. No puede ser nulo ni ajeno
     *                 al combate.
     * @param cantidad Maná que se agrega a cada aliado. No puede ser negativo.
     * @throws IllegalArgumentException si el lanzador es nulo o ajeno al combate,
     *                                  o la cantidad es negativa.
     * @throws IllegalStateException si el lanzador fue derrotado.
     */
    public void aumentarManaAliados(Campeon lanzador, int cantidad) {
        if (lanzador == null || cantidad < 0) {
            throw new IllegalArgumentException();
        }
        TurnoCampeon turnoLanzador = obtenerTurno(lanzador);
        if (!lanzador.estaVivo()) {
            throw new IllegalStateException();
        }
        for (int i = 0; i < turnos.tamanio(); i++) {
            TurnoCampeon turno = turnos.obtener(i);
            if (turno.esAliado == turnoLanzador.esAliado && turno.campeon.estaVivo()) {
                int manaMaximo = obtenerEstadisticaEfectiva(
                        turno.campeon, Estadistica.MANA_MAXIMO);
                turno.campeon.aumentarMana(cantidad, manaMaximo);
            }
        }
    }

    /**
     * Inflige daño fijo a todos los campeones vivos del bando contrario.
     *
     * @param lanzador Campeón que determina el bando atacante. No puede ser nulo ni
     *                 ajeno al combate.
     * @param danio Daño aplicado a cada enemigo. Debe ser mayor a cero.
     * @throws IllegalArgumentException si algún argumento no es válido.
     * @throws IllegalStateException si el lanzador fue derrotado.
     */
    public void infligirDanioAEnemigos(Campeon lanzador, int danio) {
        if (lanzador == null || danio <= 0) {
            throw new IllegalArgumentException();
        }
        TurnoCampeon turnoLanzador = obtenerTurno(lanzador);
        if (!lanzador.estaVivo()) {
            throw new IllegalStateException();
        }
        for (int i = 0; i < turnos.tamanio(); i++) {
            TurnoCampeon turno = turnos.obtener(i);
            if (turno.esAliado != turnoLanzador.esAliado && turno.campeon.estaVivo()) {
                turno.campeon.recibirDanio(danio);
            }
        }
    }

    /**
     * Busca el aliado vivo más cercano al campeón, excluyéndolo a él mismo.
     * <p>
     * La distancia se mide por el camino transitable hasta una casilla
     * ortogonalmente adyacente. Si hay empate, se elige al aliado con menos vida actual;
     * si persiste, se conserva el primero encontrado en el orden del tablero.
     *
     * @param campeon Campeón cuyo aliado se busca. No puede ser nulo ni ajeno al combate.
     * @return el aliado más cercano, o null si no hay otro aliado vivo alcanzable.
     * @throws IllegalArgumentException si el campeón es nulo o ajeno al combate.
     */
    public Campeon obtenerAliadoMasCercano(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException();
        }
        TurnoCampeon turnoLanzador = obtenerTurno(campeon);
        Posicion origen = tablero.obtenerPosicion(campeon);
        Grafo<Posicion> grafo = tablero.construirGrafo(origen);
        int capacidadMaxima = tablero.obtenerFilas() * tablero.obtenerColumnas();
        ResultadoRecorrido<Posicion> recorrido =
                grafo.recorrerEnAnchura(origen, capacidadMaxima);

        Campeon aliadoMasCercano = null;
        int distanciaMinima = Integer.MAX_VALUE;
        int vidaMinima = Integer.MAX_VALUE;
        for (int i = 0; i < turnos.tamanio(); i++) {
            TurnoCampeon turno = turnos.obtener(i);
            if (turno.esAliado == turnoLanzador.esAliado
                    && turno.campeon != campeon
                    && turno.campeon.estaVivo()) {
                Posicion posicionAliado = tablero.obtenerPosicion(turno.campeon);
                Posicion casillaAdyacente = obtenerCasillaDeAtaqueMasCercana(
                        origen, posicionAliado, 1, recorrido);
                if (casillaAdyacente != null) {
                    int distancia = recorrido.obtenerDistancia(casillaAdyacente);
                    int vidaActual = turno.campeon.obtenerVidaActual();
                    if (distancia < distanciaMinima
                            || (distancia == distanciaMinima && vidaActual < vidaMinima)) {
                        distanciaMinima = distancia;
                        vidaMinima = vidaActual;
                        aliadoMasCercano = turno.campeon;
                    }
                }
            }
        }
        return aliadoMasCercano;
    }

    private TurnoCampeon obtenerTurno(Campeon campeon) {
        TurnoCampeon turnoBuscado = null;
        for (int i = 0; i < this.turnos.tamanio(); i++) {
            TurnoCampeon turno = this.turnos.obtener(i);
            if (turno.campeon == campeon) {
                turnoBuscado = turno;
            }
        }
        if (turnoBuscado == null) {
            throw new IllegalArgumentException();
        }
        return turnoBuscado;
    }

    private VectorDinamico<SinergiaActiva> obtenerSinergias(TurnoCampeon turno) {
        VectorDinamico<SinergiaActiva> sinergias;
        if (turno.esAliado) {
            sinergias = this.sinergiasAliadas;
        } else {
            sinergias = this.sinergiasEnemigas;
        }
        return sinergias;
    }

    private int obtenerEstadisticaEnCombate(
            Campeon campeon,
            Estadistica estadistica,
            VectorDinamico<SinergiaActiva> sinergias) {
        int bonificacion = obtenerBonificacionTipo(sinergias, estadistica);
        return campeon.obtenerEstadistica(estadistica, bonificacion);
    }

    private int obtenerBonificacionTipo(
            VectorDinamico<SinergiaActiva> sinergias,
            Estadistica estadistica) {
        int bonificacion = 0;
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaActiva activa = sinergias.obtener(i);
            Sinergia sinergia = activa.obtenerSinergia();
            boolean esTipo = sinergia instanceof Tipo
                    || (sinergia instanceof SinergiaConfigurada configurada
                            && configurada.obtenerCategoria() == CategoriaSinergia.TIPO);
            if (esTipo
                    && activa.obtenerEstadisticaBonificada() == estadistica) {
                bonificacion += activa.obtenerBonificacion();
            }
        }
        return bonificacion;
    }

    private int obtenerBonificacionEstrella(
            TurnoCampeon atacante,
            Campeon objetivo) {
        int bonificacion = 0;
        String identificadorEstrellaAtacante =
                obtenerIdentificadorEstrella(atacante.campeon);
        String identificadorEstrellaObjetivo = obtenerIdentificadorEstrella(objetivo);
        VectorDinamico<SinergiaActiva> sinergias = obtenerSinergias(atacante);
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaActiva activa = sinergias.obtener(i);
            Sinergia sinergia = activa.obtenerSinergia();
            boolean esEstrella = sinergia instanceof EstrellaGuardiana
                    || (sinergia instanceof SinergiaConfigurada configurada
                            && configurada.obtenerCategoria()
                                    == CategoriaSinergia.ESTRELLA_GUARDIANA);
            boolean esLaEstrellaDelAtacante = esEstrella
                    && obtenerIdentificador(sinergia).equals(identificadorEstrellaAtacante);
            boolean tieneVentaja;
            if (sinergia instanceof EstrellaGuardiana estrella) {
                tieneVentaja = estrella.obtenerEstrellaDebil().name()
                        .equals(identificadorEstrellaObjetivo);
            } else if (sinergia instanceof SinergiaConfigurada configurada) {
                tieneVentaja = configurada.obtenerVentajaContra()
                        .equals(identificadorEstrellaObjetivo);
            } else {
                tieneVentaja = false;
            }
            if (esLaEstrellaDelAtacante && tieneVentaja) {
                bonificacion = activa.obtenerBonificacion();
            }
        }
        return bonificacion;
    }

    private String obtenerIdentificadorEstrella(Campeon campeon) {
        String identificador = "";
        VectorDinamico<Sinergia> sinergias = campeon.obtenerSinergias();
        for (int i = 0; i < sinergias.tamanio(); i++) {
            Sinergia sinergia = sinergias.obtener(i);
            boolean esEstrella = sinergia instanceof EstrellaGuardiana
                    || (sinergia instanceof SinergiaConfigurada configurada
                            && configurada.obtenerCategoria()
                                    == CategoriaSinergia.ESTRELLA_GUARDIANA);
            if (esEstrella) {
                identificador = obtenerIdentificador(sinergia);
            }
        }
        return identificador;
    }

    private String obtenerIdentificador(Sinergia sinergia) {
        String identificador;
        if (sinergia instanceof SinergiaConfigurada configurada) {
            identificador = configurada.obtenerIdentificador();
        } else if (sinergia instanceof EstrellaGuardiana estrella) {
            identificador = estrella.name();
        } else if (sinergia instanceof Tipo tipo) {
            identificador = tipo.name();
        } else {
            identificador = sinergia.obtenerNombre();
        }
        return identificador;
    }

    /**
     * Avanza el combate un ciclo.
     * <p>
     * Resuelve las acciones de todos los campeones que deban actuar en ese
     * instante. No tiene efecto si el combate ya terminó.
     */
    public void avanzar() {
        if (!this.posicionesCapturadas) {
            capturarPosicionesIniciales();
            this.posicionesCapturadas = true;
        }
        if (obtenerResultado() == Resultado.EN_CURSO) {
            VectorDinamico<TurnoCampeon> atacaronEsteCiclo = new VectorDinamico<>();

            while (!colaTurnos.vacio()
                    && colaTurnos.siguiente().proximoCiclo <= cicloActual
                    && this.resultadoForzado == null) {
                TurnoCampeon campeonConTurno = colaTurnos.eliminar();
                Campeon atacante = campeonConTurno.campeon;

                if (atacante.estaVivo()) {
                    ejecutarAccion(campeonConTurno);
                    int cadencia = obtenerEstadisticaEnCombate(
                            atacante,
                            Estadistica.CADENCIA,
                            obtenerSinergias(campeonConTurno));
                    registrarContribucionesTipo(
                            campeonConTurno,
                            Estadistica.CADENCIA,
                            " al próximo turno (" + describirCiclos(cadencia) + ")");
                    campeonConTurno.proximoCiclo = cicloActual + cadencia;
                    atacaronEsteCiclo.agregar(campeonConTurno);
                }
            }

            for (int i = 0;
                    i < atacaronEsteCiclo.tamanio() && this.resultadoForzado == null;
                    i++) {
                TurnoCampeon turno = atacaronEsteCiclo.obtener(i);
                if (turno.campeon.estaVivo()) {
                    colaTurnos.agregar(turno);
                }
            }

            cicloActual++;
        }
        registrarResultadoSiTermino();
    }

    /**
     * Obtiene el estado en el que se encuentra el combate.
     *
     * @return EN_CURSO mientras queden campeones vivos en ambos bandos y no se
     *         hayan agotado los ciclos; GANAN_ALIADOS o GANAN_ENEMIGOS cuando un
     *         bando se quedó sin campeones vivos; EMPATE si se agotaron los ciclos.
     */
    public Resultado obtenerResultado() {
        Resultado resultado;
        if (this.resultadoForzado != null) {
            resultado = this.resultadoForzado;
        } else {
            int aliadosVivos = 0;
            int enemigosVivos = 0;
            for (int i = 0; i < turnos.tamanio(); i++) {
                TurnoCampeon turno = turnos.obtener(i);
                if (turno.campeon.estaVivo()) {
                    if (turno.esAliado) {
                        aliadosVivos++;
                    } else {
                        enemigosVivos++;
                    }
                }
            }

            resultado = Resultado.EN_CURSO;
            if ((aliadosVivos == 0 && enemigosVivos == 0) || cicloActual >= ciclosMaximos) {
                resultado = Resultado.EMPATE;
            } else if (enemigosVivos == 0) {
                resultado = Resultado.GANAN_ALIADOS;
            } else if (aliadosVivos == 0) {
                resultado = Resultado.GANAN_ENEMIGOS;
            }
        }
        return resultado;
    }

    //clase solo para usar los campeones en el constructor de combate y en avanzar
    private class TurnoCampeon {
        private final Campeon campeon;
        private final boolean esAliado;
        private Posicion posicionInicial;
        private int proximoCiclo;
        private Campeon objetivo;

        /**
         * Constructor de TurnoCampeon.
         *
         * @param campeon      Campeón que tendrá el turno.
         * @param esAliado     true si el campeón pertenece al bando aliado.
         * @param proximoCiclo Ciclo en el que le corresponde actuar.
         */
        private TurnoCampeon(Campeon campeon, boolean esAliado, int proximoCiclo) {
            this.campeon = campeon;
            this.esAliado = esAliado;
            this.proximoCiclo = proximoCiclo;
        }
    }

    private void ejecutarAccion(TurnoCampeon turno) {
        Campeon atacante = turno.campeon;
        Posicion origen = tablero.obtenerPosicion(atacante);
        Grafo<Posicion> grafo = tablero.construirGrafo(origen);
        int capacidadMaxima = tablero.obtenerFilas() * tablero.obtenerColumnas();
        ResultadoRecorrido<Posicion> recorrido =
                grafo.recorrerEnAnchura(origen, capacidadMaxima);
        Campeon objetivo = obtenerObjetivoDelTurno(turno, origen, recorrido);
        VectorDinamico<SinergiaActiva> sinergias = obtenerSinergias(turno);

        if (objetivo != null) {
            Posicion posicionObjetivo = tablero.obtenerPosicion(objetivo);
            int rango = obtenerEstadisticaEnCombate(atacante, Estadistica.RANGO, sinergias);
            registrarContribucionesTipo(
                    turno, Estadistica.RANGO, " al rango de ataque contra " + objetivo.obtenerNombre());
            int distanciaManhattan = calcularDistanciaManhattan(origen, posicionObjetivo);
            if (distanciaManhattan <= rango) {
                int bonificacionDanio =
                        obtenerBonificacionTipo(sinergias, Estadistica.DANIO)
                                + obtenerBonificacionEstrella(turno, objetivo);
                int bonificacionMana =
                        obtenerBonificacionTipo(sinergias, Estadistica.MANA_POR_ATAQUE);
                registrarContribucionesTipo(
                        turno, Estadistica.DANIO, " en el ataque contra " + objetivo.obtenerNombre());
                registrarContribucionEstrella(turno, objetivo);
                registrarContribucionesTipo(
                        turno, Estadistica.MANA_POR_ATAQUE, " al maná ganado por atacar");
                int vidaObjetivoAntes = objetivo.obtenerVidaActual();
                int manaAtacanteAntes = atacante.obtenerMana();
                atacante.atacar(objetivo, rng, bonificacionDanio, bonificacionMana);
                int danioReal = vidaObjetivoAntes - objetivo.obtenerVidaActual();
                registrarEvento(
                        "Ciclo " + (cicloActual + 1) + ": "
                                + atacante.obtenerNombre() + " ataca a "
                                + objetivo.obtenerNombre() + " e inflige "
                                + danioReal + " de daño (PV "
                                + objetivo.obtenerVidaActual() + "/"
                                + obtenerEstadisticaEfectiva(objetivo, Estadistica.VIDA) + ").");
                registrarDerrotaSiCorresponde(objetivo, vidaObjetivoAntes);
                registrarCambioMana(atacante, manaAtacanteAntes, "por atacar");
                lanzarHabilidadSiCorresponde(turno, objetivo);
            } else {
                Posicion casillaDeAtaque = obtenerCasillaDeAtaqueMasCercana(
                        origen, posicionObjetivo, rango, recorrido);
                if (casillaDeAtaque != null) {
                    VectorDinamico<Posicion> camino =
                            recorrido.obtenerCaminoHasta(casillaDeAtaque);
                    if (camino.tamanio() > 1) {
                        Posicion siguientePaso = camino.obtener(1);
                        tablero.mover(
                                origen.obtenerFila(),
                                origen.obtenerColumna(),
                                siguientePaso.obtenerFila(),
                                siguientePaso.obtenerColumna());
                        registrarEvento(
                                "Ciclo " + (cicloActual + 1) + ": "
                                        + atacante.obtenerNombre() + " se mueve de "
                                        + describirPosicion(origen) + " a "
                                        + describirPosicion(siguientePaso)
                                        + " para acercarse a " + objetivo.obtenerNombre() + ".");
                    }
                } else {
                    registrarEvento(
                            "Ciclo " + (cicloActual + 1) + ": "
                                    + atacante.obtenerNombre() + " no puede llegar a "
                                    + objetivo.obtenerNombre() + "; no hay camino transitable.");
                }
            }
        }
    }

    private void lanzarHabilidadSiCorresponde(TurnoCampeon turno, Campeon objetivo) {
        Campeon lanzador = turno.campeon;
        if (!lanzador.tieneHabilidadAsignada()) {
            return;
        }
        int manaMaximo = obtenerEstadisticaEfectiva(lanzador, Estadistica.MANA_MAXIMO);
        if (lanzador.obtenerMana() >= manaMaximo) {
            Habilidad habilidad = lanzador.obtenerHabilidad();
            if (!habilidad.requiereObjetivo() || (objetivo != null && objetivo.estaVivo())) {
                VectorDinamico<EstadoCampeon> estadosAntes = capturarEstados();
                Resultado resultadoAntes = obtenerResultado();
                String nombreHabilidad = obtenerNombreHabilidad(habilidad);
                registrarContribucionesTipo(
                        turno,
                        Estadistica.MANA_MAXIMO,
                        " al umbral de lanzamiento (" + manaMaximo + ")");
                registrarEvento(
                        "Ciclo " + (cicloActual + 1) + ": "
                                + lanzador.obtenerNombre() + " lanza "
                                + nombreHabilidad
                                + (objetivo == null
                                        ? " (sin objetivo único)."
                                        : " contra " + objetivo.obtenerNombre() + "."));
                habilidad.ejecutar(lanzador, objetivo, this);
                boolean huboCambios = registrarCambiosHabilidad(
                        estadosAntes, lanzador, nombreHabilidad);
                if (!huboCambios && resultadoAntes == obtenerResultado()) {
                    registrarEvento(
                            "Ciclo " + (cicloActual + 1) + ": "
                                    + nombreHabilidad + " no produjo cambios visibles.");
                }
                int manaAntesDeReiniciar = lanzador.obtenerMana();
                lanzador.reiniciarMana();
                registrarCambioMana(
                        lanzador, manaAntesDeReiniciar, "al lanzar " + nombreHabilidad);
            }
        }
    }

    private VectorDinamico<EstadoCampeon> capturarEstados() {
        VectorDinamico<EstadoCampeon> estados = new VectorDinamico<>();
        for (int i = 0; i < this.turnos.tamanio(); i++) {
            Campeon campeon = this.turnos.obtener(i).campeon;
            estados.agregar(new EstadoCampeon(
                    campeon, campeon.obtenerVidaActual(), campeon.obtenerMana()));
        }
        return estados;
    }

    private boolean registrarCambiosHabilidad(
            VectorDinamico<EstadoCampeon> estadosAntes,
            Campeon lanzador,
            String nombreHabilidad) {
        boolean huboCambios = false;
        for (int i = 0; i < estadosAntes.tamanio(); i++) {
            EstadoCampeon estado = estadosAntes.obtener(i);
            Campeon afectado = estado.campeon;
            int vidaActual = afectado.obtenerVidaActual();
            if (vidaActual != estado.vida) {
                huboCambios = true;
                if (vidaActual < estado.vida) {
                    registrarEvento(
                            "Ciclo " + (cicloActual + 1) + ": "
                                    + nombreHabilidad + " de " + lanzador.obtenerNombre()
                                    + " inflige " + (estado.vida - vidaActual)
                                    + " de daño a " + afectado.obtenerNombre()
                                    + " (PV " + vidaActual + "/"
                                    + obtenerEstadisticaEfectiva(afectado, Estadistica.VIDA) + ").");
                } else {
                    registrarEvento(
                            "Ciclo " + (cicloActual + 1) + ": "
                                    + nombreHabilidad + " de " + lanzador.obtenerNombre()
                                    + " cura " + (vidaActual - estado.vida)
                                    + " PV a " + afectado.obtenerNombre()
                                    + " (PV " + vidaActual + "/"
                                    + obtenerEstadisticaEfectiva(afectado, Estadistica.VIDA) + ").");
                }
                registrarDerrotaSiCorresponde(afectado, estado.vida);
            }
            int manaActual = afectado.obtenerMana();
            if (manaActual != estado.mana) {
                huboCambios = true;
                registrarCambioMana(afectado, estado.mana, "por " + nombreHabilidad);
            }
        }
        return huboCambios;
    }

    private void registrarCambioMana(Campeon campeon, int manaAnterior, String motivo) {
        int manaActual = campeon.obtenerMana();
        int diferencia = manaActual - manaAnterior;
        if (diferencia > 0) {
            registrarEvento(
                    "Ciclo " + (cicloActual + 1) + ": "
                            + campeon.obtenerNombre() + " gana " + diferencia
                            + " de maná " + motivo + " ("
                            + manaActual + "/"
                            + obtenerEstadisticaEfectiva(campeon, Estadistica.MANA_MAXIMO) + ").");
        } else if (diferencia < 0) {
            registrarEvento(
                    "Ciclo " + (cicloActual + 1) + ": "
                            + campeon.obtenerNombre() + " pierde " + (-diferencia)
                            + " de maná " + motivo + " ("
                            + manaActual + "/"
                            + obtenerEstadisticaEfectiva(campeon, Estadistica.MANA_MAXIMO) + ").");
        }
    }

    private void registrarDerrotaSiCorresponde(Campeon campeon, int vidaAnterior) {
        if (vidaAnterior > 0 && !campeon.estaVivo()) {
            registrarEvento(
                    "Ciclo " + (cicloActual + 1) + ": "
                            + campeon.obtenerNombre() + " fue derrotado.");
        }
    }

    private void registrarContribucionesTipo(
            TurnoCampeon turno,
            Estadistica estadistica,
            String contexto) {
        VectorDinamico<SinergiaActiva> sinergias = obtenerSinergias(turno);
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaActiva activa = sinergias.obtener(i);
            Sinergia sinergia = activa.obtenerSinergia();
            int bonificacion = activa.obtenerBonificacion();
            boolean esTipo = sinergia instanceof Tipo
                    || (sinergia instanceof SinergiaConfigurada configurada
                            && configurada.obtenerCategoria() == CategoriaSinergia.TIPO);
            if (esTipo && activa.obtenerEstadisticaBonificada() == estadistica
                    && bonificacion != 0) {
                registrarEvento(
                        "Sinergia " + activa.obtenerNombre() + " aporta "
                                + formatearBonificacion(bonificacion) + " " + estadistica
                                + " a " + turno.campeon.obtenerNombre() + contexto + ".");
            }
        }
    }

    private void registrarContribucionEstrella(TurnoCampeon turno, Campeon objetivo) {
        String estrellaAtacante = obtenerIdentificadorEstrella(turno.campeon);
        String estrellaObjetivo = obtenerIdentificadorEstrella(objetivo);
        VectorDinamico<SinergiaActiva> sinergias = obtenerSinergias(turno);
        for (int i = 0; i < sinergias.tamanio(); i++) {
            SinergiaActiva activa = sinergias.obtener(i);
            Sinergia sinergia = activa.obtenerSinergia();
            int bonificacion = activa.obtenerBonificacion();
            if (esSinergiaEstrella(sinergia)
                    && obtenerIdentificador(sinergia).equals(estrellaAtacante)
                    && tieneVentajaContra(sinergia, estrellaObjetivo)
                    && bonificacion != 0) {
                registrarEvento(
                        "Sinergia " + activa.obtenerNombre() + " aporta "
                                + formatearBonificacion(bonificacion) + " DANIO a "
                                + turno.campeon.obtenerNombre() + " contra "
                                + objetivo.obtenerNombre() + ".");
            }
        }
    }

    private boolean esSinergiaEstrella(Sinergia sinergia) {
        boolean esEstrella = sinergia instanceof EstrellaGuardiana
                || (sinergia instanceof SinergiaConfigurada configurada
                        && configurada.obtenerCategoria()
                                == CategoriaSinergia.ESTRELLA_GUARDIANA);
        return esEstrella;
    }

    private boolean tieneVentajaContra(Sinergia sinergia, String identificadorObjetivo) {
        boolean tieneVentaja;
        if (sinergia instanceof EstrellaGuardiana estrella) {
            tieneVentaja = estrella.obtenerEstrellaDebil().name().equals(identificadorObjetivo);
        } else if (sinergia instanceof SinergiaConfigurada configurada) {
            tieneVentaja = configurada.obtenerVentajaContra().equals(identificadorObjetivo);
        } else {
            tieneVentaja = false;
        }
        return tieneVentaja;
    }

    private String obtenerNombreHabilidad(Habilidad habilidad) {
        String nombre;
        switch (habilidad.getClass().getSimpleName()) {
            case "HabilidadDanioDirecto" -> nombre = "Daño directo";
            case "HabilidadDrenaje" -> nombre = "Drenaje";
            case "HabilidadCuracionPropia" -> nombre = "Curación propia";
            case "HabilidadCuracionAliado" -> nombre = "Curación de aliado";
            case "HabilidadAumentoManaAliados" -> nombre = "Aumento de maná a aliados";
            case "HabilidadOndaExpansiva" -> nombre = "Onda expansiva";
            case "HabilidadEjecucion" -> nombre = "Ejecución";
            case "HabilidadInterrupcion" -> nombre = "Interrupción";
            case "HabilidadManifestacionExodia" -> nombre = "Manifestación de Exodia";
            default -> {
                nombre = habilidad.getClass().getSimpleName().replaceFirst("^Habilidad", "");
                nombre = nombre.replaceAll("(?<=[a-z])(?=[A-Z])", " ");
            }
        }
        return nombre;
    }

    private String describirCiclos(int cantidad) {
        String unidad = cantidad == 1 ? " ciclo" : " ciclos";
        String descripcion = cantidad + unidad;
        return descripcion;
    }

    private String describirPosicion(Posicion posicion) {
        String descripcion = "(" + posicion.obtenerFila() + ", "
                + posicion.obtenerColumna() + ")";
        return descripcion;
    }

    private String formatearBonificacion(int bonificacion) {
        String signo = bonificacion > 0 ? "+" : "";
        String descripcion = signo + bonificacion;
        return descripcion;
    }

    private void registrarEvento(String evento) {
        this.eventos.agregar(evento);
    }

    private void registrarResultadoSiTermino() {
        Resultado resultado = obtenerResultado();
        if (resultado != Resultado.EN_CURSO && !this.resultadoRegistrado) {
            registrarEvento(describirResultado(resultado));
            this.resultadoRegistrado = true;
            if (this.restaurarPosicionesAlTerminar) {
                restaurarPosiciones();
            }
        }
    }

    private void capturarPosicionesIniciales() {
        for (int i = 0; i < this.turnos.tamanio(); i++) {
            TurnoCampeon turno = this.turnos.obtener(i);
            turno.posicionInicial = tablero.obtenerPosicion(turno.campeon);
        }
    }

    private void restaurarPosiciones() {
        for (int i = 0; i < this.turnos.tamanio(); i++) {
            Campeon campeon = this.turnos.obtener(i).campeon;
            Posicion actual = tablero.obtenerPosicion(campeon);
            if (actual != null) {
                tablero.quitar(actual.obtenerFila(), actual.obtenerColumna());
            }
        }
        for (int i = 0; i < this.turnos.tamanio(); i++) {
            TurnoCampeon turno = this.turnos.obtener(i);
            Posicion inicial = turno.posicionInicial;
            if (inicial != null) {
                tablero.colocar(
                        inicial.obtenerFila(),
                        inicial.obtenerColumna(),
                        turno.campeon);
            }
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

    private Campeon obtenerObjetivoDelTurno(
            TurnoCampeon turno,
            Posicion origen,
            ResultadoRecorrido<Posicion> recorrido) {
        Campeon objetivo = turno.objetivo;
        if (objetivo == null || !objetivo.estaVivo()) {
            objetivo = buscarObjetivoMasCercano(turno, origen, recorrido);
            turno.objetivo = objetivo;
        }
        return objetivo;
    }

    private Campeon buscarObjetivoMasCercano(
            TurnoCampeon turnoAtacante,
            Posicion origen,
            ResultadoRecorrido<Posicion> recorrido) {
        Campeon objetivoMasCercano = null;
        Campeon objetivoSinCaminoMasCercano = null;
        int distanciaMinima = Integer.MAX_VALUE;
        int distanciaManhattanMinima = Integer.MAX_VALUE;
        int rango = obtenerEstadisticaEnCombate(
                turnoAtacante.campeon,
                Estadistica.RANGO,
                obtenerSinergias(turnoAtacante));

        for (int i = 0; i < turnos.tamanio(); i++) {
            TurnoCampeon turno = turnos.obtener(i);
            if (turno.esAliado != turnoAtacante.esAliado && turno.campeon.estaVivo()) {
                Posicion posicionObjetivo = tablero.obtenerPosicion(turno.campeon);
                Posicion casillaDeAtaque = obtenerCasillaDeAtaqueMasCercana(
                        origen, posicionObjetivo, rango, recorrido);

                if (casillaDeAtaque != null) {
                    int distancia = recorrido.obtenerDistancia(casillaDeAtaque);
                    if (distancia < distanciaMinima) {
                        distanciaMinima = distancia;
                        objetivoMasCercano = turno.campeon;
                    }
                } else {
                    int distanciaManhattan =
                            calcularDistanciaManhattan(origen, posicionObjetivo);
                    if (distanciaManhattan < distanciaManhattanMinima) {
                        distanciaManhattanMinima = distanciaManhattan;
                        objetivoSinCaminoMasCercano = turno.campeon;
                    }
                }
            }
        }

        if (objetivoMasCercano == null) {
            objetivoMasCercano = objetivoSinCaminoMasCercano;
        }
        return objetivoMasCercano;
    }

    private Posicion obtenerCasillaDeAtaqueMasCercana(
            Posicion origen,
            Posicion posicionObjetivo,
            int rango,
            ResultadoRecorrido<Posicion> recorrido) {
        Posicion casillaMasCercana = null;
        int distanciaMinima = Integer.MAX_VALUE;
        int rangoRecortado = Math.min(rango, tablero.obtenerFilas() + tablero.obtenerColumnas());
        int filaMinima = Math.max(0, posicionObjetivo.obtenerFila() - rangoRecortado);
        int filaMaxima = Math.min(
                tablero.obtenerFilas() - 1, posicionObjetivo.obtenerFila() + rangoRecortado);

        for (int fila = filaMinima; fila <= filaMaxima; fila++) {
            int distanciaFila = Math.abs(fila - posicionObjetivo.obtenerFila());
            int rangoColumna = rangoRecortado - distanciaFila;
            int columnaMinima = Math.max(
                    0, posicionObjetivo.obtenerColumna() - rangoColumna);
            int columnaMaxima = Math.min(
                    tablero.obtenerColumnas() - 1,
                    posicionObjetivo.obtenerColumna() + rangoColumna);

            for (int columna = columnaMinima; columna <= columnaMaxima; columna++) {
                Posicion candidata = new Posicion(fila, columna);
                if (candidata.equals(origen) || tablero.obtener(fila, columna) == null) {
                    int distancia = recorrido.obtenerDistancia(candidata);
                    if (distancia >= 0 && distancia < distanciaMinima) {
                        distanciaMinima = distancia;
                        casillaMasCercana = candidata;
                    }
                }
            }
        }
        return casillaMasCercana;
    }

    private int calcularDistanciaManhattan(Posicion origen, Posicion destino) {
        int distanciaFila = Math.abs(origen.obtenerFila() - destino.obtenerFila());
        int distanciaColumna = Math.abs(origen.obtenerColumna() - destino.obtenerColumna());
        int distancia = distanciaFila + distanciaColumna;
        return distancia;
    }

    private static class EstadoCampeon {
        private final Campeon campeon;
        private final int vida;
        private final int mana;

        private EstadoCampeon(Campeon campeon, int vida, int mana) {
            this.campeon = campeon;
            this.vida = vida;
            this.mana = mana;
        }
    }

}