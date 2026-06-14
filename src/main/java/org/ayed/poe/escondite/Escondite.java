package org.ayed.poe.escondite;

import org.ayed.tda.lista.Lista;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;


// AGREGAR TRANSFERENCIA DESDE ITEMS EQUIPADOS
// CAMBIAR GUARDADO Y CARGA PARA USAR JSON

public class Escondite {
    private static final int ANCHO = 12;
    private static final int ALTO = 12;
    private static final int ORO_COMPRA = 5;
    private static final int MAX_PESTANIAS = 3;
    
    private Lista<Inventario> alijo;
    private Inventario pestaniaActual;
    private int pestaniasCompradas;
    
    public Escondite(){
        this.alijo = new Lista();
        this.alijo.agregar(new Inventario(ANCHO, ALTO));
        this.pestaniasCompradas = 1;
        this.pestaniaActual = alijo.dato(0);
    }

    public Escondite(Lista<Inventario> alijo, int pestaniasCompradas){
        this.alijo = alijo;
        this.pestaniasCompradas = pestaniasCompradas;
        this.pestaniaActual = alijo.dato(0);
    }

    public Escondite(Escondite copia){
        this.alijo = copia.alijo;
        this.pestaniasCompradas = copia.pestaniasCompradas;
        this.pestaniaActual = alijo.dato(0);
    }
    
    //MANEJO INVENTARIO
    
    /**
     * Transfiere automaticamente un item a la pestania 
     * actual del escondite (si hay espacio).
     * 
     * @param invOrigen No debe ser nulo.
     * @param invDestino No debe ser nulo.
     * @param item A transferir. Debe existir y pertenecer a invJugador.
     */
    public void transferirRapidoDesdeInv(Inventario invOrigen, Inventario invDestino, Item item){
        invDestino.colocarItem(item);
        invOrigen.eliminarItem(item.getId());
    }
    
    /**
     * Transfiere un item a las coordenadas especificas 
     * en la pestania actual del escondite (si hay espacio).
     * 
     * @param invOrigen No debe ser nulo.
     * @param invDestino No debe ser nulo.
     * @param item A transferir. Debe existir y pertenecer a invJugador.
     * @param x Coordenada x destino del item.
     * @param y Coordenada y destino del item.
     */
    public void transferirCoordDesdeInv(Inventario invOrigen, Inventario invDestino, Item item, int x, int y){
        invDestino.colocarItem(x, y, item);
        invOrigen.eliminarItem(item.getId());
    }
    
    /**
     * Transfiere automaticamente el item en slot, al inventario destino.
     * 
     * @param jugador Personaje jugable, no debe ser nulo.
     * @param invDestino Donde se transfiere el item seleccionado.
     * @param slot Lugar que ocupa el item equipado en el personaje.
     */
    public void transferirRapidoDesdeEquipados(Personaje jugador, Inventario invDestino, Personaje.Slot slot){
        jugador.desequiparItem(slot, invDestino);
    }
    
    /**
     * Equipa un item. En caso de que la ranura este ocupada, los intercambia.
     * 
     * @param jugador Personaje jugable. No puede ser nulo.
     * @param invOrigen Inventario desde el que se equipa el item.
     * @param slot Ranura en la que va equipada el item.
     * @param item Item a equipar, no puede ser nulo.
     */
    public void equiparItemDesdeInv(Personaje jugador, Inventario invOrigen, Personaje.Slot slot, Item item){
        Item itemViejo = jugador.equiparItem(slot, item);
        invOrigen.eliminarItem(item.getId());
        if (itemViejo != null) {
            try {
                invOrigen.colocarItem(itemViejo);
            } catch (Exception e) {
                jugador.getInventario().colocarItem(itemViejo);
            }
        }
    }
    
    //MANEJO PESTANIAS
    
    /**
     * Agrega una nueva pestania al inventario.
     * 
     * @param oro Obtenido por el jugador. No puede ser menor a 0.
     */
    public void comprarPestania(int oro){
        if(oro < ORO_COMPRA) return; // AGREGAR EXCEPCIONES
        if(this.pestaniasCompradas >= MAX_PESTANIAS) return;
        
        this.alijo.agregar(new Inventario(ANCHO, ALTO));
        this.pestaniasCompradas++;
    }
    
    /**
     * Cambia la pestania actual si es valida.
     * 
     * @param indice de la pestania a seleccionar.
     */
    public void cambiarPestania(int indice){
        if(indice < 0 || indice >= this.pestaniasCompradas) return;
        this.pestaniaActual = this.alijo.dato(indice);
    }
    
    //getters
    
    public Inventario getPestaniaActual(){
        return this.pestaniaActual;
    }
    
    public int getPestaniasCompradas(){
        return this.pestaniasCompradas;
    }
    
}
