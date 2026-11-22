package org.ayed.tft.campeon;

import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.CategoriaSinergia;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.sinergia.SinergiaConfigurada;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.habilidad.Habilidad;

import java.util.EmptyStackException;
import java.util.Objects;

/**
 * Campeón del juego.
 * <p>
 * Lleva estadísticas base que escalan con su cantidad de estrellas, hasta tres
 * objetos equipados que las bonifican, y el estado que necesita para combatir:
 * vida actual y maná acumulado, entre otros.
 */
public class Campeon {
    private final String nombre;
    private final String abreviatura;
    private final Rareza rareza;
    private final Estadisticas base;
    private final EstrellaGuardiana estrellaGuardiana;
    private final Tipo tipo;
    private final VectorDinamico<Sinergia> sinergias;
    private final Habilidad habilidad;
    private int nivelEstrella;
    private int vidaActual;
    private int manaActual;

    // ----- NOTA PERSONAL -----
    // también creo el lugar para almacenar objetos. Se usa una interfaz "Objeto" para que
    //sirva tanto para componentes como para objetos completos
    // Objeto[] dice dos cosas: que es un vector y que en ese vector solo van instancias
    // de la interfaz objeto
     //
    private VectorEstatico<Objeto> equipamiento;
    private int cantidadObjetos;

    /**
     * Crea un campeón con los rasgos predeterminados Sol y Guerrero.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base Estadísticas base, sin escalar y sin objetos.
     *             No puede ser nula.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o algún argumento es nulo.
     */
    public Campeon(String nombre, Rareza rareza, Estadisticas base) {
        this(nombre, rareza, base, EstrellaGuardiana.SOL, Tipo.GUERRERO);
    }

    /**
     * Crea un campeón con sus rasgos asignados explícitamente y sin habilidad asignada.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base Estadísticas base, sin escalar y sin objetos.
     *             No puede ser nula.
     * @param estrellaGuardiana Estrella guardiana del campeón.
     *                          No puede ser nula.
     * @param tipo Tipo del campeón.
     *             No puede ser nulo.
     * @throws IllegalArgumentException si algún argumento es nulo o el nombre es vacío.
     */
    public Campeon(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo) {
        this(nombre, rareza, base, estrellaGuardiana, tipo, null);
    }

    /**
     * Crea un campeón con sus rasgos y habilidad.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base Estadísticas base, sin escalar y sin objetos.
     *             No puede ser nula.
     * @param estrellaGuardiana Estrella guardiana del campeón.
     *                          No puede ser nula.
     * @param tipo Tipo del campeón.
     *             No puede ser nulo.
     * @param habilidad Habilidad del campeón; puede ser nula mientras no se haya asignado.
     * @throws IllegalArgumentException si algún argumento requerido es nulo o el nombre es vacío.
     */
    public Campeon(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo,
            Habilidad habilidad) {
        this(nombre, rareza, base, estrellaGuardiana, tipo, habilidad, null);
    }

    private Campeon(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo,
            Habilidad habilidad,
            VectorDinamico<Sinergia> sinergiasConfiguradas) {
        this(
                nombre,
                rareza,
                base,
                estrellaGuardiana,
                tipo,
                habilidad,
                sinergiasConfiguradas,
                null);
    }

    private Campeon(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo,
            Habilidad habilidad,
            VectorDinamico<Sinergia> sinergiasConfiguradas,
            String abreviatura) {
        if (nombre == null || nombre.isEmpty() || rareza == null || base == null
                || (sinergiasConfiguradas == null
                        && (estrellaGuardiana == null || tipo == null))
                || (sinergiasConfiguradas != null && !sinergiasValidas(sinergiasConfiguradas))
                || (abreviatura != null && !abreviatura.matches("[A-Z0-9]{4}"))) {
            throw new IllegalArgumentException();
        } else {
            this.nombre = nombre;
            this.abreviatura = abreviatura;
            this.rareza = rareza;
            this.base = base;
            this.sinergias = sinergiasConfiguradas == null
                    ? crearSinergiasPredeterminadas(estrellaGuardiana, tipo)
                    : copiarSinergias(sinergiasConfiguradas);
            this.estrellaGuardiana = estrellaGuardiana == null
                    ? buscarEstrellaGuardiana(this.sinergias)
                    : estrellaGuardiana;
            this.tipo = tipo == null ? buscarTipo(this.sinergias) : tipo;
            this.habilidad = habilidad;
            this.nivelEstrella = 1;
            this.vidaActual = base.obtenerValor(Estadistica.VIDA);
            //tengo que decirle de donde sacar VIDA, por eso Estadictica.VIDA. Por ser enum
            this.manaActual = 0;
            this.equipamiento = new VectorEstatico<Objeto>(3);
            this.cantidadObjetos = 0;
        }
    }

