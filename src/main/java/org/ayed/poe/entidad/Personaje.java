package org.ayed.poe.entidad;

import org.ayed.poe.ContextoDeAtaque;
import org.ayed.poe.Inventario;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.EfectoElemental;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.poe.Item;


public class Personaje extends Entidad {
    private int nivel;
    private int experienciaActual;
    private int experienciaProximoNivel;
    private int puntosHabilidad;
    private int oro;
    private int proteccion;
    private int manaMaximo;
    private int manaActual;
    private Direccion direccion;
    private Inventario inventario;
    private ContextoDeAtaque contexto;


    private Arma armaEquipada;
    private Armadura casco;
    private Armadura peto;
    private Armadura guantes;
    private Armadura pantalones;
    private Armadura botas;
    
    public enum Slot {
        ARMA, CASCO, PETO, GUANTES, PANTALONES, BOTAS
    }

    /**
     * Constructor de Personaje.
     * @param nivel nivel del personaje.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maxima del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     * @param experienciaActual experiencia actual del personaje.
     * @param experienciaProximoNivel experiencia necesaria para subir de nivel.
     * @param puntosHabilidad puntos de habilidad del personaje.
     */
    public Personaje(int nivel, int vidaMaxima, int manaMaximo, Casillero casilleroInicial, int experienciaActual, int experienciaProximoNivel, int puntosHabilidad, int oro) {
        super(vidaMaxima, casilleroInicial);
        this.nivel = nivel;
        this.experienciaActual = experienciaActual;
        this.experienciaProximoNivel = experienciaProximoNivel;
        this.puntosHabilidad = puntosHabilidad;
        this.oro = oro;
        this.proteccion = 0;
        this.manaMaximo = manaMaximo;
        this.manaActual = manaMaximo;
        this.contexto = null; // Se asignará después con setContexto()

        this.direccion = Direccion.ESTE;

        this.inventario = new Inventario(12, 12);

        this.armaEquipada = Arma.generarArmaNormal(1);
        this.casco = null;
        this.peto = null;
        this.guantes = null;
        this.pantalones = null;
        this.botas = null;
    }


    /**
     * Constructor de Personaje con nivel 1.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maximo del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     */
    public Personaje(int vidaMaxima, int manaMaximo, Casillero casilleroInicial) {
        this(1, vidaMaxima, manaMaximo, casilleroInicial, 0, 50, 0, 0);
    }


    /**
     * Aumenta la experiencia del personaje y sube de nivel si es necesario.
     * @param cantidadXP cantidad de experiencia a aumentar
     */
    public void ganarExperiencia(int cantidadXP) {
        this.experienciaActual += cantidadXP;
        while (this.experienciaActual >= this.experienciaProximoNivel) {
            subirNivel();
        }
    }


    /**
     * Sube de nivel el personaje y aumenta sus atributos (vida, mana, puntos de habilidad).
     * También restablece vida y mana
     */
    private void subirNivel() {
        this.experienciaActual -= this.experienciaProximoNivel;
        this.nivel++;
        this.puntosHabilidad++;
        this.setVidaMaxima(this.getVidaMaxima() + 10);
        this.manaMaximo += 5;
        this.setVidaActual(this.getVidaMaxima());
        this.manaActual = this.manaMaximo;
        this.experienciaProximoNivel = (int) (this.experienciaProximoNivel * 1.2);
    }

    public void atacar() {
        if (this.armaEquipada == null || this.contexto == null) {
            return;
        }

        Lista<Casillero> casillerosAfectados = this.contexto.obtenerCasillerosAfectados(
                this.getCasilleroActual(),
                this.direccion,
                this.armaEquipada.getTipoArma()
        );

        int danio = this.armaEquipada.getDanio();
        if (this.getCasilleroActual().getEfecto() == EfectoElemental.CONGELADA) {
            danio = (int) (danio * 0.8);
        }

        for (Iterador<Casillero> it = casillerosAfectados.iterador(); it.haySiguiente(); it.siguiente()) {
            Casillero c = it.dato();

            if (c != null && c.estaOcupado()) {
                Entidad ocupante = (Entidad) c.getOcupante();
                if (ocupante instanceof Monstruo) {
                    ocupante.recibirDanio(danio);
                }
            }
        }
    }
    
