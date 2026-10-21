package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;

public class Pila<T> {
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Pila.
     */
    public Pila() {
        ultimo = null;
        cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Pila.
     *
     * @param pila Pila a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la pila es nula.
     */
    public Pila(Pila<T> pila) {
        //uso un cursor para ir hasta el principi
        if (pila == null) {
            throw new ExcepcionLista("No hay pila a copiar");
        }

        ultimo = null;
        cantidadDatos = 0;

        if (pila.ultimo != null) {

            Nodo<T> iterador = pila.ultimo;

            //llevo el cursor hasta el principio
            while (iterador.anterior != null) {
                iterador = iterador.anterior;
            }

            //copio desde el principio
            while (iterador != null) {
                agregar(iterador.dato); //agregar se encarga de la cantidad y las referencias
                iterador = iterador.siguiente;
            }
        }
    }

    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato,ultimo,null);

        if (ultimo != null) {
            ultimo.siguiente = nuevoNodo;
        }

        ultimo = nuevoNodo;
        cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
        if (ultimo == null) {
            throw new ExcepcionLista("La pila esta vacia");
        }

        T dato = ultimo.dato;

        //caso 1 solo elemento en la pila
        if (ultimo.anterior == null) {
            ultimo = null;
        } else {
            ultimo = ultimo.anterior;
            ultimo.siguiente = null;
        }

        cantidadDatos--;

        return dato;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T siguiente() {
        if (ultimo == null) {
            throw new ExcepcionLista("La pila esta vacia");
        }

        return ultimo.dato;
    }

    /**
     * Obtiene el tamaño de la pila.
     *
     * @return el tamaño de la pila.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la pila está vacía.
     *
     * @return true si la pila está vacía.
     */
    public boolean vacio() {
        return (ultimo == null);
    }
}
