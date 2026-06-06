package org.ayed.poe.entidad;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.Item;
import java.util.Random;

public class Monstruo extends Entidad {
    private boolean alertado;
    private int danioBase;
    private int rangoVision;
    private DificultadMonstruo dificultad;
    private int xpOtorgada;

    /**
     * Constructor del Monstruo
     */
    public Monstruo(int vidaMaxima, int danioBase, int rangoVision, DificultadMonstruo dificultad, Casillero casilleroInicial, int xpOtorgada) {
        super(vidaMaxima, casilleroInicial);
        this.danioBase = danioBase;
        this.rangoVision = rangoVision;
        this.dificultad = dificultad;
        this.alertado = false;
        this.xpOtorgada = xpOtorgada;
    }


    /**
     * Genera un monstruo acorde al nivel del jugador
     * @param nivelJugador nivel del jugador
     * @param casillero casillero en donde posicionar al monstruo
     * @return Monstruo generado
     */
    public static Monstruo generarMonstruoPorNivel(int nivelJugador, Casillero casillero) {
        if (nivelJugador <= 3) {
            return new Monstruo(20, 3, 3, DificultadMonstruo.FACIL, casillero, 10);
        } else if (nivelJugador <= 6) {
            return new Monstruo(50, 8, 5, DificultadMonstruo.MEDIO, casillero, 25);
        } else {
            return new Monstruo(100, 15, 7, DificultadMonstruo.DIFICIL, casillero, 60);
        }
    }

    /**
     * Genera un ítem basado en la dificultad del monstruo.
     * @param idBotin El ID que se le asignará al nuevo ítem.
     * @return El Item generado.
     */
    public Item soltarBotin(int idBotin) {
        Random rand = new Random();
        boolean soltarArma = rand.nextBoolean();
        switch (this.dificultad) {
            case FACIL:
                if (soltarArma) {
                    Arma.generarArmaNormal(idBotin);
                } else {Armadura.generarArmaduraNormal(idBotin);}
            case MEDIO:
                if (soltarArma) {
                    Arma.generarArmaMagica(idBotin);
                } else {Armadura.generarArmaduraMagica(idBotin);}
            case DIFICIL:
                if (soltarArma) {
                    Arma.generarArmaRara(idBotin);
                } else {Armadura.generarArmaduraRara(idBotin);}
            default:
                return null;
        }
    }


    @Override
    public void atacar(Entidad objetivo) {
        objetivo.recibirDanio(this.danioBase);
    }

    public boolean AlertarMonstruo(Personaje jugador) {
        if (jugador.getCasilleroActual() == null || this.getCasilleroActual() == null) {
            return false;
        }
        int distanciaFila = Math.abs(this.getCasilleroActual().getFila() - jugador.getCasilleroActual().getFila());
        int distanciaCol = Math.abs(this.getCasilleroActual().getColumna() - jugador.getCasilleroActual().getColumna());
        int distanciaTotal = distanciaFila + distanciaCol;
        return distanciaTotal <= this.rangoVision;
    }

    public int getDanioBase() { return danioBase; }

    public int getRangoVision() { return rangoVision; }

    public DificultadMonstruo getDificultad() { return dificultad; }

    public boolean isAlertado() { return alertado; }

    public void setAlertado(boolean alertado) { this.alertado = alertado; }

    public int getXpOtorgada() {return xpOtorgada;}

}