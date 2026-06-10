package org.ayed.poe.escondite;

import org.ayed.tda.lista.Lista;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;



public class Escondite {
    private Lista<Inventario> invs;
    private Inventario pestaniaActual;
    private int pestaniasComprados;
    
    private static final int ANCHO = 12;
    private static final int ALTO = 12;
    private static final int ORO_COMPRA = 5;
    private static final int MAX_PESTANIAS = 3;
    
    public Escondite(){
        this.invs = new Lista();
        this.invs.agregar(new Inventario(ANCHO, ALTO));
        this.pestaniasComprados = 1;
        this.pestaniaActual = invs.dato(0);
    }
    
    public Escondite(Escondite copia){
        this.invs = copia.invs;
        this.pestaniasComprados = copia.pestaniasComprados;
        this.pestaniaActual = invs.dato(0);
    }
    
    /**
     * Transfiere automaticamente un item a la pestania 
     * actual del escondite (si hay espacio).
     * 
     * @param invJugador No debe ser nulo.
     * @param item A transferir. Debe existir y pertenecer a invJugador.
     */
    public void transferirRapidoDesdeInv(Inventario invJugador, Item item){
        pestaniaActual.colocarItem(item);
        invJugador.eliminarItem(item.getId());
    }
    
    /**
     * Transfiere un item a las coordenadas especificas 
     * en la pestania actual del escondite (si hay espacio).
     * 
     * @param invJugador No debe ser nulo.
     * @param item A transferir. Debe existir y pertenecer a invJugador.
     * @param x Coordenada x destino del item.
     * @param y Coordenada y destino del item.
     */
    public void transferirCoordDesdeInv(Inventario invJugador, Item item, int x, int y){
        pestaniaActual.colocarItem(x, y, item);
        invJugador.eliminarItem(item.getId());
    }
    
    /**
     * Agrega una nueva pestania al inventario.
     * 
     * @param oro Obtenido por el jugador. No puede ser menor a 0.
     */
    public void comprarPestania(int oro){
        if(oro < ORO_COMPRA) return; // AGREGAR EXCEPCIONES
        if(this.pestaniasComprados >= MAX_PESTANIAS) return;
        
        this.invs.agregar(new Inventario(ANCHO, ALTO));
        this.pestaniasComprados++;
    }
    
}
