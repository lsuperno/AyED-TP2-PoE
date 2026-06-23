package org.ayed.poe.entidad;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.objetos.Arma;
import org.ayed.tda.grafo.BuscadorCamino;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.grafo.HeuristicaPosicionables;
import org.ayed.tda.lista.Lista;
import org.ayed.poe.objetos.Armadura;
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
            return new Monstruo(20, 3, 9, DificultadMonstruo.FACIL, casillero, 10);
        } else if (nivelJugador <= 6) {
            return new Monstruo(50, 8, 11, DificultadMonstruo.MEDIO, casillero, 25);
        } else {
            return new Monstruo(100, 15, 13, DificultadMonstruo.DIFICIL, casillero, 60);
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

    /**
     * Maquina de estados del monstruo. Si está alertado, tiene 2 opciones para tomar: si está lo suficientemente
     * cerca del jugador, lo atacará. Sino, solo se irá acercando a el. Si no está alertado, deambulará.
     * 
     * @param nivel Nivel en el que se encuentra el jugador
     * @param jugador Jugador
     */
    public void accionMonstruo(Mazmorra nivel, Personaje jugador)
    {
    	this.alertarMonstruo(jugador);
    	if(this.isAlertado())
    	{
    		if(this.estaEnRangoDeAtaque(nivel.getVisitables(), jugador))
    		{
    			this.atacar(jugador);
    		}
    		else
    		{
    			this.buscandoJugador(nivel.getVisitables(), jugador);
    		}
    	}
    	else
    	{
    		this.deambular(nivel);
    	}
    }

    /**
     *Cambia el estado de alerta del monstruo si el jugador esta en rango de detección
     * @param jugador jugador
     */
    private void alertarMonstruo(Personaje jugador) {
        if (detectarJugador(jugador)) {
            this.alertado = true;
        }
    }


    /**
     * Define si el jugador está dentro del rango de detección del monstruo para alertarlo
     * @param jugador jugador
     * @return True si está en rango, False si no
     */
    private boolean detectarJugador(Personaje jugador) {
        if (jugador.getCasilleroActual() == null || this.getCasilleroActual() == null) {
            return false;
        }
        int distanciaFila = Math.abs(this.getCasilleroActual().getFila() - jugador.getCasilleroActual().getFila());
        int distanciaCol = Math.abs(this.getCasilleroActual().getColumna() - jugador.getCasilleroActual().getColumna());
        int distanciaTotal = distanciaFila + distanciaCol;
        return distanciaTotal <= this.rangoVision;
    }
    
    /**
     * Define si el monstruo está en rango de ataque
     * 
     * @param jugador Jugador
     * @return True si está en rango para atacar, false si no lo está.
     */
    private boolean estaEnRangoDeAtaque(Grafo<Casillero> visitables, Personaje jugador)
    {
    	Lista<Casillero> caminoOptimo = this.calcularDistanciaJugador(visitables, jugador);
    	return caminoOptimo.tamanio() <= 3;
    }

    
    /**
     * Mueve a una direccion aleatoria al monstruo, si no se puede mover a la direccion se mantiene en el mismo lugar
     * @param nivel mazmorra actual
     */
    private void deambular(Mazmorra nivel) {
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
     * Busca el camino más óptimo hacia el jugador, y se mueve un casillero si no hay ningún monstruo bloqueando
     * el paso.
     * 
     * @param visitables Grafo que contiene los casilleros caminables
     * @param jugador Jugador
     */
    private void buscandoJugador(Grafo<Casillero> visitables, Personaje jugador)
    {
    	Lista<Casillero> caminoOptimo = this.calcularDistanciaJugador(visitables, jugador);
    	if(!caminoOptimo.dato(1).estaOcupado())
    	{
    		this.moverseACasillero(caminoOptimo.dato(1));
    	}
    }
    
    /**
     * Ataca al jugador
     * 
     * @param jugador Jugador
     */
    private void atacar(Personaje jugador)
    {
    	jugador.recibirDanio(this.getDanioBase());
    }
    
    /**
     * Consulta el buscador de caminos para trazar la ruta de casilleros entre la ubicación del monstruo 
     * y el casillero del jugador.
     * @param visitables estructura de Grafo que contiene los nodos.
     * @param jugador objetivo a alcanzar.
     * @return Lista secuencial ordenada con los casilleros que componen la ruta calculada.
     */
    private Lista<Casillero> calcularDistanciaJugador(Grafo<Casillero> visitables, Personaje jugador)
    {
    	Heuristica<Casillero> h = new HeuristicaPosicionables();
    	BuscadorCamino<Casillero> buscador = new BuscadorCamino<>(h);
    	return buscador.buscarCamino(this.getCasilleroActual(), jugador.getCasilleroActual(), visitables);
    }
    
    /**
     * Obtiene el daño base de ataque del monstruo.
     * @return Puntos de daño del enemigo.
     */
    public int getDanioBase() { return danioBase; }
    
    /**
     * Obtiene el rango de visión en celdas del monstruo.
     * @return Rango de visión.
     */
    public int getRangoVision() { return rangoVision; }
    
    /**
     * Obtiene el grado de dificultad asignado al monstruo.
     * @return La dificultad del monstruo.
     */
    public DificultadMonstruo getDificultad() { return dificultad; }
    
    /**
     * Informa si el monstruo se encuentra actualmente alertado y persiguiendo activamente al jugador.
     * @return true si está alertado, false de lo contrario.
     */
    public boolean isAlertado() { return alertado; }
    
    /**
     * Cambia el estado de alerta del monstruo.
     * @param alertado nuevo estado.
     */
    public void setAlertado(boolean alertado) { this.alertado = alertado; }
    
    /**
     * Obtiene el total de puntos de experiencia que otorga la muerte de este monstruo.
     * @return Cantidad de experiencia.
     */
    public int getXpOtorgada() {return xpOtorgada;}

}