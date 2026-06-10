package org.ayed.poe.escondite;

import org.ayed.tda.lista.Lista;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;



public class Escondite {
    private Lista<Inventario> invs;
    private Inventario pestaniaActual;
    private int invsComprados;
    
    private static int ANCHO = 12;
    private static int ALTO = 12;
    
    public Escondite(){
        this.invs = new Lista();
        this.invs.agregar(new Inventario(ANCHO, ALTO));
        this.invsComprados = 1;
        this.pestaniaActual = invs.dato(0);
    }
    
    public Escondite(Escondite copia){
        this.invs = copia.invs;
        this.invsComprados = copia.invsComprados;
        this.pestaniaActual = invs.dato(0);
    }
    
    /**
     * 
     * @param invJugador 
     * @param item 
     */
    public void transferirRapidoDesdeInventario(Inventario invJugador, Item item){
        pestaniaActual.colocarItem(item);
        invJugador.eliminarItem(item.getId());
    }
    
    public void comprarInventario(int oro){
        
    }
    
}