    /**
     * Crea un campeón con sinergias configuradas y sin depender de los enums
     * predeterminados.
     *
     * @param nombre Nombre del campeón.
     * @param rareza Rareza del campeón.
     * @param base Estadísticas base.
     * @param sinergias Sinergias asignadas. No puede ser nulo, vacío ni contener
     *                  elementos nulos.
     * @param habilidad Habilidad asignada; puede ser nula mientras no se asigne.
     * @return el campeón creado.
     * @throws IllegalArgumentException si algún dato obligatorio es inválido.
     */
    public static Campeon conSinergiasConfiguradas(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            VectorDinamico<Sinergia> sinergias,
            Habilidad habilidad) {
        Campeon campeon = new Campeon(nombre, rareza, base, null, null, habilidad, sinergias);
        return campeon;
    }

    /**
     * Crea un campeón con sinergias configuradas y una abreviatura de visualización.
     *
     * @param nombre Nombre del campeón.
     * @param rareza Rareza del campeón.
     * @param base Estadísticas base.
     * @param sinergias Sinergias asignadas.
     * @param habilidad Habilidad asignada.
     * @param abreviatura Identificador visual de cuatro letras o números.
     * @return el campeón creado.
     * @throws IllegalArgumentException si algún dato obligatorio es inválido.
     */
    public static Campeon conSinergiasConfiguradas(
            String nombre,
            Rareza rareza,
            Estadisticas base,
            VectorDinamico<Sinergia> sinergias,
            Habilidad habilidad,
            String abreviatura) {
        Campeon campeon = new Campeon(
                nombre, rareza, base, null, null, habilidad, sinergias, abreviatura);
        return campeon;
    }

    private static boolean sinergiasValidas(VectorDinamico<Sinergia> sinergias) {
        boolean validas = sinergias.tamanio() > 0;
        for (int i = 0; i < sinergias.tamanio(); i++) {
            if (sinergias.obtener(i) == null) {
                validas = false;
            }
        }
        return validas;
    }

    private static VectorDinamico<Sinergia> crearSinergiasPredeterminadas(
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo) {
        VectorDinamico<Sinergia> sinergias = new VectorDinamico<>();
        sinergias.agregar(estrellaGuardiana);
        sinergias.agregar(tipo);
        return sinergias;
    }

    private static VectorDinamico<Sinergia> copiarSinergias(
            VectorDinamico<Sinergia> sinergiasOriginales) {
        VectorDinamico<Sinergia> copia = new VectorDinamico<>();
        for (int i = 0; i < sinergiasOriginales.tamanio(); i++) {
            copia.agregar(sinergiasOriginales.obtener(i));
        }
        return copia;
    }

    private static EstrellaGuardiana buscarEstrellaGuardiana(
            VectorDinamico<Sinergia> sinergias) {
        EstrellaGuardiana encontrada = null;
        for (int i = 0; i < sinergias.tamanio(); i++) {
            Sinergia sinergia = sinergias.obtener(i);
            if (sinergia instanceof EstrellaGuardiana estrella) {
                encontrada = estrella;
            } else if (sinergia instanceof SinergiaConfigurada configurada
                    && configurada.obtenerCategoria() == CategoriaSinergia.ESTRELLA_GUARDIANA) {
                for (EstrellaGuardiana estrella : EstrellaGuardiana.values()) {
                    if (estrella.name().equals(configurada.obtenerIdentificador())) {
                        encontrada = estrella;
                    }
                }
            }
        }
        return encontrada;
    }

