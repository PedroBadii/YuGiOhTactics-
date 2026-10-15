package org.ayed.tda.colaPrioridad;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.ExcepcionLista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tda.vector.VectorEstatico;

public class ColaPrioridad<T> {
    // NOTA: Implementar el vector con factor-of-two
    // para tener complejidades logarítmicas.
    private VectorDinamico<T> datos;
    private Comparador<T> comparador;

    /**
     * Constructor de ColaPrioridad.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionColaPrioridad si el comparador es nulo.
     */
    public ColaPrioridad(Comparador<T> comparador) {
        if (comparador == null) {
            throw new ExcepcionColaPrioridad("El comparador no existe");
        }
        datos = new VectorDinamico<>();
        this.comparador = comparador;
    }

    /**
     * Constructor de copia de ColaPrioridad.
     *
     * @param colaPrioridad Cola a copiar.
     *                      No puede ser nula.
     * @throws ExcepcionColaPrioridad si la cola es nula.
     */
    public ColaPrioridad(ColaPrioridad<T> colaPrioridad) {
        if (colaPrioridad == null) {
            throw new ExcepcionColaPrioridad("No hay cola");
        }

        datos = new VectorDinamico<>();
        this.comparador = colaPrioridad.comparador;

        VectorDinamico <T> copia = new VectorDinamico<T>();

        for (int i = 0; i < colaPrioridad.datos.tamanio(); i++) {
            datos.agregar(colaPrioridad.datos.obtener(i), i);
        }
    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia arriba, comparando el dato actual
     * con su padre, hasta cumplir con el invariante.
     * Inicia en el último dato del vector.
     */
    private void heapificarHaciaArriba() {

        int indiceHijo = datos.tamanio()-1;
        boolean ordenado = false;

        while (indiceHijo > 0 && !ordenado) { //hasta que llego a la raiz, indice cero del vector
            int indicePadre = (indiceHijo-1)/2;

            T hijo = datos.obtener(indiceHijo);
            T padre = datos.obtener(indicePadre);

            if (comparador.comparar(hijo, padre) == 1) {

                T cambiar = padre;
                datos.cambiar(indicePadre, hijo);
                datos.cambiar(indiceHijo, cambiar);
                indiceHijo = indicePadre;
            } else {
                ordenado = true;
            }
        }


    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia abajo, comparando el dato actual
     * con el hijo con mayor prioridad, hasta cumplir con el
     * invariante. Inicia en el primer dato del vector.
     */
    private void heapificarHaciaAbajo() {
        int indicePadre = 0;
        boolean ordenado = false;

        while ((indicePadre*2)+1 < datos.tamanio() && !ordenado) {
            int indiceHijoIzq = (indicePadre*2)+1;
            int indiceHijoDer = (indicePadre*2)+2;

            int indiceMayor = indicePadre;

            T datoMayor = datos.obtener(indiceMayor);
            T hijoIzq = datos.obtener(indiceHijoIzq);

            //comparacion contra el hijo izq
            if (comparador.comparar(hijoIzq, datoMayor) == 1) {
                indiceMayor = indiceHijoIzq;
                datoMayor = hijoIzq;
            }

            //comparacion del que haya resultado mas grande contra el hijo derecho
            if (indiceHijoDer < datos.tamanio()) { //hay que chequear que exista porque solo
                                                   // habia pedido que tenga hijo izquierdo
                T hijoDer = datos.obtener(indiceHijoDer);

                if (comparador.comparar(hijoDer, datoMayor) == 1) {
                    indiceMayor = indiceHijoDer;
                }
            }

            if (indiceMayor != indicePadre) { // solo se hace el cambio si se encontro uno mas grande

                T padreOriginal = datos.obtener(indicePadre);
                T hijoGanador = datos.obtener(indiceMayor);
                datos.cambiar(indicePadre, hijoGanador);
                datos.cambiar(indiceMayor, padreOriginal);

                indicePadre = indiceMayor;
            } else {
                ordenado = true;
            }


        }
    }

    /**
     * Agrega el dato a la cola, manteniendo el invariante
     * del Heap.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        datos.agregar(dato);
        heapificarHaciaArriba();
    }

    /**
     * Elimina el siguiente dato de la cola (mayor prioridad),
     * manteniendo el invariante del Heap.
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T eliminar() {
        if (this.vacio()) {
            throw new ExcepcionColaPrioridad("La cola está vacia");
        }

        T dato = datos.obtener(0);

        datos.cambiar(0, datos.obtener(datos.tamanio()-1));
        datos.eliminar();

        heapificarHaciaAbajo();

        return  dato;
    }

    /**
     * Obtiene el siguiente dato de la cola (mayor prioridad).
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T siguiente() {
        if (this.vacio()) {
            throw new ExcepcionColaPrioridad("La cola está vacia");
        }
        return datos.obtener(0);
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return datos.tamanio();
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return datos.tamanio() == 0;
    }
}
