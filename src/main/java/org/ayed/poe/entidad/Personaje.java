package org.ayed.poe.entidad;

import org.ayed.poe.Inventario;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.objetos.Arma;

public class Personaje extends Entidad {
    private int nivel;
    private int proteccion;
    private int manaMaximo;
    private int manaActual;
    private Inventario inventario;

    private Arma armaEquipada;
    private Armadura casco;
    private Armadura peto;
    private Armadura guantes;
    private Armadura pantalones;
    private Armadura botas;

    //yo incluiría cuando esté implementado el árbol de habilidades, un árbol con las pasivas ya adquiridas
    //más un entero que sea para los puntos disponibles


    /**
     * Constructor de Personaje.
     * @param nivel
     * @param vidaMaxima
     * @param manaMaximo
     * @param casilleroInicial
     */
    public Personaje(int nivel, int vidaMaxima, int manaMaximo, Casillero casilleroInicial) {
        super(vidaMaxima, casilleroInicial);
        this.nivel = nivel;
        this.proteccion = 0;
        this.manaMaximo = manaMaximo;
        this.manaActual = manaMaximo;

        this.inventario = new Inventario(12, 12);

        this.armaEquipada = null;
        this.casco = null;
        this.peto = null;
        this.guantes = null;
        this.pantalones = null;
        this.botas = null;


    }


    @Override
    public void atacar(Entidad objetivo) {
        //implementar.
    }


    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public int getProteccion() {
        return proteccion;
    }

    public void setProteccion(int proteccion) {
        this.proteccion = proteccion;
    }

    public int getManaMaximo() {
        return manaMaximo;
    }

    public void setManaMaximo(int manaMaximo) {
        this.manaMaximo = manaMaximo;
    }

    public int getManaActual() {
        return manaActual;
    }

    public void setManaActual(int manaActual) {
        this.manaActual = manaActual;
    }

    public Arma getArmaEquipada() {
        return armaEquipada;
    }

    public void setArmaEquipada(Arma armaEquipada) {
        this.armaEquipada = armaEquipada;
    }

    public Armadura getCasco() {
        return casco;
    }

    public void setCasco(Armadura casco) {
        this.casco = casco;
    }

    public Armadura getPeto() {
        return peto;
    }

    public void setPeto(Armadura peto) {
        this.peto = peto;
    }

    public Armadura getGuantes() {
        return guantes;
    }

    public void setGuantes(Armadura guantes) {
        this.guantes = guantes;
    }

    public Armadura getPantalones() {
        return pantalones;
    }

    public void setPantalones(Armadura pantalones) {
        this.pantalones = pantalones;
    }

    public Armadura getBotas() {
        return botas;
    }

    public void setBotas(Armadura botas) {
        this.botas = botas;
    }
}
