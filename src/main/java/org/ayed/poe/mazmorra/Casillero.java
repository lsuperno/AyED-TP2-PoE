package org.ayed.poe.mazmorra;

import org.ayed.poe.Item;
import org.ayed.poe.entidad.Entidad;
import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;

public class Casillero {

    private final int fila;
    private final int columna;
    private final TipoTerreno terreno;
    private boolean esEntrada;
    private boolean esSalida;
    private EfectoElemental efecto;
    private Entidad ocupante;
    private Item loot;


    /**
     * Constructor del Casillero.
     * Por defecto, no tiene ocupante.
     *
     * @param fila La fila del casillero en la grilla.
     * @param columna La columna del casillero en la grilla.
     * @param terreno El tipo de terreno del casillero.
     * @param efecto El efecto elemental aplicado al casillero.
     */
    public Casillero(int fila, int columna, TipoTerreno terreno, EfectoElemental efecto) {
        this.fila = fila;
        this.columna = columna;
        this.terreno = terreno;
        this.setEfecto(efecto);
        this.ocupante = null;
        this.esEntrada = false;
        this.esSalida = false;
    }


    /**
     * Constructor del Casillero.
     * Por defecto, no tiene efecto elemental ni ocupante.
     *
     * @param fila La fila del casillero en la grilla.
     * @param columna La columna del casillero en la grilla.
     * @param terreno El tipo de terreno del casillero.
     */
    public Casillero(int fila, int columna, TipoTerreno terreno) {
        this(fila, columna, terreno, EfectoElemental.NINGUNO);
    }


    /**
     * Coloca una entidad en el casillero. Lanza excepciones si la celda es inválida.
     *
     * @throws IllegalStateException si se intenta colocar una entidad en una pared o si ya hay una entidad en el casillero.
     * @param nuevoOcupante La entidad a colocar.
     */
    public void colocarOcupante(Entidad nuevoOcupante) {
        if (!esCaminable()) {
            throw new IllegalStateException("No se puede colocar una entidad en una pared.");
        }
        if (estaOcupado()) {
            throw new IllegalStateException("El casillero ya está ocupado");
        }
        this.ocupante = nuevoOcupante;
    }


    /**
     * Libera el casillero cuando la entidad se mueve o muere.
     */
    public void removerOcupante() {
        this.ocupante = null;
    }


    /**
     * Determina si un casillero es caminable
     * @return true si el terreno es piso, false en caso contrario
     */
    public boolean esCaminable() {
        return this.terreno == TipoTerreno.PISO;
    }


    /**
     * Determina si la celda está ocupada
     * @return True si esta ocupada, false en caso contrario
     */
    public boolean estaOcupado() {
        return this.ocupante != null;
    }


    /**
     * Asigna un efecto elemental.
     *
     * @param nuevoEfecto El efecto elemental a aplicar.
     * @throws IllegalStateException si se intenta aplicar un efecto elemental a una celda no caminable.
     */
    public void setEfecto(EfectoElemental nuevoEfecto) {
        if (nuevoEfecto != EfectoElemental.NINGUNO && !esCaminable()) {
            throw new IllegalStateException("No se puede aplicar un efecto elemental a una celda no caminable.");
        }
        this.efecto = nuevoEfecto;
    }


    //despues agregar los metodos para lo relacionado al loot


    public int getFila() {
        return this.fila;
    }


    public int getColumna() {
        return this.columna;
    }


    public TipoTerreno getTerreno() {
        return this.terreno;
    }


    public EfectoElemental getEfecto() {
        return this.efecto;
    }


    public boolean isEsEntrada() {
        return esEntrada;
    }

    public void setEsEntrada(boolean esEntrada) {
        this.esEntrada = esEntrada;
    }

    public boolean isEsSalida() {
        return esSalida;
    }

    public void setEsSalida(boolean esSalida) {
        this.esSalida = esSalida;
    }

    public void setLoot(Item itemLoot) { this.loot = itemLoot; }

    public Item getLoot() { return this.loot; }

    public boolean tieneLoot() { return this.loot != null; }


    public Object getOcupante() {
        return this.ocupante;
    }

    public String toString() {
        if (this.estaOcupado()) {
            if (this.ocupante instanceof Personaje) {
                return "P";
            } else if (this.ocupante instanceof Monstruo) {
                return "M";
            }
        }
        if (this.esEntrada) {
            return "P";
        }
        if (this.esSalida) {
            return "S";
        }
        if (tieneLoot()) {
            return "L";
        }
        if (this.terreno == TipoTerreno.PARED) {
            return "P";
        }
        return switch (this.efecto) {
            case ELECTRIFICADA -> "E";
            case CONGELADA -> "C";
            case INCENDIADA -> "I";
            case NINGUNO -> " ";
        };
    }
    public void setEsPuerta(boolean esEntrada) {

    }
}
