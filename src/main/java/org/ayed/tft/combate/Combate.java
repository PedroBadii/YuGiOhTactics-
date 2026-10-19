package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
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

    private final Tablero tablero;
    private final RNG rng;
    private final int ciclosMaximos;
    //uso una colaPrioridad ordenar los ataques
    private ColaPrioridad<TurnoCampeon> colaTurnos;


    public Combate(Tablero tablero, RNG rng, int ciclosMaximos) {
        if (tablero == null || rng == null || ciclosMaximos < 0) {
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
                    resultado = -1; // t1 tiene menor ciclo, gana prioridad
                } else if (t1.proximoCiclo > t2.proximoCiclo) {
                    resultado = 1;  // t2 tiene menor ciclo
                } else {
                    resultado = 0;  // Empate de turnos
                }
                return resultado;
            }
        };

        colaTurnos = new ColaPrioridad<>(comparadorTurnos);


    }

    /**
     * Avanza el combate un ciclo.
     * <p>
     * Resuelve las acciones de todos los campeones que deban actuar en ese
     * instante. No tiene efecto si el combate ya terminó.
     */
    public void avanzar() {
        // TODO: Completar.
    }

    /**
     * Obtiene el estado en el que se encuentra el combate.
     *
     * @return EN_CURSO mientras queden campeones vivos en ambos bandos y no se
     *         hayan agotado los ciclos; GANAN_ALIADOS o GANAN_ENEMIGOS cuando un
     *         bando se quedó sin campeones vivos; EMPATE si se agotaron los ciclos.
     */
    public Resultado obtenerResultado() {
        // TODO: Completar.
        return null;
    }

    //clase solo para usar los campeones en el constructor de combate
    private class TurnoCampeon {
        Campeon campeon;
        boolean esAliado;
        int proximoCiclo;

        public TurnoCampeon(Campeon campeon, boolean esAliado, int proximoCiclo) {
            this.campeon = campeon;
            this.esAliado = esAliado;
            this.proximoCiclo = proximoCiclo;
        }
    }

}
