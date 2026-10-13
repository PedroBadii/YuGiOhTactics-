package org.ayed.tda.lista;

import org.ayed.tda.iterador.Iterador;

public class Lista<T> {
    Nodo<T> primero;
    Nodo<T> ultimo;
    int cantidadDatos;

    /**
     * Constructor de Lista.
     */
    public Lista() {
        primero = null;
        ultimo = null;
        cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Lista.
     *
     * @param lista Lista a copiar.
     *              No puede ser nula.
     * @throws ExcepcionLista si la lista es nula.
     */
    public Lista(Lista<T> lista) {
        if (lista == null) {
            throw new ExcepcionLista("La lista está vacía");
        }
        //primero creo la lista vacía y luego recorro y copio
        primero = null;
        ultimo = null;
        cantidadDatos = 0;

        //creo un nodo para recorrer la lista
        Nodo<T> iterador = lista.primero;

        int i = 0;
        while (iterador != null) {
            this.agregar(iterador.dato);
            iterador = iterador.siguiente; //.siguiente es publico en la clase nodo
        }
    }

    //metodo agregado para arrojar excepcion cada vez que el indice este mal

    private void excepcionIndiceLectura(int indice) {
        if (indice < 0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("El índice no existe en la lista");
        }
    }

    //metodo agregado para obtener el nodo en la posicion del indice indicado
    public Nodo<T> iterar(int indice) {

        Nodo<T> iterador = primero;

        int i = 0;
        while (i < indice) {
            iterador = iterador.siguiente;
            i++;
        }

        return iterador;
    }

    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato,ultimo,null);

        //falla si el nuevo nodo es el primero, hay que hacerlo aparte
        if (primero == null) {
            primero = nuevoNodo;
        } else {
            ultimo.siguiente = nuevoNodo;
        }
        ultimo = nuevoNodo;
        cantidadDatos += 1;
    }

    /**
     * Agrega un dato a la lista en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * agregar(4, 1);
     * >> 0 -> 4 -> 1 -> 5 -> 3
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void agregar(T dato, int indice) {

        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("El índice está fuera de rango para insertar");
        }

        if (indice == cantidadDatos) {
            this.agregar(dato);

        } else if (indice == 0) {
            Nodo<T> nuevoNodo = new Nodo<>(dato, null, primero);
            primero.anterior = nuevoNodo;
            primero = nuevoNodo;
            cantidadDatos++;

        } else {
            Nodo<T> iterador = iterar(indice);
            Nodo<T> nuevoNodo = new Nodo<>(dato, iterador.anterior, iterador);
            iterador.anterior.siguiente = nuevoNodo;
            iterador.anterior = nuevoNodo;
            cantidadDatos++;
        }
    }

    /**
     * Elimina el último dato de la lista
     *
     * @return el dato eliminado.
     * @throws ExcepcionLista si la lista está vacía.
     */
    public T eliminar() {
        if (primero == null) {
            throw new ExcepcionLista("No hay nada que eliminar");
        }
        T dato = ultimo.dato;

        if (primero == ultimo){
            primero = null;
            ultimo = null;
        } else {
            ultimo = ultimo.anterior;
            ultimo.siguiente = null;
        }
        cantidadDatos--;

        return dato;
    }

    /**
     * Elimina el dato de la lista en el índice indicado por parámetro.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * eliminar(1);
     * >> 0 -> 5 -> 3
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato eliminado.
     */
    public T eliminar(int indice) {

        excepcionIndiceLectura(indice);

        //creo una referencia y la avanzo hasta el indice
        Nodo<T> iterador = iterar(indice);

        T dato = iterador.dato;

        if (iterador == primero) {
            primero = primero.siguiente;
            if (primero != null) {
                primero.anterior = null;
            } else {
                ultimo = null;
            }

        } else if (iterador == ultimo){
            ultimo.anterior.siguiente = null;
            ultimo = iterador.anterior;

        } else {
            iterador.anterior.siguiente = iterador.siguiente;
            iterador.siguiente.anterior = iterador.anterior;
        }
        cantidadDatos--;

        return dato;
    }

    /**
     * Obtiene el dato de la lista en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato en el índice indicado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T dato(int indice) {
        excepcionIndiceLectura(indice);

        Nodo<T> iterador = iterar(indice);

        return iterador.dato;
    }

    /**
     * Modifica el dato de la lista en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {
        excepcionIndiceLectura(indice);

        Nodo<T> nodoIndice = iterar(indice);

        nodoIndice.dato = dato;
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        boolean vacia = false;

        if (primero == null) {
            vacia = true;
        }
        return vacia;
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el primer dato de la lista.
     *
     * @return el iterador.
     * @see Iterador
     */
    public Iterador<T> iterador() {
        return new IteradorLista<>(this);
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el índice indicado por parámetro.
     *
     * @param indice Índice del nodo inicial del iterador.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @return el iterador.
     * @throws ExcepcionLista si el índice no es válido.
     * @see Iterador
     */
    public Iterador<T> iterador(int indice) {

        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("El índice no es válido");
        }

        return new IteradorLista<>(this, indice);
    }
}
