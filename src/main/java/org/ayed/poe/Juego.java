package org.ayed.poe;

import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.EfectoElemental;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

import java.util.Random;

/**
 * Clase principal que orquesta el juego, gestionando la mazmorra, el personaje y los monstruos.
 * Esta clase contiene la lógica pura del juego y no depende de ninguna interfaz de usuario.
 */
public class Juego {
    private Mazmorra mazmorraActual;
    private Personaje jugador;
    private Lista<Monstruo> monstruosVivos;
    private int turnos;
    private int idItems = 0;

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
                System.out.println(monstruo.getDificultad() + " dificultad");
                this.idItems++;
                Item loot = monstruo.generarLoot(idItems);
                monstruo.getCasilleroActual().setLoot(loot);
                generarOro();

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
     * Procesa el movimiento del jugador segun la letra ingresada y actualiza la direccion moviendo al jugador al casillero siguiente.
     * @param letra letra que el jugador ingresa en la direccion 'w', 'a', 's' o 'd'.
     */
    public void procesarMovimientoDelJugador(char letra) {
    	Direccion nuevaDireccion = letraDeDireccion(letra);
    	if (jugador != null && jugador.estaVivo() && nuevaDireccion != null) {
    		
    		jugador.setDireccion(nuevaDireccion);
    		Casillero actual = jugador.getCasilleroActual();
    		int nuevaFila = actual.getFila() + desplazarFila(nuevaDireccion);
    		int nuevaColumna = actual.getColumna() + desplazarColumna(nuevaDireccion);
    		Casillero nuevo = mazmorraActual.obtenerCasillero(nuevaFila, nuevaColumna);
    		
    		if (nuevo != null && nuevo.esCaminable() && !nuevo.estaOcupado()) {
    			jugador.moverseACasillero(nuevo);
    			turnos++;
    		}
    	}
    }
    
    /**
     * Si la letra recibida por parametro es valida le asigna una direccion de movimiento.
     * @param letra ingresada ('w':NORTE, 's':SUR, 'd':ESTE, 'a':OESTE).
     * @return la direccion asignada o null si la letra es invalida.
     */
    public Direccion letraDeDireccion(char letra) {
    	char nuevaLetra = Character.toLowerCase(letra);
    	Direccion direccion = null;
    	if (nuevaLetra == 'w') {
    		direccion = Direccion.NORTE;
    	} else if (nuevaLetra == 's') {
    		direccion = Direccion.SUR;
    	} else if (nuevaLetra == 'd') {
    		direccion = Direccion.ESTE;
    	} else if (nuevaLetra == 'a') {
    		direccion = Direccion.OESTE;
    	}
    	return direccion;
    }
    
    /**
     * Se desplaza verticalmente, si la direccion es NORTE resta 1 fila, si es SUR suma 1 fila,
     * para ESTE y OESTE se mantiene en 0.
     * @param direccion del movimiento del jugador.
     * @return -1 si es NORTE, 1 para SUR, 0 si es otra direccion.
     */
    public int desplazarFila(Direccion direccion) {
    	int cantidad = 0;
    	if (direccion == Direccion.NORTE) {
    		cantidad = -1;
    	} else if (direccion == Direccion.SUR) {
    		cantidad = 1;
    	} 
    	return cantidad;
   	}
   
    /**
     * Se desplaza horizontalmente.Si la direccion es OESTE resta 1 columna, si es ESTE suma 1 columna,
     * para NORTE y SUR se mantiene en 0.
     * @param direccion del movimiento del jugador.
     * @return -1 si es OESTE, 1 si es ESTE, 0 si es otra direccion.
     */
    public int desplazarColumna(Direccion direccion) {
    	int cantidad = 0;
    	if (direccion == Direccion.ESTE) {
    		cantidad = 1;
    	} else if (direccion == Direccion.OESTE) {
    		cantidad = -1;
    	}
    	return cantidad;
    }


    /**
     * Genera una cantidad de oro random entre 5 y 15 y lo suma a la cantidad total de oro del jugador.
     */
    private void generarOro() {
        Random rand = new Random();
        int cantidadOro = rand.nextInt(5, 15);
        jugador.setOro(jugador.getOro() + cantidadOro);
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


    /**
     * Verifica si el jugador elimino todos los enemigos de la sala, si es el caso activa las
     * casillas de salida y cambia la mazmorra actual..
     */
    public void activarSalida() {
        if (jugador.getCasilleroActual().isEsSalida() && this.monstruosVivos.vacio()) {
            Casillero[] salidas = mazmorraActual.getSalidas();
            this.mazmorraActual = Mazmorra.generarMazmorraSiguiente(salidas);
            this.jugador.setContexto(this.mazmorraActual);
            this.mazmorraActual.poblarConEntidades(this.jugador, this.monstruosVivos);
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

