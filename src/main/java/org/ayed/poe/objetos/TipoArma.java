package org.ayed.poe.objetos;

public enum TipoArma {
    ESPADA_LARGA(0),
    MAZA(1),
    ARCO(2),
    VARITA(3);

    private final int valor;

    TipoArma(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }
}
