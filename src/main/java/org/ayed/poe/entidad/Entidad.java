package org.ayed.poe.entidad;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.mazmorra.EfectoElemental;


public abstract class Entidad {
    private int vidaMaxima;
    private int vidaActual;
    private Casillero casilleroActual;

    /**
     * Constructor de Entidad.
     * @param vidaMaxima vida maxima de la entidad
     * @param casilleroInicial casillero inicial de la entidad
     */
    public Entidad(int vidaMaxima, Casillero casilleroInicial) {
        this.vidaMaxima = vidaMaxima;
        this.vidaActual = vidaMaxima;
        this.casilleroActual = casilleroInicial;
        if (this.casilleroActual != null) {
            this.casilleroActual.colocarOcupante(this);
        }
    }


    /**
     * Determina si una entidad está viva o muerto.
     * @return true si la entidad está viva, false en caso contrario
     */
    public boolean estaVivo() {
        return this.vidaActual > 0;
    }


    /**
     * Recibe un danio que reduce la vida actual de la entidad y la actualiza.
     * Si la entidad está ubicada en un casillero eléctrico el danio es multiplicado por 1.2.
     * Si la vida actual es menor o igual a 0 se establece como 0.
     * @param cantidad cantidad de danio que se recibe la entidad
     */
    public void recibirDanio(int cantidad) {
        int danio = cantidad;
        if (this.casilleroActual.getEfecto() == EfectoElemental.ELECTRIFICADA)
            danio = (int) (danio * 1.2);
        this.vidaActual -= danio;
        if (this.vidaActual <= 0) {
            this.vidaActual = 0;
        }
    }

    /**
     * Mueve la entidad a un nuevo casillero.
     * Si la entidad se mueve a un casillero incendiado recibe 5 de danio
     * @param nuevoCasillero casillero al cual mover la entidad
     */
    public void moverseACasillero(Casillero nuevoCasillero) {
        if (nuevoCasillero.esCaminable() && !nuevoCasillero.estaOcupado()) {
            if (this.casilleroActual != null) {
                this.casilleroActual.removerOcupante();
            }
            this.casilleroActual = nuevoCasillero;
            nuevoCasillero.colocarOcupante(this);
            if (nuevoCasillero.getEfecto() == EfectoElemental.INCENDIADA) {
                this.recibirDanio(5);
            }
        }
    }
    
    /**
     * Obtiene el valor máximo de puntos de vida de la entidad.
     * @return La vida máxima permitida.
     */
    public int getVidaMaxima() { return vidaMaxima; }
    
    /**
     * Otorga un nuevo tope máximo de puntos de vida a la entidad.
     * @param vidaMaxima La nueva vida máxima.
     */
    public void setVidaMaxima(int vidaMaxima) { this.vidaMaxima = vidaMaxima; }
    
    /**
     * Obtiene los puntos de vida que posee la entidad en el turno actual.
     * @return La vida actual.
     */
    public int getVidaActual() { return vidaActual; }
    
    /**
     * Actualiza el valor de los puntos de vida actuales de la entidad.
     * @param vidaActual El nuevo valor de vida actual.
     */
    public void setVidaActual(int vidaActual) { this.vidaActual = vidaActual; }
    
    /**
     * Devuelve el casillero de la mazmorra donde está posicionada la entidad.
     * @return El casillero actual.
     */
    public Casillero getCasilleroActual() { return casilleroActual; }




}