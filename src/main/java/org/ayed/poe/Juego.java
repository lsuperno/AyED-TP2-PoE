package org.ayed.poe;

import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

/**
 * Clase principal que orquesta el juego, gestionando la mazmorra, el personaje y los monstruos.
 * Esta clase contiene la lógica pura del juego y no depende de ninguna interfaz de usuario.
 */
public class Juego {
    private Mazmorra mazmorraActual;
    private Personaje jugador;
    private Lista<Monstruo> monstruosVivos;
    private int turnos;

    /**
     * Constructor del juego. Inicializa la mazmorra, el personaje y los monstruos.
     */
    public Juego() {
        this.mazmorraActual = Mazmorra.generarMazmorraInicial();
        this.jugador = new Personaje(100, 50, null);
        this.monstruosVivos = new Lista<>();
        this.jugador.setContexto(this.mazmorraActual);
        this.mazmorraActual.poblarConEntidades(this.jugador, this.monstruosVivos);
        this.turnos = 0;
    }

    // --- Métodos de Lógica de Juego (para ser llamados por la interfaz) ---

    /**
     * Procesa la acción de ataque del jugador, y luego gestiona las consecuencias,
     * como la muerte de monstruos y la ganancia de experiencia.
     */
    public void procesarAtaqueDelJugador() {
        if (jugador == null || !jugador.estaVivo()) {
            return;
        }
        

        if(jugador.getArmaEquipada().getTipoArma() == TipoArma.VARITA && jugador.getManaActual() >= 3){
            jugador.gastarMana(3);
            jugador.atacar();
        }else{
            jugador.atacar();
        }

        Iterador<Monstruo> iterador = (Iterador<Monstruo>) monstruosVivos.iterador();
        while (iterador.haySiguiente()) {
            Monstruo monstruo = iterador.dato();
            if (!monstruo.estaVivo()) {

                jugador.ganarExperiencia(monstruo.getXpOtorgada());
                System.out.println("¡Has derrotado a un monstruo! Ganas " + monstruo.getXpOtorgada() + " de experiencia.");

                if (monstruo.getCasilleroActual() != null) {
                    monstruo.getCasilleroActual().removerOcupante();
                }
                iterador.eliminar();
            } else {
                iterador.siguiente();
            }
        }
        turnos++;
    }

    /**
     * Procesa el turno de todas las entidades no jugables (monstruos).
     * (Este método será llamado después de cada acción del jugador).
     */
    public void procesarTurnoDeMonstruos() {
        Iterador<Monstruo> iterador = this.monstruosVivos.iterador();
        while(iterador.haySiguiente())
        {
        	Monstruo monstruo = iterador.dato();
        	monstruo.accionMonstruo(mazmorraActual, jugador);
        	iterador.siguiente();
        }
    }

    // --- Getters (para que la interfaz pueda "leer" el estado del juego y renderizarlo) ---

    /**
     * @return La mazmorra actual, que contiene el mapa del nivel.
     */
    public Mazmorra getMazmorraActual() {
        return mazmorraActual;
    }

    /**
     * @return El objeto del personaje principal.
     */
    public Personaje getJugador() {
        return jugador;
    }

    /**
     * @return La lista de todos los monstruos actualmente en la mazmorra.
     */
    public Lista<Monstruo> getMonstruosVivos() {
        return monstruosVivos;
    }

    /**
     * @return El número de turnos transcurridos en el juego.
     */
    public int getTurnos(){return turnos;}
}

