package org.ayed.poe.armadura;

import org.ayed.poe.Item;
import org.ayed.poe.Rareza;

public class Armadura extends Item {
    private int defensa;
    private TipoArmadura tipoArmadura;

    public Armadura(int id, int defensa, Rareza rareza, TipoArmadura tipoArmadura) {
        super(id, 1,1, rareza);
        this.defensa = defensa;
        this.tipoArmadura = tipoArmadura;
    }

    public Armadura(int id, int ancho, int alto, int defensa, Rareza rareza, TipoArmadura tipoArmadura) {
        super(id, ancho, alto, rareza);
        this.defensa = defensa;
        this.tipoArmadura = tipoArmadura;
    }

    public int getDefensa() {
        return defensa;
    }

    public TipoArmadura getTipoArmadura() {
        return tipoArmadura;
    }

    private static TipoArmadura generarTipoRandom(){
        return TipoArmadura.values()[new java.util.Random().nextInt(TipoArmadura.values().length)];
    }

    private static Armadura crearArmaduraConDimensiones(int id, int defensa, Rareza rareza) {
        TipoArmadura tipo = generarTipoRandom();
        int ancho = 1;
        int alto = 1;

        switch (tipo) {
            case CASCO:
                ancho = 1;
                alto = 2;
                break;
            case PETO:
                ancho = 2;
                alto = 2;
                break;
            case GUANTES:
                ancho = 2;
                alto = 1;
                break;
            case PANTALONES:
                ancho = 2;
                alto = 4;
                break;
            case BOTAS:
                ancho = 1;
                alto = 2;
                break;
        }
        return new Armadura(id, ancho, alto, defensa, rareza, tipo);
    }

    public static Armadura generarArmaduraNormal(int id){
        return crearArmaduraConDimensiones(id, 1, Rareza.NORMAL);
    }

    public static Armadura generarArmaduraMagica(int id){
        int defensaRandom = new java.util.Random().nextInt(4) + 2;
        return crearArmaduraConDimensiones(id, defensaRandom, Rareza.MAGICO);
    }

    public static Armadura generarArmaduraRara(int id){
        int defensaRandom = new java.util.Random().nextInt(5) + 6;
        return crearArmaduraConDimensiones(id, defensaRandom, Rareza.RARO);
    }
}
