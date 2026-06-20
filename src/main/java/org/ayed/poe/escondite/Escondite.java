package org.ayed.poe.escondite;

import org.ayed.tda.lista.Lista;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.Inventario;
import org.ayed.poe.InventarioLlenoException;
import org.ayed.poe.Item;

public class Escondite {
    private final int ANCHO = 12;
    private final int ALTO = 12;
    private final int ORO_COMPRA = 15;
    private final int MAX_PESTANIAS = 3;
    private final int COMPRA_EXITOSA = 0;
    private final int ERROR_ORO_INSUFICIENTE = -1;
    private final int ERROR_LIMITE_PESTANIAS = -2;
    
    private Lista<Inventario> alijo;
    private Inventario pestaniaActual;
    private int pestaniasCompradas;
    
    public Escondite(){
        this.alijo = new Lista<>();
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
            } catch (InventarioLlenoException e) {
                jugador.getInventario().colocarItem(itemViejo);
                throw new InventarioLlenoException(e.toString());
            }
        }
    }
    
    //MANEJO PESTANIAS
    
    /**
     * Agrega una nueva pestania al inventario.
     * 
     * @param oro Obtenido por el jugador
     * @return 0 si no hay ningun error. -1 si no tiene oro suficiente. -2 si se alcanzo el limite de pestanias.
     */
    public int comprarPestania(int oro){
        if(oro < ORO_COMPRA){
            return ERROR_ORO_INSUFICIENTE;
        }
        if(this.pestaniasCompradas >= MAX_PESTANIAS){
            return ERROR_LIMITE_PESTANIAS;
        }
        this.alijo.agregar(new Inventario(ANCHO, ALTO));
        this.pestaniasCompradas++;
        return COMPRA_EXITOSA;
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
    
    //GETTERS
    
    public Inventario getPestaniaActual(){
        return this.pestaniaActual;
    }
    
    public int getPestaniasCompradas(){
        return this.pestaniasCompradas;
    }
    
}
