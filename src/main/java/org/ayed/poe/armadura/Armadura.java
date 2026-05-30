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

    public int getDefensa() {
        return defensa;
    }

    public TipoArmadura getTipoArmadura() {
        return tipoArmadura;
    }

    private TipoArmadura generarTipoRandom(){
        return TipoArmadura.values()[new java.util.Random().nextInt(TipoArmadura.values().length)];
    }

    public Armadura generarArmaduraNormal(int id){
        return new Armadura(id, 1,Rareza.NORMAL, generarTipoRandom());
    }

    public Armadura generarArmaduraMagica(int id){
        int defensaRandom = new java.util.Random().nextInt(4) + 2;
        return new Armadura(id, defensaRandom, Rareza.MAGICO, generarTipoRandom());
    }

    public Armadura generarArmaduraRara(int id){
        int defensaRandom = new java.util.Random().nextInt(5) + 6;
        return new Armadura(id, defensaRandom, Rareza.RARO, generarTipoRandom());
    }





}
