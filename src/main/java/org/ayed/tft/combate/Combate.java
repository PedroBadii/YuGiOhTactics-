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

        if (obtenerResultado() != Resultado.EN_CURSO) {
            return;
        }

        VectorDinamico<TurnoCampeon> atacaronEsteCiclo = new VectorDinamico<>();

        // el <= acá abajo es por si algún campeon tiene cadencia 0
        while (!colaTurnos.vacio() && colaTurnos.siguiente().proximoCiclo <= cicloActual) {
            TurnoCampeon campeonConTurno = colaTurnos.eliminar();
            Campeon atacante = campeonConTurno.campeon;

            if (atacante.estaVivo()) {

                Campeon objetivo = buscarObjetivoAleatorio(!campeonConTurno.esAliado);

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
        int filas = tablero.obtenerFilas();
        int columnas = tablero.obtenerColumnas();

        for (int i = 0; i < filas; i++) {
            boolean esAliado = (i >= filas / 2);

            for (int j = 0; j < columnas; j++) {
                Campeon campeonActual = tablero.obtener(i, j);

                if (campeonActual != null && campeonActual.estaVivo()) {
                    if (esAliado) {
                        aliadosVivos++;
                    } else {
                        enemigosVivos++;
                    }
                }
            }
        }

        if ((aliadosVivos == 0 && enemigosVivos == 0) || cicloActual >= ciclosMaximos) {
            return Resultado.EMPATE;
        } else if (enemigosVivos == 0) {
            return Resultado.GANAN_ALIADOS;
        } else if (aliadosVivos == 0) {
            return Resultado.GANAN_ENEMIGOS;
        } else {
            return Resultado.EN_CURSO;
        }
    }

    //clase solo para usar los campeones en el constructor de combate y en avanzar
    private class TurnoCampeon {
        Campeon campeon;
        boolean esAliado;
        int proximoCiclo;

        /**
         * Constructor de TurnoCampeon.
         *
         * @param campeon      Campeón que tendrá el turno.
         * @param esAliado     true si el campeón pertenece al bando aliado.
         * @param proximoCiclo Ciclo en el que le corresponde actuar.
         */
        public TurnoCampeon(Campeon campeon, boolean esAliado, int proximoCiclo) {
            this.campeon = campeon;
            this.esAliado = esAliado;
            this.proximoCiclo = proximoCiclo;
        }
    }

    /**
     * Méto do auxiliar privado para buscar un objetivo.
     *
     * @param buscarAliado true si busco un campeón aliado, false si busco enemigo.
     *
     * @return un campeon aleatorio del bando seleccionado
     */
    private Campeon buscarObjetivoAleatorio(boolean buscarAliado) {

        Campeon candidato = null;

        VectorDinamico<Campeon> posiblesObjetivos = new VectorDinamico<>();

        int filas = tablero.obtenerFilas();
        int columnas = tablero.obtenerColumnas();

        for (int i = 0; i < filas; i++) {
            //el tablero se dibuja desde arriba, los aliados estás en las últias filas
            boolean esAliado = (i >= filas / 2);

            if (esAliado == buscarAliado) {
                for (int j = 0; j < columnas; j++) {
                    candidato = tablero.obtener(i, j);
                    if (candidato != null && candidato.estaVivo()) {
                        posiblesObjetivos.agregar(candidato);
                    }
                }
            }
        }

        Campeon aleatorio = null;

        if (posiblesObjetivos.tamanio() != 0) {
            int indiceAleatorio = rng.entero(0, posiblesObjetivos.tamanio() - 1);
            aleatorio = posiblesObjetivos.obtener(indiceAleatorio);
        }

        return aleatorio;
    }

}