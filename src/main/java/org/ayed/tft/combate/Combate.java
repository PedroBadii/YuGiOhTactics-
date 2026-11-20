package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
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
                    Campeon objetivo = obtenerObjetivoDelTurno(campeonConTurno);

                    if (objetivo != null) {
                        atacante.atacar(objetivo, rng);
                    }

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
        private boolean objetivoInicialAsignado;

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

    private Campeon obtenerObjetivoDelTurno(TurnoCampeon turno) {
        Campeon objetivo = turno.objetivo;
        if (!turno.objetivoInicialAsignado) {
            objetivo = buscarObjetivoAleatorio(!turno.esAliado);
            turno.objetivo = objetivo;
            turno.objetivoInicialAsignado = true;
        }
        if (objetivo != null && !objetivo.estaVivo()) {
            objetivo = null;
            turno.objetivo = null;
        }
        return objetivo;
    }

    /**
     * Méto do auxiliar privado para buscar un objetivo.
     *
     * @param buscarAliado true si busco un campeón aliado, false si busco enemigo.
     *
     * @return un campeon aleatorio del bando seleccionado
     */
    private Campeon buscarObjetivoAleatorio(boolean buscarAliado) {
        VectorDinamico<Campeon> posiblesObjetivos = new VectorDinamico<>();
        for (int i = 0; i < turnos.tamanio(); i++) {
            TurnoCampeon turno = turnos.obtener(i);
            if (turno.esAliado == buscarAliado && turno.campeon.estaVivo()) {
                posiblesObjetivos.agregar(turno.campeon);
            }
        }

        Campeon aleatorio = null;

        if (posiblesObjetivos.tamanio() != 0) {
            int indiceAleatorio = rng.entero(0, posiblesObjetivos.tamanio());
            aleatorio = posiblesObjetivos.obtener(indiceAleatorio);
        }

        return aleatorio;
    }

}