    private static Tipo buscarTipo(VectorDinamico<Sinergia> sinergias) {
        Tipo encontrado = null;
        for (int i = 0; i < sinergias.tamanio(); i++) {
            Sinergia sinergia = sinergias.obtener(i);
            if (sinergia instanceof Tipo tipoConfigurado) {
                encontrado = tipoConfigurado;
            } else if (sinergia instanceof SinergiaConfigurada configurada
                    && configurada.obtenerCategoria() == CategoriaSinergia.TIPO) {
                for (Tipo tipo : Tipo.values()) {
                    if (tipo.name().equals(configurada.obtenerIdentificador())) {
                        encontrado = tipo;
                    }
                }
            }
        }
        return encontrado;
    }

    /**
     * Constructor de copia de Campeon.
     * <p>
     * Crea un campeón con la misma identidad, rasgos, habilidad y cantidad de
     * estrellas que el original, con la vida completa, sin maná y sin objetos.
     *
     * @param campeon Campeón a copiar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public Campeon(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException();
        } else {
            this.nombre = campeon.nombre;
            this.abreviatura = campeon.abreviatura;
            this.rareza = campeon.rareza;
            this.base = campeon.base;
            this.estrellaGuardiana = campeon.estrellaGuardiana;
            this.tipo = campeon.tipo;
            this.sinergias = copiarSinergias(campeon.sinergias);
            this.habilidad = campeon.habilidad;
            this.nivelEstrella = campeon.nivelEstrella;
            this.vidaActual = campeon.base.obtenerValor(Estadistica.VIDA);
            this.manaActual = 0;
            this.equipamiento = new VectorEstatico<Objeto>(3);
            this.cantidadObjetos = 0;
        }
    }

    /**
     * Obtiene el nombre del campeón.
     *
     * @return el nombre del campeón.
     */
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la abreviatura configurada, o null si el campeón no tiene una asignada.
     *
     * @return la abreviatura visual, si fue configurada.
     */
    public String obtenerAbreviatura() {
        return this.abreviatura;
    }

    /**
     * Obtiene la rareza del campeón.
     *
     * @return la rareza del campeón.
     */
    public Rareza obtenerRareza() {
        return this.rareza;
    }

    /**
     * Obtiene la estrella guardiana del campeón.
     *
     * @return su estrella guardiana, o null si solo tiene sinergias configuradas
     *         que no correspondan a una estrella predeterminada.
     */
    public EstrellaGuardiana obtenerEstrellaGuardiana() {
        return this.estrellaGuardiana;
    }

    /**
     * Obtiene el tipo del campeón.
     *
     * @return su tipo, o null si solo tiene sinergias configuradas que no
     *         correspondan a un tipo predeterminado.
     */
    public Tipo obtenerTipo() {
        return this.tipo;
    }

    /**
     * Obtiene una copia del vector de sinergias del campeón.
     *
     * @return copia de sus sinergias.
     */
    public VectorDinamico<Sinergia> obtenerSinergias() {
        VectorDinamico<Sinergia> copia = copiarSinergias(this.sinergias);
        return copia;
    }

    /**
     * Indica si el campeón tiene una habilidad asignada.
     *
     * @return true si tiene una habilidad.
     */
    public boolean tieneHabilidadAsignada() {
        return this.habilidad != null;
    }

    /**
     * Obtiene la habilidad del campeón.
     *
     * @return su habilidad.
     * @throws IllegalStateException si todavía no se le asignó una habilidad.
     */
    public Habilidad obtenerHabilidad() {
        if (this.habilidad == null) {
            throw new IllegalStateException("El campeón no tiene una habilidad asignada.");
        }
        return this.habilidad;
    }

    /**
     * Obtiene la cantidad de estrellas del campeón.
     *
     * @return la cantidad de estrellas, entre una y el máximo que un campeón
     *         puede alcanzar.
     */
    public int obtenerEstrellas() {
        return this.nivelEstrella;
    }

