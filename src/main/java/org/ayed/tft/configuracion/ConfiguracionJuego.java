package org.ayed.tft.configuracion;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.tienda.Catalogo;

/**
 * Datos del juego construidos desde los archivos de configuración.
 */
public class ConfiguracionJuego {
    private final Catalogo catalogo;
    private final VectorDinamico<Componente> componentes;
    private final Combinador combinador;
    private final VectorDinamico<Sinergia> sinergias;
    private final VectorDinamico<DespliegueEnemigo> desplieguesEnemigos;

    /**
     * Crea el conjunto de datos cargados.
     *
     * @param catalogo Catálogo de campeones.
     * @param componentes Componentes disponibles.
     * @param combinador Combinaciones de objetos.
     * @param sinergias Definiciones de sinergias.
     * @throws IllegalArgumentException si algún dato es nulo.
     */
    public ConfiguracionJuego(
            Catalogo catalogo,
            VectorDinamico<Componente> componentes,
            Combinador combinador,
            VectorDinamico<Sinergia> sinergias,
            VectorDinamico<DespliegueEnemigo> desplieguesEnemigos) {
        if (catalogo == null || componentes == null || combinador == null || sinergias == null
                || desplieguesEnemigos == null) {
            throw new IllegalArgumentException();
        }
        this.catalogo = catalogo;
        this.componentes = copiar(componentes);
        this.combinador = combinador;
        this.sinergias = copiarSinergias(sinergias);
        this.desplieguesEnemigos = copiarDespliegues(desplieguesEnemigos);
    }

    /**
     * Obtiene el catálogo de campeones.
     *
     * @return el catálogo cargado.
     */
    public Catalogo obtenerCatalogo() {
        return this.catalogo;
    }

    /**
     * Obtiene los componentes disponibles.
     *
     * @return una copia del vector de componentes.
     */
    public VectorDinamico<Componente> obtenerComponentes() {
        VectorDinamico<Componente> copia = copiar(this.componentes);
        return copia;
    }

    /**
     * Obtiene el combinador de objetos.
     *
     * @return el combinador cargado.
     */
    public Combinador obtenerCombinador() {
        return this.combinador;
    }

    /**
     * Obtiene las definiciones de sinergias.
     *
     * @return una copia del vector de sinergias.
     */
    public VectorDinamico<Sinergia> obtenerSinergias() {
        VectorDinamico<Sinergia> copia = copiarSinergias(this.sinergias);
        return copia;
    }

    /**
     * Obtiene los campeones configurados para los combates enemigos.
     *
     * @return una copia del vector de despliegues.
     */
    public VectorDinamico<DespliegueEnemigo> obtenerDesplieguesEnemigos() {
        VectorDinamico<DespliegueEnemigo> copia = copiarDespliegues(this.desplieguesEnemigos);
        return copia;
    }

    private VectorDinamico<Componente> copiar(VectorDinamico<Componente> original) {
        VectorDinamico<Componente> copia = new VectorDinamico<>();
        for (int i = 0; i < original.tamanio(); i++) {
            copia.agregar(original.obtener(i));
        }
        return copia;
    }

    private VectorDinamico<Sinergia> copiarSinergias(VectorDinamico<Sinergia> original) {
        VectorDinamico<Sinergia> copia = new VectorDinamico<>();
        for (int i = 0; i < original.tamanio(); i++) {
            copia.agregar(original.obtener(i));
        }
        return copia;
    }

    private VectorDinamico<DespliegueEnemigo> copiarDespliegues(
            VectorDinamico<DespliegueEnemigo> original) {
        VectorDinamico<DespliegueEnemigo> copia = new VectorDinamico<>();
        for (int i = 0; i < original.tamanio(); i++) {
            copia.agregar(original.obtener(i));
        }
        return copia;
    }
}
