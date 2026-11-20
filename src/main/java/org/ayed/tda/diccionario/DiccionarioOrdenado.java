package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import org.ayed.tda.lista.Cola;


/**
 * Diccionario asociativo (clave, valor) que mantiene
 * el orden de los datos en base a su clave y al
 * comparador utilizado. Está implementado con un
 * árbol binario de búsqueda no balanceado.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe ser comparable.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class DiccionarioOrdenado<C, V> {
    private Nodo<C, V> raiz; // el arbol queda definido por la raiz
    private Comparador<C> comparador;
    private int cantidadDatos;

    /**
     * Constructor.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionDiccionario si el comparador es nulo.
     */
    public DiccionarioOrdenado(Comparador<C> comparador) {
        if (comparador == null) {
            throw new ExcepcionDiccionario("No hay comparador");
        }

        raiz = null;
        this.comparador = comparador;
        cantidadDatos = 0;

    }

    /**
     * Constructor de copia de DiccionarioOrdenado.
     * <p>
     * TIP: Implementar un método que clone un subárbol.
     *
     * @param diccionarioOrdenado Diccionario a copiar.
     *                            No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public DiccionarioOrdenado(DiccionarioOrdenado<C, V> diccionarioOrdenado) {
        if ( diccionarioOrdenado == null) {
            throw new ExcepcionDiccionario("El diccionario no existe");
        }

        this.comparador = diccionarioOrdenado.comparador;
        cantidadDatos = diccionarioOrdenado.cantidadDatos;
        raiz = clonarSubarbol(diccionarioOrdenado.raiz);

    }

    /**
     * Meto do recursivo para clonar un sub-arbol
     *
     * @param nodoOriginal
     * @return la raiz del arbol clonado (nodo)
     */
    //metodo agregado para copiar un sub arbol
    //toma un nodo y crea una copia de los hijos recursivamente para generar los subarboles
    private Nodo<C, V> clonarSubarbol(Nodo<C, V> nodoOriginal) {
        Nodo<C,V> nuevoNodo;

        if (nodoOriginal == null) {
            nuevoNodo = null;
        } else {
            nuevoNodo = new Nodo<>(nodoOriginal.clave, nodoOriginal.valor);
            nuevoNodo.hijoIzquierdo = clonarSubarbol(nodoOriginal.hijoIzquierdo);
            nuevoNodo.hijoDerecho = clonarSubarbol(nodoOriginal.hijoDerecho);
        }

        return nuevoNodo;
    }

    /**
     * Obtiene el ultimo hijo del nodo, bajando siempre hacia la izquierda
     * @param subarbol
     * @return ultimo hijo a la izquierda
     */
    private Nodo<C,V> bajarHaciaIzq(Nodo<C, V> subarbol) {
        Nodo<C,V> iterador = subarbol;

        while (iterador.hijoIzquierdo != null) {
            iterador = iterador.hijoIzquierdo;
        }

        return iterador;
    }

    /**
     * Obtiene el sucesor inmediato del nodo.
     *
     * @param nodo Nodo inicial.
     * @return el sucesor inmediato.
     */
    private Nodo<C, V> obtenerSucesorInmediato(Nodo<C, V> nodo) {
        Nodo<C,V> subarbolDerecho = nodo.hijoDerecho;
        return bajarHaciaIzq(subarbolDerecho);
    }

    /**
     * Agrega un mapeo {clave, valor} al diccionario.
     * Si ya existía la clave en el diccionario, reemplaza
     * el valor anterior y lo devuelve.
     *
     * @param clave Clave a agregar.
     * @param valor Valor a agregar.
     * @return el valor anterior. Si no había un valor
     * anterior, devuelve null.
     */
    //sería el alta en el ABB
    public V agregar(C clave, V valor) {

        V valorADevolver = null;

        if (raiz == null) {
            raiz = new Nodo<>(clave, valor);
            this.cantidadDatos++;
        } else {
            valorADevolver = agregarRecursivo(this.raiz, clave, valor);
        }

        return valorADevolver;
    }

    /**
     * Agrega o reemplaza recursivamente un mapeo en el subárbol indicado.
     *
     * @param nodoActual Raíz del subárbol actual.
     * @param clave      Clave del mapeo a agregar.
     * @param valor      Valor asociado a la clave.
     * @return el valor anterior si la clave ya existía; null en caso contrario.
     */
    private V agregarRecursivo(Nodo<C,V> nodoActual, C clave, V valor) {

        V valorADevolver = null;
        int comparacion = comparador.comparar(clave, nodoActual.clave);

        if (comparacion == 0) { //reemplazo el valor y devuelvo el viejo
            valorADevolver = nodoActual.valor;
            nodoActual.valor = valor;

        } else if (comparacion == 1) {//la clave es más grande que el nodo, voy a la derecha

            if (nodoActual.hijoDerecho == null) { //no hay hijo, hay que agregar
                nodoActual.hijoDerecho = new Nodo<>(clave, valor);
                this.cantidadDatos++;
            } else { //si hay hijo, hay que seguir para abajo
                valorADevolver = agregarRecursivo(nodoActual.hijoDerecho, clave, valor);
            }

        } else if (comparacion == -1) {//la clave es más chica, voy a la izquierda

            if (nodoActual.hijoIzquierdo == null) {
                nodoActual.hijoIzquierdo = new Nodo<>(clave, valor);
                this.cantidadDatos++;
            } else {
                valorADevolver = agregarRecursivo(nodoActual.hijoIzquierdo, clave, valor);
            }
        }
        return valorADevolver;
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * <p>
     * NOTA: Para eliminar nodos interiores, se utiliza
     * el sucesor inmediato.
     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
        ResultadoEliminacion resultado = new ResultadoEliminacion();
        this.raiz = eliminarRecursivo(this.raiz, clave, resultado);

        if (resultado.encontrado) {
            this.cantidadDatos--;
        }

        return resultado.valor;
    }

    private class ResultadoEliminacion {
        private boolean encontrado;
        private V valor;
    }

    /**
     * Elimina recursivamente una clave del subárbol indicado.
     *
     * @param nodoActual Raíz del subárbol actual.
     * @param clave      Clave a eliminar.
     * @param resultado  Indica si se encontró la clave y guarda su valor.
     * @return la nueva raíz del subárbol después de la eliminación.
     */
    private Nodo<C,V> eliminarRecursivo(Nodo<C,V> nodoActual, C clave,
                                         ResultadoEliminacion resultado) {
        Nodo<C,V> nodoADevolver = nodoActual;

        if (nodoActual != null) {
            int comparacion = comparador.comparar(clave, nodoActual.clave);

            if (comparacion == 0) {
                if (!resultado.encontrado) {
                    resultado.encontrado = true;
                    resultado.valor = nodoActual.valor;
                }

                if (nodoActual.hijoIzquierdo == null) {
                    nodoADevolver = nodoActual.hijoDerecho;
                } else if (nodoActual.hijoDerecho == null) {
                    nodoADevolver = nodoActual.hijoIzquierdo;
                } else {
                    Nodo<C,V> sucesor = obtenerSucesorInmediato(nodoActual);
                    nodoActual.clave = sucesor.clave;
                    nodoActual.valor = sucesor.valor;
                    nodoActual.hijoDerecho = eliminarRecursivo(
                            nodoActual.hijoDerecho, sucesor.clave, resultado);
                }
            } else if (comparacion == 1) {
                nodoActual.hijoDerecho = eliminarRecursivo(
                        nodoActual.hijoDerecho, clave, resultado);
            } else if (comparacion == -1) {
                nodoActual.hijoIzquierdo = eliminarRecursivo(
                        nodoActual.hijoIzquierdo, clave, resultado);
            }
        }

        return nodoADevolver;
    }

    /**
     * Obtiene un mapeo {clave, valor} del diccionario,
     * si existe.
     *
     * @param clave Clave a buscar.
     * @return el valor buscado. Si no existe, devuelve
     * null.
     */
    public V obtenerValor(C clave) {

        V valorADevolver = null;
        Nodo<C, V> nodoActual = this.raiz;

        while (nodoActual != null && valorADevolver == null) {

            int comparacion = comparador.comparar(clave, nodoActual.clave);

             if (comparacion == 0) {
                 valorADevolver = nodoActual.valor;
             } else if (comparacion == 1) {
                 nodoActual = nodoActual.hijoDerecho;
             } else if (comparacion == -1) {
                 nodoActual = nodoActual.hijoIzquierdo;
             }

        }
        return valorADevolver;
    }

    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    //inorder: izq-raiz-der
    public Lista<Tupla<C, V>> inorder() {
        Lista<Tupla<C,V>> listaTuplas = new Lista<>();

        Nodo<C,V> nodoActual = raiz;

        if (raiz != null) {
            listaTuplas = inorderRecursivo(raiz, listaTuplas);
        }

        return listaTuplas;
    }

    /**
     * Recorre recursivamente el subárbol en orden inorder y agrega sus mapeos
     * a la lista indicada.
     *
     * @param nodoActual  Raíz del subárbol a recorrer.
     * @param listaTuplas Lista donde se agregan los mapeos.
     * @return la lista con los mapeos del subárbol en orden inorder.
     */
    private Lista<Tupla<C,V>> inorderRecursivo (Nodo<C,V> nodoActual, Lista<Tupla<C, V>> listaTuplas) {
        Lista<Tupla<C, V>> listaADevolver = listaTuplas;

        if (nodoActual != null) {
            listaADevolver = inorderRecursivo(nodoActual.hijoIzquierdo, listaADevolver);

            //acá ya se prosesó recursivamente hasta el final, entonces estoy en un nodo que hay que agregar
            Tupla<C, V> tupla = new Tupla<>(nodoActual.clave, nodoActual.valor);
            listaADevolver.agregar(tupla);

            //luego de agregar el actual viajo al nodo derecho
            listaADevolver = inorderRecursivo(nodoActual.hijoDerecho, listaADevolver);
        }

        return listaADevolver;
    }

    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    // preorder:
    public Lista<Tupla<C, V>> preorder() {
        Lista<Tupla<C,V>> listaTuplas = new Lista<>();

        Nodo<C,V> nodoActual = raiz;

        if (raiz != null) {
            listaTuplas = preorderRecursivo(raiz, listaTuplas);
        }

        return listaTuplas;
    }

    /**
     * Recorre recursivamente el subárbol en orden preorder y agrega sus mapeos
     * a la lista indicada.
     *
     * @param nodoActual  Raíz del subárbol a recorrer.
     * @param listaTuplas Lista donde se agregan los mapeos.
     * @return la lista con los mapeos del subárbol en orden preorder.
     */
    private Lista<Tupla<C,V>> preorderRecursivo(Nodo<C,V> nodoActual, Lista<Tupla<C,V>> listaTuplas) {
        Lista<Tupla<C, V>> listaADevolver = listaTuplas;

        if (nodoActual != null) {

            //al ser preorder, primero que nada guardo el actual
            Tupla<C, V> tupla = new Tupla<>(nodoActual.clave, nodoActual.valor);
            listaADevolver.agregar(tupla);

            //luego voy recursivamente a la izquierda y luego a la derecha
            listaADevolver = preorderRecursivo(nodoActual.hijoIzquierdo, listaADevolver);
            listaADevolver = preorderRecursivo(nodoActual.hijoDerecho, listaADevolver);
        }

        return listaADevolver;
    }


    /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
        Lista<Tupla<C,V>> listaTuplas = new Lista<>();

        Nodo<C,V> nodoActual = raiz;

        if (raiz != null) {
            listaTuplas = postorderRecursivo(raiz, listaTuplas);
        }

        return listaTuplas;
    }

    /**
     * Recorre recursivamente el subárbol en orden postorder y agrega sus mapeos
     * a la lista indicada.
     *
     * @param nodoActual  Raíz del subárbol a recorrer.
     * @param listaTuplas Lista donde se agregan los mapeos.
     * @return la lista con los mapeos del subárbol en orden postorder.
     */
    private Lista<Tupla<C,V>> postorderRecursivo (Nodo<C,V> nodoActual, Lista<Tupla<C,V>> listaTuplas) {
        Lista<Tupla<C,V>> listaADevolver = listaTuplas;

        if (nodoActual != null) {
            listaADevolver = postorderRecursivo(nodoActual.hijoIzquierdo, listaADevolver);
            listaADevolver = postorderRecursivo(nodoActual.hijoDerecho, listaADevolver);

            Tupla<C, V> tupla = new Tupla<>(nodoActual.clave, nodoActual.valor);
            listaADevolver.agregar(tupla);
        }

        return listaADevolver;
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
        Lista<Tupla<C,V>> lista = new Lista<>();

        if (raiz != null) {
            Cola<Nodo<C, V>> colaAuxiliar = new Cola<>();

            colaAuxiliar.agregar(raiz);

            while (!colaAuxiliar.vacio()) {

                //saco el nodo de la cola
                Nodo<C, V> nodoActual = colaAuxiliar.eliminar();

                //guardo el nodo en la lista como tupla
                Tupla<C, V> tupla = new Tupla<>(nodoActual.clave, nodoActual.valor);
                lista.agregar(tupla);

                //agrego a los hijos a la cola
                if (nodoActual.hijoIzquierdo != null) {
                    colaAuxiliar.agregar(nodoActual.hijoIzquierdo);
                }

                if (nodoActual.hijoDerecho != null) {
                    colaAuxiliar.agregar(nodoActual.hijoDerecho);
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
    }
}