    /**
     * Valida que el item pasado por parametro sea Armadura.
     * 
     * @param item item a validar.
     */
    private void validarArmadura(Item item){
        if(!(item instanceof Armadura)){
            throw new IllegalArgumentException("Ranura equivocada");
        }
    }
    
    /**
     * Valida que se quiera equipar el item en la ranura correcta y lo equipa.
     * 
     * @param slot Ranura del personaje donde se quiere colocar el item.
     * @param item Item a colocar. No puede ser nulo.
     * @return Item que estaba previamente equipado.
     */
    public Item equiparItem(Slot slot, Item item){
        Item itemViejo = null;
        switch(slot){
            case ARMA: 
                if(!(item instanceof Arma)) throw new IllegalArgumentException("No se puede colocar este item como arma.");
                itemViejo = this.armaEquipada;
                this.armaEquipada = (Arma) item;
                break;
            case CASCO: 
                validarArmadura(item);
                itemViejo = this.casco;
                this.casco = (Armadura) item;
                break;
            case PETO: 
                validarArmadura(item);
                itemViejo = this.peto;
                this.peto = (Armadura) item;
                break;
            case GUANTES: 
                validarArmadura(item);
                itemViejo = this.guantes;
                this.guantes = (Armadura) item;
                break;
            case PANTALONES: 
                validarArmadura(item);
                itemViejo = this.pantalones;
                this.pantalones = (Armadura) item;
                break;
            case BOTAS: 
                validarArmadura(item);
                itemViejo = this.botas;
                this.botas = (Armadura) item;
                break;
        }
        return itemViejo;
    }
    
    /**
     * Quita un item equipado y lo coloca en el inventario destino.
     * 
     * @param slot Pieza equipada que se quiera remover.
     * @param destino inventario donde va a ser movido el item si hay lugar.
     */
    public void desequiparItem(Slot slot, Inventario destino){
        Item item = null;
        switch(slot){
            case ARMA: item = this.armaEquipada; break;
            case CASCO: item = this.casco; break;
            case PETO: item = this.peto; break;
            case GUANTES: item = this.guantes; break;
            case PANTALONES: item = this.pantalones; break;
            case BOTAS: item = this.botas; break;
        }
        if(item == null) return;
        destino.colocarItem(item);
        switch(slot){
            case ARMA: this.armaEquipada = null; break;
            case CASCO: this.casco = null; break;
            case PETO: this.peto = null; break;
            case GUANTES: this.guantes = null; break;
            case PANTALONES: this.pantalones = null; break;
            case BOTAS: this.botas = null; break;
        }
    }

    public void gastarMana(int manaGastado){
        this.manaActual -= manaGastado;
    }

    public void sumarMana(int manaSumada){
        if (this.manaActual + manaSumada > this.manaMaximo) {
            this.manaActual = this.manaMaximo;
        } else {
            this.manaActual += manaSumada;
        }
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperienciaActual(){
        return this.experienciaActual;
    }

    public int getExperienciaProximoNivel(){
        return this.experienciaProximoNivel;
    }

    public int getPuntosHabilidad(){
        return this.puntosHabilidad;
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
    
    public void setContexto(ContextoDeAtaque contexto) {
        this.contexto = contexto;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setInventario(Inventario inv){
        this.inventario = inv;
    }

    public void setDireccion(Direccion direccion) { this.direccion = direccion; }

    public Inventario getInventario() { return this.inventario; }

    public int getOro() { return this.oro; }

    public void setOro(int oro) { this.oro = oro; }
}
