package org.ayed.poe;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.lista.Lista;

/**
 * Define un contrato para cualquier clase que pueda resolver un área de ataque
 * dentro del juego. Esto desacopla a las entidades que atacan (como el Personaje)
 * de la estructura específica del mundo en el que se encuentran (como la Mazmorra).
 */
public interface ContextoDeAtaque {

    /**
     * Obtiene la lista de casilleros que serían afectados por un ataque.
     *
     * @param origen    El casillero desde donde se origina el ataque.
     * @param direccion La dirección del ataque.
     * @param tipoArma  El tipo de arma que define el patrón de ataque.
     * @return Una lista de casilleros afectados. La lista puede estar vacía si el ataque no afecta a ningún casillero.
     */
    Lista<Casillero> obtenerCasillerosAfectados(Casillero origen, Direccion direccion, TipoArma tipoArma);
}
