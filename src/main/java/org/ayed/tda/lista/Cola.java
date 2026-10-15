package org.ayed.tda.lista;

public class Cola<T> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Cola.
     */
    public Cola() {
        primero = null;
        ultimo = null;
        cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Cola.
     *
     * @param cola Cola a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la cola es nula.
     */
    public Cola(Cola<T> cola) {
        if (cola == null) {
            throw new ExcepcionLista("No hay lista a copiar");
        }

        primero = null;
        ultimo = null;
        cantidadDatos = 0;

        Nodo<T> iterador = cola.primero;

        while (iterador != null) {
            agregar(iterador.dato); //agregar se encarga de la cantidad y las referencias
            iterador = iterador.siguiente;
        }
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {

        Nodo<T> nuevoNodo = new Nodo<T>(dato, ultimo, null);

        if (ultimo != null) { //la cola tiene elementos
            ultimo.siguiente = nuevoNodo;
        } else {//la cola está vacía
            primero = nuevoNodo;
        }

        ultimo = nuevoNodo;
        cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T eliminar() {
        if (this.vacio()) {
            throw new ExcepcionLista("La cola está vacía");
        }

        T dato = primero.dato;

        if (primero.siguiente == null) { //hay un solo nodo
            primero = null;
            ultimo = null;
        } else {
             primero.siguiente.anterior = null;
             primero = primero.siguiente;
        }

        cantidadDatos--;

        return dato;
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
        if (this.vacio()) {
            throw new ExcepcionLista("La cola está vacía");
        }
        return primero.dato;
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return (cantidadDatos == 0);
    }
}
