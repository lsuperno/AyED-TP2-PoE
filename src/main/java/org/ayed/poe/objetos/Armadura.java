package org.ayed.poe.objetos;

import org.ayed.poe.Item;
import org.ayed.poe.Rareza;

public class Armadura extends Item {
    private int defensa;
    private TipoArmadura tipoArmadura;

    /**
     * Constructor de una Armadura.
     *
     * @param id           El identificador único de la armadura.
     * @param ancho        El ancho de la armadura (en celdas).
     * @param alto         La altura de la armadura (en celdas).
     * @param defensa      El valor de defensa que proporciona la armadura.
     * @param rareza       La rareza de la armadura.
     * @param tipoArmadura El tipo de armadura (CASCO, PETO, GUANTES, PANTALONES, BOTAS).
     */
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

    /**
     * Genera un tipo de armadura aleatorio.
     * @return un tipo de armadura aleatorio.
     */
    private static TipoArmadura generarTipoRandom(){
        return TipoArmadura.values()[new java.util.Random().nextInt(TipoArmadura.values().length)];
    }

    /**
     * Crea una armadura con dimensiones específicas según el tipo generado aleatoriamente.
     *
     * @param id      El identificador único de la armadura.
     * @param defensa El valor de defensa que proporciona la armadura.
     * @param rareza  La rareza de la armadura.
     * @return Una nueva instancia de Armadura con las dimensiones correspondientes a su tipo.
     */
    private static Armadura crearArmaduraConDimensiones(int id, int defensa, Rareza rareza) {
        TipoArmadura tipo = generarTipoRandom();
        int ancho = 1;
        int alto = 1;

        switch (tipo) {
            case CASCO:
                ancho = 2;
                alto = 1;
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
                ancho = 2;
                alto = 1;
                break;
        }
        return new Armadura(id, ancho, alto, defensa, rareza, tipo);
    }


    /**
     * Genera una armadura de rareza normal con defensa base de 1.
     * El tipo de armadura y sus dimensiones se generan aleatoriamente.
     *
     * @param id El identificador único de la armadura.
     * @return Una nueva instancia de Armadura con rareza NORMAL.
     */
    public static Armadura generarArmaduraNormal(int id){
        return crearArmaduraConDimensiones(id, 1, Rareza.NORMAL);
    }

    /**
     * Genera una armadura de rareza mágica con defensa aleatoria entre 2 y 5.
     * El tipo de armadura y sus dimensiones se generan aleatoriamente.
     *
     * @param id El identificador único de la armadura.
     * @return Una nueva instancia de Armadura con rareza MAGICO y defensa entre 2 y 5.
     */
    public static Armadura generarArmaduraMagica(int id){
        int defensaRandom = new java.util.Random().nextInt(4) + 2;
        return crearArmaduraConDimensiones(id, defensaRandom, Rareza.MAGICO);
    }

    /**
     * Genera una armadura de rareza rara con defensa aleatoria entre 6 y 10.
     * El tipo de armadura y sus dimensiones se generan aleatoriamente.
     *
     * @param id El identificador único de la armadura.
     * @return Una nueva instancia de Armadura con rareza RARO y defensa entre 6 y 10.
     */
    public static Armadura generarArmaduraRara(int id){
        int defensaRandom = new java.util.Random().nextInt(5) + 6;
        return crearArmaduraConDimensiones(id, defensaRandom, Rareza.RARO);
    }

    public String toString(){
        return this.tipoArmadura.toString();
    }
}
