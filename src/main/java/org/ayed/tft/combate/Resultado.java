package org.ayed.tft.combate;

/**
 * Estado en el que se encuentra un combate.
 */
public enum Resultado {
    /**
     * El combate todavía no terminó: quedan campeones vivos en ambos bandos
     * y no se agotaron los ciclos.
     */
    EN_CURSO,
    /**
     * No quedan campeones enemigos con vida.
     */
    GANAN_ALIADOS,
    /**
     * No quedan campeones aliados con vida.
     */
    GANAN_ENEMIGOS,
    /**
     * Se agotaron los ciclos con campeones vivos en ambos bandos.
     */
    EMPATE
}
