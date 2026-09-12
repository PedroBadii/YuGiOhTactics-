package org.ayed.tda.lista;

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
        // TODO: Completar.
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        // TODO: Completar.
    }

    @Override
    public T dato() {
        // TODO: Completar.
        return (T) new Object();
    }

    @Override
    public boolean haySiguiente() {
        // TODO: Completar.
        return true;
    }

    @Override
    public void siguiente() {
        // TODO: Completar.
    }

    @Override
    public boolean hayAnterior() {
        // TODO: Completar.
        return true;
    }

    @Override
    public void anterior() {
        // TODO: Completar.
    }

    @Override
    public void agregar(T dato) {
        // TODO: Completar.
    }

    @Override
    public void modificarDato(T dato) {
        // TODO: Completar.
    }

    @Override
    public T eliminar() {
        // TODO: Completar.
        return (T) new Object();
    }
}
