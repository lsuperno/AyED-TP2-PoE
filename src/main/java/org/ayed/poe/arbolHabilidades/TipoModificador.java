package org.ayed.poe.arbolHabilidades;

/**
 * Define cómo una habilidad pasiva modifica un atributo.
 */
public enum TipoModificador {
    /**
     * Suma un valor fijo al atributo (ej: +10 de vida).
     */
    PLANO,

    /**
     * Suma un porcentaje del valor base del atributo (ej: +5% de vida).
     */
    PORCENTAJE
}
