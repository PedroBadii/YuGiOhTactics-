package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;
import java.util.Objects;

/**
 * Objeto básico, que bonifica una única estadística.
 * <p>
 * Dos componentes pueden combinarse para formar un objeto más poderoso, que
 * ocupa un único espacio en el campeón que lo lleva.
 */

// es decir que este código debe servir para objetos solos y fusionados
public class Componente implements Objeto {
    /**
     * Constructor de Componente.
     *
     * @param nombre       Nombre del componente.
     *                     No puede ser nulo ni vacío.
     * @param estadistica  Estadística que bonifica.
     *                     No puede ser nula.
     * @param bonificacion Cantidad que suma a esa estadística.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la estadística es nula.
     */

    private final String nombre;
    private final Estadistica estadistica;
    private final int bonificacion;

    public Componente(String nombre, Estadistica estadistica, int bonificacion) {
        if (nombre == null || nombre.isEmpty() || estadistica == null) {
           throw new IllegalArgumentException();
        } else {
            this.nombre = nombre;
            this.estadistica = estadistica;
            this.bonificacion = bonificacion;
        }
    }

    public Estadistica obtenerEstadistica() {
        return estadistica;
    }

    public int obtenerBonificacionBase() {
        return bonificacion;
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    @Override
    //se va a usar para componentes y fusionados, y los fusionados van a tener más estadisticas
    //por eso se pasa la estadística como parámetro
    public int obtenerBonificacion(Estadistica estadistica) {
        //capturo el error de que pidan una estadística que no está bonificada
        int aumento;
        if (estadistica != this.estadistica) {
            aumento = 0;
        } else {
            aumento = this.bonificacion;
        }
        return aumento;
    }

    /**
     * Compara este componente con otro objeto.
     * <p>
     * Dos componentes son iguales si bonifican la misma estadística en la misma
     * cantidad y llevan el mismo nombre.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo componente, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
        //no puedo hacer el return de una porque el parametro el Object(por ser overdrive), tengo que transpormarlo primero
        //reviso que no este en el mismo lugar de memoria
        boolean esIgual = false;

        if (this == otro) {
            esIgual = true;
        } else if (otro instanceof Componente){//pregunto si otro es instancia de Componente
            Componente otroComponente = (Componente) otro; //acá me creo una copia para sacar los datos, cambio el tipo
            if (this.nombre.equals(otroComponente.nombre)
                    && this.estadistica == otroComponente.estadistica
                    && this.bonificacion == otroComponente.bonificacion) {
                esIgual = true;
            }
        }
        return esIgual;
    }

    /**
     * Calcula el código de hash del componente.
     * <p>
     * Dos componentes iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(this.nombre, this.estadistica, this.bonificacion);
    }
}
