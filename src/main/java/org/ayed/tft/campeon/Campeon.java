package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.objeto.Objeto;

/**
 * Campeón del juego.
 * <p>
 * Lleva estadísticas base que escalan con su cantidad de estrellas, hasta tres
 * objetos equipados que las bonifican, y el estado que necesita para combatir:
 * vida actual y maná acumulado, entre otros.
 */
public class Campeon {
    /**
     * Constructor de Campeon.
     * <p>
     * El campeón se crea con una estrella, con la vida completa, sin maná, y
     * con todas las estadísticas base que sean necesarias.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base   Estadísticas base, sin escalar y sin objetos.
     *               No puede ser nula.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la rareza o las
     *                                  estadísticas son nulas.
     */
    public Campeon(String nombre, Rareza rareza, Estadisticas base) {
        // TODO: Completar.
    }

    /**
     * Constructor de copia de Campeon.
     * <p>
     * Crea un campeón con el mismo nombre, rareza, estadísticas base y cantidad de
     * estrellas que el original, con la vida completa, sin maná y sin objetos.
     *
     * @param campeon Campeón a copiar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public Campeon(Campeon campeon) {
        // TODO: Completar.
    }

    /**
     * Obtiene el nombre del campeón.
     *
     * @return el nombre del campeón.
     */
    public String obtenerNombre() {
        // TODO: Completar.
        return "";
    }

    /**
     * Obtiene la rareza del campeón.
     *
     * @return la rareza del campeón.
     */
    public Rareza obtenerRareza() {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de estrellas del campeón.
     *
     * @return la cantidad de estrellas, entre una y el máximo que un campeón
     *         puede alcanzar.
     */
    public int obtenerEstrellas() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Sube al campeón una estrella.
     * <p>
     * El campeón queda con la vida completa y sin maná.
     *
     * @throws IllegalStateException si el campeón ya alcanzó el máximo de estrellas.
     */
    public void subirEstrella() {
        // TODO: Completar.
    }

    /**
     * Obtiene el valor efectivo de una estadística.
     * <p>
     * Es el valor base escalado por la cantidad de estrellas, más la suma de las
     * bonificaciones de todos los objetos equipados.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor efectivo de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerEstadistica(Estadistica estadistica) {
        // TODO: Completar.
        return 0;
    }

    /**
     * Equipa un objeto al campeón.
     *
     * @param objeto Objeto a equipar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     * @throws ObjetosLlenosException   si el campeón ya lleva la cantidad máxima de objetos.
     */
    public void equipar(Objeto objeto) {
        // TODO: Completar.
    }

    /**
     * Quita del campeón el objeto que ocupa la posición indicada.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto desequipar(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de objetos que el campeón lleva equipados.
     *
     * @return la cantidad de objetos equipados.
     */
    public int obtenerCantidadObjetos() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene el objeto que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Devuelve al campeón a su estado inicial de combate.
     * <p>
     * La vida vuelve a su valor máximo y el maná acumulado vuelve a cero. No altera
     * las estrellas del campeón ni los objetos que lleva equipados.
     */
    public void reiniciar() {
        // TODO: Completar.
    }

    /**
     * Obtiene la vida que le queda al campeón.
     *
     * @return la vida actual, nunca menor a cero.
     */
    public int obtenerVidaActual() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Descuenta daño de la vida del campeón.
     * <p>
     * La vida nunca queda por debajo de cero.
     *
     * @param danio Daño a descontar.
     *              No puede ser negativo.
     * @throws IllegalArgumentException si el daño es negativo.
     */
    public void recibirDanio(int danio) {
        // TODO: Completar.
    }

    /**
     * Indica si el campeón sigue en combate.
     *
     * @return true si le queda vida, false si fue derrotado.
     */
    public boolean estaVivo() {
        // TODO: Completar.
        return false;
    }

    /**
     * Obtiene el maná acumulado por el campeón.
     *
     * @return el maná actual.
     */
    public int obtenerMana() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Ataca a otro campeón.
     * <p>
     * Descuenta al objetivo el daño del campeón, afectado por una variación
     * aleatoria, y suma al atacante el maná que gana por atacar.
     *
     * @param objetivo  Campeón atacado.
     *                  No puede ser nulo y debe estar vivo.
     * @param rng       Fuente de aleatoriedad con la que se calcula la variación de daño.
     *                  No puede ser nula.
     * @throws IllegalArgumentException si el objetivo o la fuente de aleatoriedad son nulos.
     * @throws IllegalStateException    si el campeón atacante fue derrotado.
     */
    public void atacar(Campeon objetivo, RNG rng) {
        // TODO: Completar.
    }

    /**
     * Compara este campeón con otro objeto.
     * <p>
     * Dos campeones son iguales si tienen el mismo nombre y la misma cantidad de
     * estrellas.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo campeón, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
        // TODO: Completar.
        return false;
    }

    /**
     * Calcula el código de hash del campeón.
     * <p>
     * Dos campeones iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        // TODO: Completar.
        return 0;
    }
}