    /**
     * Sube al campeón una estrella.
     * <p>
     * El campeón queda con la vida completa y sin maná.
     *
     * @throws IllegalStateException si el campeón ya alcanzó el máximo de estrellas.
     */
    public void subirEstrella() {
        if (this.nivelEstrella == 3) {
            throw new IllegalStateException();
        } else {
            this.nivelEstrella++;
            this.vidaActual = this.obtenerEstadistica(Estadistica.VIDA);// de este forma obtenerEstadistica() cura
            //hasta el nuevo valor de la estadistica, luego de subir de estrella
            this.manaActual = 0;
        }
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
     * ----- ANOTACIÓN PERSONAL -----
     * Al parecer acá hay que hacer que las estadística crezca x2 si es 2estrellas y x4 si es 3 estrellas
     * Solo y solo sí la estadística es VIDA o DANIO
     * NO tienne que crecer nada si no es una de esas dos
     * -------------------------------
     */
    public int obtenerEstadistica(Estadistica estadistica) {
        if (estadistica == null) {
            throw new IllegalArgumentException();
        } else {
            int bonificacionObjetos = 0;
            for (int i = 0; i < this.obtenerCantidadObjetos(); i++ ) {
                bonificacionObjetos += this.equipamiento.obtener(i).obtenerBonificacion(estadistica);
            }
            int multiplicadorEstrella = 1; //lo estoy igualando a 1 porque el compilador se queja

            if (estadistica == Estadistica.VIDA || estadistica == Estadistica.DANIO) {
                switch (this.nivelEstrella){
                    case 2 -> multiplicadorEstrella = 2;
                    case 3 -> multiplicadorEstrella = 4;
                }
            }
            return (this.base.obtenerValor(estadistica)*multiplicadorEstrella + bonificacionObjetos);
        }
    }

    /**
     * Obtiene una estadística con una bonificación contextual.
     * <p>
     * El maná máximo no puede ser menor a uno y la cadencia no puede ser menor
     * a un ciclo.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @param bonificacion Bonificación plana que se suma a la estadística.
     * @return el valor efectivo con la bonificación aplicada.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerEstadistica(Estadistica estadistica, int bonificacion) {
        if (estadistica == null) {
            throw new IllegalArgumentException();
        }

        int valor = this.obtenerEstadistica(estadistica) + bonificacion;
        if (estadistica == Estadistica.MANA_MAXIMO && valor < 1) {
            valor = 1;
        } else if (estadistica == Estadistica.CADENCIA && valor < 1) {
            valor = 1;
        }
        return valor;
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
        if (objeto == null) {
            throw new IllegalArgumentException();
        } else if (this.cantidadObjetos == 3){
            throw new ObjetosLlenosException();
        } else {
            //uso cantidadObjetos como indice para colocar uno nuevo
            this.equipamiento.asignar(this.cantidadObjetos, objeto);
            this.cantidadObjetos++;
        }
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
        Objeto objetoRemovido;
        if (indice < 0 || indice > this.obtenerCantidadObjetos()-1) {
            throw new PosicionInvalidaException();
        } else {
            objetoRemovido = this.equipamiento.obtener(indice);
            for (int i = indice; i < this.cantidadObjetos-1; i++) {
                this.equipamiento.asignar(i, this.equipamiento.obtener(i+1));
            }
            this.cantidadObjetos--;
            //corto la referencia al último objeto, porque el garbaje collector al no se va a dar cuenta
            this.equipamiento.asignar(this.cantidadObjetos, null);
        }
        return objetoRemovido;
    }

    /**
     * Obtiene la cantidad de objetos que el campeón lleva equipados.
     *
     * @return la cantidad de objetos equipados.
     */
    public int obtenerCantidadObjetos() {
        return this.cantidadObjetos;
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
        if (indice < 0 || indice > this.obtenerCantidadObjetos()-1) {
            throw new PosicionInvalidaException();
        } else {
            return this.equipamiento.obtener(indice);
        }
    }

    /**
     * Devuelve al campeón a su estado inicial de combate.
     * <p>
     * La vida vuelve a su valor máximo y el maná acumulado vuelve a cero. No altera
     * las estrellas del campeón ni los objetos que lleva equipados.
     */
    public void reiniciar() {
        this.reiniciar(0);
    }

    /**
     * Reinicia al campeón con una bonificación adicional de vida máxima.
     *
     * @param bonificacionVida Bonificación de vida. No puede ser negativa.
     * @throws IllegalArgumentException si la bonificación es negativa.
     */
    public void reiniciar(int bonificacionVida) {
        if (bonificacionVida < 0) {
            throw new IllegalArgumentException();
        }
        this.vidaActual = this.obtenerEstadistica(Estadistica.VIDA, bonificacionVida);
        this.manaActual = 0;
    }

    /**
     * Reinicia el maná después de lanzar una habilidad.
     */
    public void reiniciarMana() {
        this.manaActual = 0;
    }

    /**
     * Aumenta el maná actual sin superar el máximo efectivo.
     *
     * @param cantidad Maná que se agrega. No puede ser negativo.
     * @param manaMaximo Maná máximo efectivo. Debe ser mayor a cero.
     * @throws IllegalArgumentException si algún valor no es válido.
     */
    public void aumentarMana(int cantidad, int manaMaximo) {
        if (cantidad < 0 || manaMaximo <= 0) {
            throw new IllegalArgumentException();
        }
        if (this.manaActual >= manaMaximo || cantidad >= manaMaximo - this.manaActual) {
            this.manaActual = manaMaximo;
        } else {
            this.manaActual += cantidad;
        }
    }

    /**
     * Restaura vida sin superar el máximo efectivo del campeón.
     *
     * @param cantidad Vida a restaurar. No puede ser negativa.
     * @param vidaMaxima Vida máxima efectiva. Debe ser mayor a cero.
     * @throws IllegalArgumentException si algún valor no es válido.
     */
    public void curar(int cantidad, int vidaMaxima) {
        if (cantidad < 0 || vidaMaxima <= 0) {
            throw new IllegalArgumentException();
        }
        if (this.vidaActual >= vidaMaxima || cantidad >= vidaMaxima - this.vidaActual) {
            this.vidaActual = vidaMaxima;
        } else {
            this.vidaActual += cantidad;
        }
    }

    /**
     * Obtiene la vida que le queda al campeón.
     *
     * @return la vida actual, nunca menor a cero.
     */
    public int obtenerVidaActual() {
        return this.vidaActual;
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
        if (danio < 0) {
            throw new IllegalArgumentException();
        } else {
            if ((this.vidaActual - danio) <= 0) {
                this.vidaActual = 0;
            } else {
                this.vidaActual -= danio;
            }
        }
    }

    /**
     * Indica si el campeón sigue en combate.
     *
     * @return true si le queda vida, false si fue derrotado.
     */
    public boolean estaVivo() {
        return vidaActual>0;
    }

    /**
     * Obtiene el maná acumulado por el campeón.
     *
     * @return el maná actual.
     */
    public int obtenerMana() {
        return this.manaActual;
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
        this.atacar(objetivo, rng, 0, 0);
    }

    /**
     * Ataca aplicando bonificaciones contextuales al daño y al maná ganado.
     *
     * @param objetivo Objetivo del ataque. No puede ser nulo ni estar derrotado.
     * @param rng Fuente de aleatoriedad para el daño. No puede ser nula.
     * @param bonificacionDanio Bonus plano al daño del ataque.
     * @param bonificacionMana Bonus plano al maná ganado por atacar.
     * @throws IllegalArgumentException si el objetivo no es válido o la fuente de azar es nula.
     * @throws IllegalStateException si el atacante fue derrotado.
     */
    public void atacar(
            Campeon objetivo,
            RNG rng,
            int bonificacionDanio,
            int bonificacionMana) {
        if (objetivo == null || rng == null || !objetivo.estaVivo()) {
            throw new IllegalArgumentException();
        }
        if (!this.estaVivo()) {
            throw new IllegalStateException();
        }

        int danioBase = this.obtenerEstadistica(Estadistica.DANIO, bonificacionDanio);

        // Asumiendo que te piden una variación, por ejemplo de -2 a +2
        int variacion = rng.entero(-2, 2);
        int danioTotal = danioBase + variacion;

        // Atajamos el daño negativo (es mejor 0 que negativo, para que no explote recibirDanio)
        if (danioTotal < 0) {
            danioTotal = 0;
        }

        objetivo.recibirDanio(danioTotal);
        this.manaActual += this.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE, bonificacionMana);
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
        boolean iguales = false;
        if (this == otro ) {
            iguales = true;
        } else if (otro instanceof Campeon) {
            Campeon otroCampeon = (Campeon) otro;
            if (this.nombre.equals(otroCampeon.obtenerNombre()) &&
                this.nivelEstrella == otroCampeon.obtenerEstrellas()) {
                iguales = true;
            }
        }
        return iguales;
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
        return Objects.hash(this.nombre, this.nivelEstrella);
    }
}
