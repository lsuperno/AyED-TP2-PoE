package org.ayed.poe;

import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.objetos.Arma;

public class Personaje {
    private int nivel;
    private int vidaMaxima;
    private int vidaActual;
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

    public Personaje(int nivel, int vidaMaxima, int manaMaximo) {
        this.nivel = nivel;
        this.vidaMaxima = vidaMaxima;
        this.vidaActual = vidaMaxima;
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

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public void setVidaMaxima(int vidaMaxima) {
        this.vidaMaxima = vidaMaxima;
    }

    public int getVidaActual() {
        return vidaActual;
    }

    public void setVidaActual(int vidaActual) {
        this.vidaActual = vidaActual;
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
