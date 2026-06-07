package org.ayed.poe.entidad;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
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
    public Item generarLoot(int idBotin) {
        Random rand = new Random();
        boolean soltarArma = rand.nextBoolean();
        switch (this.dificultad) {
            case FACIL:
                if (soltarArma) { return Arma.generarArmaNormal(idBotin);
                } else { return Armadura.generarArmaduraNormal(idBotin);}
            case MEDIO:
                if (soltarArma) { return Arma.generarArmaMagica(idBotin);
                } else {return Armadura.generarArmaduraMagica(idBotin);}
            case DIFICIL:
                if (soltarArma) { return Arma.generarArmaRara(idBotin);
                } else { return Armadura.generarArmaduraRara(idBotin);}
            default:
                return null;
        }
    }


    @Override
    public void atacar(Entidad objetivo) {
        objetivo.recibirDanio(this.danioBase);
        //IMPLEMENTAR
    }


    /**
     *Cambia el estado de alerta del monstruo si el jugador esta en rango de detección
     * @param jugador jugador
     */
    public void alertarMonstruo(Personaje jugador) {
        if (detectarJugador(jugador)) {
            this.alertado = true;
        }
    }


    /**
     * Define si el jugador está dentro del rango de detección del monstruo para alertarlo
     * @param jugador jugador
     * @return True si está en rango, False si no
     */
    public boolean detectarJugador(Personaje jugador) {
        if (jugador.getCasilleroActual() == null || this.getCasilleroActual() == null) {
            return false;
        }
        int distanciaFila = Math.abs(this.getCasilleroActual().getFila() - jugador.getCasilleroActual().getFila());
        int distanciaCol = Math.abs(this.getCasilleroActual().getColumna() - jugador.getCasilleroActual().getColumna());
        int distanciaTotal = distanciaFila + distanciaCol;
        return distanciaTotal <= this.rangoVision;
    }


    /**
     * Mueve a una direccion aleatoria al monstruo, si no se puede mover a la direccion se mantiene en el mismo lugar
     * @param nivel mazmorra actual
     */
    public void deambular(Mazmorra nivel) {
        if (this.getCasilleroActual() == null) return;
        int nuevaFila = this.getCasilleroActual().getFila();
        int nuevaCol = this.getCasilleroActual().getColumna();
        // obtenemos una direccion random
        Direccion[] direcciones = Direccion.values();
        Direccion dirElegida = direcciones[new java.util.Random().nextInt(direcciones.length)];
        switch (dirElegida) {
            case NORTE: nuevaFila--; break;
            case SUR:   nuevaFila++; break;
            case ESTE:  nuevaCol++; break;
            case OESTE: nuevaCol--; break;
        }
        Casillero destino = nivel.obtenerCasillero(nuevaFila, nuevaCol);
        if (destino != null && destino.esCaminable() && !destino.estaOcupado()) {
            this.moverseACasillero(destino);
        }
    }


    /**
     * HACER TURNO DE MONSTRUO
     * SI NOTALERTADO DEAMBULAR
     * SI ALERTADO PERO NO EN RANGO ATAQUE PATHFINDING
     * SI ESTA EN RANGO DE ATACAR ATACA
     */


    public int getDanioBase() { return danioBase; }

    public int getRangoVision() { return rangoVision; }

    public DificultadMonstruo getDificultad() { return dificultad; }

    public boolean isAlertado() { return alertado; }

    public void setAlertado(boolean alertado) { this.alertado = alertado; }

    public int getXpOtorgada() {return xpOtorgada;}

}