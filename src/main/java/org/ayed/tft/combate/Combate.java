package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.ResultadoRecorrido;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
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
    private int cicloActual;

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
     *                                  nulos, o los ciclos no son mayores a cero.
     */
    public Combate(Tablero tablero, RNG rng, int ciclosMaximos) {
        if (tablero == null || rng == null || ciclosMaximos <= 0) {
            throw new IllegalArgumentException();
        }

        this.tablero = tablero;
        this.rng = rng;
        this.ciclosMaximos = ciclosMaximos;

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
        colaTurnos = new ColaPrioridad<>(comparadorTurnos);
        turnos = new VectorDinamico<>();

        int filas = tablero.obtenerFilas();;
        int columnas = tablero.obtenerColumnas();

        for (int i = 0; i<filas; i++) {

            boolean esAliado = false;
            if (i >= filas / 2) {
                esAliado = true;
            }

            for (int j = 0; j < columnas;j++) {
                Campeon campeonActual = tablero.obtener(i,j);

                if (campeonActual != null) {
                    campeonActual.reiniciar();

                    int cadencia = campeonActual.obtenerEstadistica(Estadistica.CADENCIA);

                    TurnoCampeon turno = new TurnoCampeon(campeonActual, esAliado, cadencia);
                    turnos.agregar(turno);
                    this.colaTurnos.agregar(turno);
                }
            }
        }
    }

    /**
     * Avanza el combate un ciclo.
     * <p>
     * Resuelve las acciones de todos los campeones que deban actuar en ese
     * instante. No tiene efecto si el combate ya terminó.
     */
    public void avanzar() {
        if (obtenerResultado() == Resultado.EN_CURSO) {
            VectorDinamico<TurnoCampeon> atacaronEsteCiclo = new VectorDinamico<>();

            while (!colaTurnos.vacio() && colaTurnos.siguiente().proximoCiclo <= cicloActual) {
                TurnoCampeon campeonConTurno = colaTurnos.eliminar();
                Campeon atacante = campeonConTurno.campeon;

                if (atacante.estaVivo()) {
                    ejecutarAccion(campeonConTurno);
                    int cadencia = atacante.obtenerEstadistica(Estadistica.CADENCIA);
                    campeonConTurno.proximoCiclo = cicloActual + cadencia;
                    atacaronEsteCiclo.agregar(campeonConTurno);
                }
            }

            for (int i = 0; i < atacaronEsteCiclo.tamanio(); i++) {
                TurnoCampeon turno = atacaronEsteCiclo.obtener(i);
                if (turno.campeon.estaVivo()) {
                    colaTurnos.agregar(turno);
                }
            }

            cicloActual++;
        }
    }

    /**
     * Obtiene el estado en el que se encuentra el combate.
     *
     * @return EN_CURSO mientras queden campeones vivos en ambos bandos y no se
     *         hayan agotado los ciclos; GANAN_ALIADOS o GANAN_ENEMIGOS cuando un
     *         bando se quedó sin campeones vivos; EMPATE si se agotaron los ciclos.
     */
    public Resultado obtenerResultado() {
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

        Resultado resultado = Resultado.EN_CURSO;
        if ((aliadosVivos == 0 && enemigosVivos == 0) || cicloActual >= ciclosMaximos) {
            resultado = Resultado.EMPATE;
        } else if (enemigosVivos == 0) {
            resultado = Resultado.GANAN_ALIADOS;
        } else if (aliadosVivos == 0) {
            resultado = Resultado.GANAN_ENEMIGOS;
        }
        return resultado;
    }

    //clase solo para usar los campeones en el constructor de combate y en avanzar
    private class TurnoCampeon {
        private final Campeon campeon;
        private final boolean esAliado;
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

        if (objetivo != null) {
            Posicion posicionObjetivo = tablero.obtenerPosicion(objetivo);
            int rango = atacante.obtenerEstadistica(Estadistica.RANGO);
            int distanciaManhattan = calcularDistanciaManhattan(origen, posicionObjetivo);
            if (distanciaManhattan <= rango) {
                atacante.atacar(objetivo, rng);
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
                    }
                }
            }
        }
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
        int rango = turnoAtacante.campeon.obtenerEstadistica(Estadistica.RANGO);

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

}