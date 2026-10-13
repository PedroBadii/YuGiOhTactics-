package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.Iterador;

class IteradorLista<T> implements Iterador<T> {
    private Lista<T> lista;
    private Nodo<T> cursor;
    private int indice;

    /**
     * Constructor de Iter.
     *
     * @param lista Lista a iterar.
     */
    IteradorLista(Lista<T> lista) {
        this.lista = lista;
        cursor = lista.primero;
        indice = 0;
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        //pongo this. para que distinga atributo de parametro
        this.lista = lista;
        this.indice = indice;
        cursor = lista.iterar(indice);
    }

    @Override
    //entiendo que devuelve el dato en el que está el cursor
    public T dato() {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("No hay dato para leer");
        }
        return cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
        boolean haySiguiente = false;
         if (cursor != null && cursor.siguiente != null) {
             haySiguiente = true;
         }
        return haySiguiente;
    }

    @Override
    public void siguiente() {
        cursor = cursor.siguiente;
        indice++;
    }

    @Override
    public boolean hayAnterior() {
        boolean hayAnterior = false;
        if (cursor != null && cursor.anterior != null) {
            hayAnterior = true;
        }
        return hayAnterior;
    }

    @Override
    public void anterior() {
        cursor = cursor.anterior;
        indice--;
    }

    @Override
    public void agregar(T dato) {
        lista.agregar(dato,indice);
        indice++;
    }

    @Override
    public void modificarDato(T dato) {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("No hay dato para leer");
        }
        cursor.dato = dato;
    }

    @Override
    //el return es el dato eliminado
    public T eliminar() {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("No hay dato para leer");
        }

        T dato = cursor.dato;

        lista.eliminar(indice);

        if (lista.vacio()) {
            cursor = null;
        } else if (indice == lista.tamanio()) {
            cursor = lista.iterar(indice - 1);
            indice--;
        } else {
            cursor = lista.iterar(indice);
        }

        return dato;
    }
}
