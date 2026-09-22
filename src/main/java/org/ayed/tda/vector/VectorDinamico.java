package org.ayed.tda.vector;

/**
 * Implementación de un Vector Dinámico.
 * <p>
 * Esta estructura de datos crece automáticamente cuando se llena y libera memoria
 * cuando se vacía significativamente. Permite acceso aleatorio, inserción y
 * eliminación de elementos.
 * <p>
 * Los métodos que modifican la estructura del vector (como {@link #agregar(Object, int)} y
 * {@link #eliminar(int)}) desplazan los elementos según sea necesario.
 *
 * @param <T> Tipo de dato a almacenar en el vector.
 */
public class VectorDinamico<T> {
    // La capacidad inicial NO se puede cambiar.
    private static final int CAPACIDAD_INICIAL = 0;
    private T[] datos;
    private int cantidadElementos;

    /**
     * Constructor de Vector.
     * Inicializa un vector con capacidad inicial 0.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico() {
        this.datos = (T[]) new Object[CAPACIDAD_INICIAL];
    }

    /**
     * Constructor de copia de Vector.
     *
     * @param otro Vector a copiar.
     * @throws IllegalArgumentException si el vector a copiar es nulo.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico(VectorDinamico<T> otro) {
        if (otro == null) {
            throw new IllegalArgumentException();
        } else {
            this.datos = (T[]) new Object[otro.datos.length];
            this.cantidadElementos = otro.cantidadElementos;
            for (int i=0; i<otro.datos.length;i++) {
                this.datos[i] = otro.datos[i];
            }
        }
    }

    /**
     * Agrega un dato al final del vector.
     * <p>
     * Si el vector está lleno, aumenta su capacidad.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        int capacidadVectorAgregado;
        if (this.cantidadElementos == this.datos.length) {
            if (this.datos.length == 0) {
                capacidadVectorAgregado = 1;
            } else {
                capacidadVectorAgregado = this.datos.length * 2;
            }
            T[] vectorAgregado = (T[]) new Object[capacidadVectorAgregado];
            for (int i=0;i<this.datos.length;i++) {
                vectorAgregado[i] = this.datos[i];
            }
            this.datos = vectorAgregado; //CAMBIA EL PUNTERO, y el gestor de basura vacía memoria vieja
        }
        this.datos[cantidadElementos] = dato;
        this.cantidadElementos++;
    }

    /**
     * Agrega un dato al vector en el índice indicado, desplazando los elementos posteriores.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = new Vector<>();
     * v.agregar(1); v.agregar(3); // [1, 3]
     * v.agregar(2, 1);            // [1, 2, 3]
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               Debe estar entre 0 y el tamaño lógico del vector (inclusive).
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor que el tamaño lógico.
     */
    public void agregar(T dato, int indice) {
        if (indice < 0 || indice > this.cantidadElementos) {
            throw new IndiceFueraDeRangoException();
        } else {
            this.agregar(dato);
            for (int i=this.cantidadElementos-1;i>indice;i--) {
                this.datos[i] = this.datos[i-1];
            }
            this.datos[indice] = dato;
        }
    }

    /**
     * Elimina el último dato del vector.
     * <p>
     * Reduce la capacidad del vector si es necesario, dependiendo de la estrategia.
     * // La estrategía será achicar el vector a la mitad si su capacidad esta al 25%
     * @return el dato eliminado.
     * @throws VectorVacioException si el vector está vacío.
     */
    public T eliminar() {
        T eliminado;
        if (this.cantidadElementos == 0) {
            throw new VectorVacioException();
        } else {
            eliminado = this.datos[cantidadElementos-1];
            this.datos[cantidadElementos-1] = null;
            this.cantidadElementos--;
            if (cantidadElementos <= (this.datos.length / 2)) {
                T[] vectorChico = (T[]) new Object[this.datos.length / 2];
                for (int i = 0; i < this.cantidadElementos; i++) {
                    vectorChico[i] = this.datos[i];
                }
                this.datos = vectorChico;
            }
        }
        return eliminado;
    }

    /**
     * Elimina el dato del vector en el índice indicado, desplazando los elementos posteriores.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = ...; // [1, 2 3],
     * v.eliminar(1);           // [1, 3]
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato eliminado.
     * @throws VectorVacioException        si el vector está vacío.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T eliminar(int indice) {
        T eliminado;
        if (this.cantidadElementos == 0) {
            throw new VectorVacioException();
        } else {
            if (indice < 0 || indice >= this.cantidadElementos) {
                throw new IndiceFueraDeRangoException();
            } else {
                eliminado = this.datos[indice];
                for (int i=indice;i<this.cantidadElementos-1;i++) {  // [1, 2 3]
                    this.datos[i] = this.datos[i+1];
                }
                this.datos[cantidadElementos-1] = null;
                this.cantidadElementos--;
            }
        }
        return eliminado;
    }

    /**
     * Obtiene el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato en el índice indicado.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= this.cantidadElementos) {
            throw new IndiceFueraDeRangoException();
        } else {
            return this.datos[indice];
        }
    }

    /**
     * Modifica ;el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a modificar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @param dato   Nuevo dato.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public void cambiar(int indice, T dato) {
        if (indice < 0 || indice >= this.cantidadElementos) {
            throw new IndiceFueraDeRangoException();
        } else {
            this.datos[indice] = dato;
        }
    }

    /**
     * Obtiene el tamaño lógico del vector (cantidad de elementos almacenados).
     *
     * @return el tamaño del vector.
     */
    public int tamanio() {
        return this.cantidadElementos;
    }

    /**
     * Obtiene el tamaño físico actual del vector (capacidad).
     * <p>
     * NOTA: Este método es únicamente para probar el comportamiento dinámico.
     *
     * @return la capacidad actual del vector.
     */
    public int capacidad() {
        return datos.length;
    }

    /**
     * Evalúa si el vector está vacío.
     *
     * @return true si el vector está vacío.
     */
    public boolean vacio() {
        boolean vacio = false;
        if (this.cantidadElementos == 0) {
            vacio = true;
        }
        return vacio;
    }
}
