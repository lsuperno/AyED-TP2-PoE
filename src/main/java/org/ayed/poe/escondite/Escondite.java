package org.ayed.poe.escondite;

import org.ayed.tda.lista.Lista;
//import org.ayed.tda.lista.IteradorLista;
import org.ayed.poe.Inventario;



public class Escondite {
    private Lista<Inventario> invs;
    private int invsComprados;
    private int pestaniaActual;
    
    private static int ANCHO = 12;
    private static int ALTO = 12;
    
    public Escondite(){
        this.invs = new Lista();
        this.invs.agregar(new Inventario(ANCHO, ALTO));
        this.invsComprados = 1;
        this.pestaniaActual = 1;
    }
    
    public Escondite(Escondite copia){
        this.invs = copia.invs;
        this.invsComprados = copia.invsComprados;
    }
    
    /**
     * 
     * @param invJugador 
     */
    public void transferirdesdeInventario(Inventario invJugador){
        
    }
    
    public void comprarInventario(int oro){
        
    }
    
}
