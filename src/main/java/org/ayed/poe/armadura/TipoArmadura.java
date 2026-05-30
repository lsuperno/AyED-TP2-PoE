package org.ayed.poe.armadura;

import org.ayed.poe.objetos.TipoArma;

public enum TipoArmadura {
    CASCO(0),
    PETO(1),
    GUANTES(2),
    PANTALONES(3),
    BOTAS(4);

    private final int valor;

    TipoArmadura(int valor) {
        this.valor = valor;
    }
    public int getValor() {
        return valor;
    }
}
