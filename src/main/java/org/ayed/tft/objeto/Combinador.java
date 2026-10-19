package org.ayed.tft.objeto;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.diccionario.DiccionarioOrdenado;
/**
 * Combinaciones de componentes conocidas.
 * <p>
 * Cada combinación asocia un par de componentes con el objeto que producen. El
 * par no está ordenado: combinar A con B y combinar B con A dan el mismo
 * resultado.
 */
public class Combinador {
    /**
     * Constructor de Combinador.
     * <p>
     * Crea un combinador sin ninguna combinación conocida.
     */

    private DiccionarioOrdenado<String, String> combinaciones;

    public Combinador() {

        //para crear el diccionario, necesito un comparador para pasarselo de parámetro
        //así que el métod o de la interfaz Comparador lo tengo que implementar acá para usarlo

        //el comparador solo queda dentro del diccionario, queda relegado en él la comparación

        Comparador<String> comparador = new Comparador<String>() {
            @Override
            public int comparar(String dato1, String dato2) {
                int resultado;
                int comparacion = dato1.compareTo(dato2);

                if (comparacion < 0) {
                    resultado = -1;
                } else if (comparacion > 0) {
                    resultado = 1;
                } else {
                    resultado = 0;
                }
                return resultado;
            }
        };

        combinaciones = new DiccionarioOrdenado<>(comparador);

    }

    /**
     * Mét odo privado auxiliar para devolver un único string cuando pasan dos objetos
     * el objetivo es ignorar el orden en el que se reciben los objetos
     * @param primero          Primer componente de la combinación.
     *
     * @param segundo          Segundo componente de la combinación.
     *
     * @return un string unico de ambos objetos en orden alfabético
     */
    private String generarClave(Componente primero, Componente segundo) {
        String claveUnica = "";

        String nombre1 = primero.obtenerNombre();
        String nombre2 = segundo.obtenerNombre();

        if (nombre1.compareTo(nombre2) <= 0) {
            claveUnica = nombre1 + "-" + nombre2;
        } else {
            claveUnica = nombre2 + "-" + nombre1;
        }

        return claveUnica;
    }

    /**
     * Agrega una combinación.
     * <p>
     * Si ya existe una combinación para ese par de componentes, se reemplaza.
     *
     * @param primero          Primer componente de la combinación.
     *                         No puede ser nulo.
     * @param segundo          Segundo componente de la combinación.
     *                         No puede ser nulo.
     * @param nombreResultante Nombre del objeto que produce la combinación.
     *                         No puede ser nulo ni vacío.
     * @throws IllegalArgumentException si algún componente es nulo, o el nombre es nulo o vacío.
     */
    public void agregar(Componente primero, Componente segundo, String nombreResultante) {
        if (primero == null || segundo == null || nombreResultante == null || nombreResultante.isEmpty()) {
            throw new IllegalArgumentException();
        }

        //obtengo la combinacion sin importar el orden
        String combinacion = generarClave(primero, segundo);

        //doy el alta de la combinacion en el diccionario de combinaciones
        combinaciones.agregar(combinacion, nombreResultante);
    }

    /**
     * Combina dos componentes en el objeto que les corresponde.
     *
     * @param primero Primer componente a combinar.
     *                No puede ser nulo.
     * @param segundo Segundo componente a combinar.
     *                No puede ser nulo.
     * @return el objeto que producen.
     * @throws IllegalArgumentException         si algún componente es nulo.
     * @throws CombinacionNoEncontradaException si no hay una combinación para ese par
     *                                          de componentes.
     */
    public Objeto combinar(Componente primero, Componente segundo) {
        if (primero == null || segundo == null) {
             throw new IllegalArgumentException();
        }

        Objeto objetoFusionado = null;

        String combinacion = generarClave(primero, segundo);
        String nombreObjeto = combinaciones.obtenerValor(combinacion);

        if (nombreObjeto == null) {
            throw new CombinacionNoEncontradaException();
        }

        objetoFusionado = new ObjetoFusionado(nombreObjeto, primero, segundo);

        return objetoFusionado;
    }
}
