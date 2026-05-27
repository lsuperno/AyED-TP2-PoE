package org.ayed.poe;

public enum Rareza {
    NORMAL(0),
    MAGICO(1),
    RARO(2),
    UNICO(5);

    private final int valor;

    Rareza(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }
}