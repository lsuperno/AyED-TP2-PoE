package org.ayed.poe.entidad;

import org.ayed.poe.Inventario;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.objetos.Arma;

public class Personaje extends Entidad {
    private int nivel;
    private int experienciaActual;
    private int experienciaProximoNivel;
    private int puntosHabilidad;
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
     * @param nivel nivel del personaje.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maxima del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     * @param experienciaActual experiencia actual del personaje.
     * @param experienciaProximoNivel experiencia necesaria para subir de nivel.
     * @param puntosHabilidad puntos de habilidad del personaje.
     */
    public Personaje(int nivel, int vidaMaxima, int manaMaximo, Casillero casilleroInicial, int experienciaActual, int experienciaProximoNivel, int puntosHabilidad) {
        super(vidaMaxima, casilleroInicial);
        this.nivel = nivel;
        this.experienciaActual = experienciaActual;
        this.experienciaProximoNivel = experienciaProximoNivel;
        this.puntosHabilidad = puntosHabilidad;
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


    /**
     * Constructor de Personaje con nivel 1.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maximo del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     */
    public Personaje(int vidaMaxima, int manaMaximo, Casillero casilleroInicial) {
        this(1, vidaMaxima, manaMaximo, casilleroInicial, 0, 50, 0);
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
    
    /**
     * Mueve el personaje en la direccion de la letra recibida por parametro.
     * @param letra letra ingresada por el jugador('w' norte, 'a' oeste, 's' sur, 'd' este).
     * @param mazmorra mazmorra actual donde está ubicado el personaje.
     * @return true si el movimiento fue valido, false en caso contrario.
     */
    public boolean moverPersonaje(char letra, Mazmorra mazmorra) {
    	int fila = this.getCasilleroActual().getFila();
    	int columna = this.getCasilleroActual().getColumna();
    	
    	switch (Character.toLowerCase(letra)) {
    		case 'w' -> fila--;
    		case 's' -> fila++;
    		case 'd' -> columna++;
    		case 'a' -> columna--;
    	}
    	Casillero baldosa = mazmorra.obtenerCasillero(fila, columna);
    	boolean movimientoValido = false;
    	if (baldosa != null && baldosa.esCaminable() && !baldosa.estaOcupado()) {
    		movimientoValido = true;
    		this.moverseACasillero(baldosa);
    	}
    	return movimientoValido;
    }
    
}
