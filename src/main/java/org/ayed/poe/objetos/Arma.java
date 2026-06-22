package org.ayed.poe.objetos;

import org.ayed.poe.Item;
import org.ayed.poe.Rareza;

import java.util.Random;

public class Arma extends Item {
    private int danio;
    private TipoArma tipoArma;

    /**
     * Constructor de una Arma.
     * @param id id del arma
     * @param rareza rareza del arma
     * @param tipoArma tipo de arma
     * @param danio danio del arma
     */
    public Arma(int id, Rareza rareza, TipoArma tipoArma, int danio) {
        super(id, 1,2, rareza);
        this.danio = danio;
        this.tipoArma = tipoArma;
    }

    public int getDanio() {
        return danio;
    }

    public TipoArma getTipoArma() {
        return tipoArma;
    }

    public void setDanio(int danio) {
        this.danio = danio;
    }

    public void setTipoArma(TipoArma tipoArma) {
        this.tipoArma = tipoArma;
    }

    /**
     * Genera un arma de rareza NORMAL con daño y tipo aleatorios.
     * El daño estará entre 1 y 10.
     *
     * @param id El identificador único para el arma.
     * @return una nueva instancia de Armas con rareza NORMAL.
     */
    public static Arma generarArmaNormal(int id) {
        int danioRandom = new Random().nextInt(10) + 1;
        TipoArma tipoArmaRandom = TipoArma.values()[new Random().nextInt(TipoArma.values().length)];
        return new Arma(id, Rareza.NORMAL, tipoArmaRandom, danioRandom);
    }

    /**
     * Genera un arma de rareza MAGICO con daño y tipo aleatorios.
     * El daño estará entre 10 y 25.
     *
     * @param id El identificador único para el arma.
     * @return una nueva instancia de Armas con rareza MAGICO.
     */
    public static Arma generarArmaMagica(int id) {
        Random random = new Random();
        int danioRandom = random.nextInt(25 - 10 + 1) + 10;
        TipoArma tipoArmaRandom = TipoArma.values()[random.nextInt(TipoArma.values().length)];
        return new Arma(id, Rareza.MAGICO, tipoArmaRandom, danioRandom);
    }

    /**
     * Genera un arma de rareza RARO con daño y tipo aleatorios.
     * El daño estará entre 25 y 50.
     *
     * @param id El identificador único para el arma.
     * @return una nueva instancia de Armas con rareza RARO.
     */
    public static Arma generarArmaRara(int id) {
        Random random = new Random();
        int danioRandom = random.nextInt(50 - 25 + 1) + 25;
        TipoArma tipoArmaRandom = TipoArma.values()[random.nextInt(TipoArma.values().length)];
        int anchoRandom = random.nextInt(4) + 1;
        int altoRandom = random.nextInt(4) + 1;
        return new Arma(id, Rareza.RARO, tipoArmaRandom, danioRandom);
    }

    public String toString(){
        return this.tipoArma.toString();
    }
}
