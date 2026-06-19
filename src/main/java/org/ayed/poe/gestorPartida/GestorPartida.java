package org.ayed.poe.gestorPartida;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;

import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.armadura.TipoArmadura;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.escondite.Escondite;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.poe.Rareza;

import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;

public class GestorPartida {
    private final int ARMA_EQUIPADA = -1;
    private final int ANCHO_ALIJO = 12;
    private final int ALTO_ALIJO = 12;
    private final int ANCHO_INV_PJ = 12;
    private final int ALTO_INV_PJ = 12;

    private Escondite escondite;
    private Personaje personaje;

    private record ArmaT(TipoArma tipoArma, int danio){};
    private record ArmaduraT(int defensa, TipoArmadura tipoArmadura){};
    private record ItemT(int id, int anclaX, int anclaY, int ancho, int altura, Rareza rareza, boolean esArma, ArmaT datosArma, ArmaduraT datosArmadura) {};
    private record InventarioT(ItemT[] items) {};
    private record EquipamientoT(ItemT armaEquipada, ItemT casco, ItemT peto, ItemT guantes, ItemT pantalones, ItemT botas) {};
    private record PersonajeT(InventarioT invJugador, EquipamientoT equipados, int nivel, int vidaMax, int manaMax, int exp, int expProxNivel, int puntosHabilidad, int oro) {};
    private record EsconditeT(InventarioT[] alijo, int pestaniasCompradas) {};
    private record EstadoPartidaT(PersonajeT personaje, EsconditeT escondite) {};

    public GestorPartida(Escondite escondite, Personaje personaje){
        this.escondite = escondite;
        this.personaje = personaje;
    }

    public Personaje getPersonaje(){
        return this.personaje;
    }

    public Escondite getEscondite(){
        return this.escondite;
    }

    /**
     * 
     * @param ruta
     * @param jugador
     * @param escondite
     */
    public void guardarPartida(String ruta, Personaje jugador, Escondite escondite){
        Gson gson = new Gson();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta))) {

            PersonajeT jugadorT = mapearAPersonajeT(personaje);
            InventarioT[] alijo = new InventarioT[escondite.getPestaniasCompradas()];
            for(int i = 0; i < escondite.getPestaniasCompradas(); i++){
                escondite.cambiarPestania(i);
                alijo[i] = mapearInventario(escondite.getPestaniaActual());
            }
            EsconditeT esconditeT = new EsconditeT(alijo, escondite.getPestaniasCompradas());
            EstadoPartidaT guardado = new EstadoPartidaT(jugadorT, esconditeT);

            gson.toJson(guardado, writer);

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar partida", e);
        }
    }

    /**
     * 
     * @param ruta
     * @return
     */
    public GestorPartida cargarPartida(String ruta){
        EstadoPartidaT estado = cargarPartidaSerializada(ruta);
        Escondite esc = reconstruirEscondite(estado.escondite);
        Personaje personaje = reconstruirPersonaje(estado.personaje);
        return new GestorPartida(esc, personaje);
    }

    /**
     * 
     * @param ruta
     * @return
     */
    private EstadoPartidaT cargarPartidaSerializada(String ruta){
        Gson gson = new Gson();
        try(JsonReader reader = new JsonReader(new FileReader(ruta))){
            EstadoPartidaT gestor = gson.fromJson(reader, EstadoPartidaT.class);
            return gestor;
        } catch(Exception e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    /**
     * 
     * @param jugador
     * @return
     */
    private PersonajeT mapearAPersonajeT(Personaje jugador){

        ItemT arma = mapearItemT(jugador.getArmaEquipada(), ARMA_EQUIPADA, ARMA_EQUIPADA);
        ItemT casco = mapearItemT(jugador.getCasco(),ARMA_EQUIPADA, ARMA_EQUIPADA);
        ItemT peto = mapearItemT(jugador.getPeto(), ARMA_EQUIPADA, ARMA_EQUIPADA);
        ItemT guantes = mapearItemT(jugador.getGuantes(), ARMA_EQUIPADA, ARMA_EQUIPADA);
        ItemT pantalones = mapearItemT(jugador.getPantalones(), ARMA_EQUIPADA, ARMA_EQUIPADA);
        ItemT botas = mapearItemT(jugador.getBotas(), ARMA_EQUIPADA, ARMA_EQUIPADA);
        EquipamientoT equipT = new EquipamientoT(arma, casco, peto, guantes, pantalones, botas);

        int nivel = jugador.getNivel();
        int vidaMax = jugador.getVidaMaxima();
        int manaMax = jugador.getManaMaximo();
        int exp = jugador.getExperienciaActual();
        int expProxNivel = jugador.getExperienciaProximoNivel();
        int puntosHabilidad = jugador.getPuntosHabilidad();
        int oro = jugador.getOro();
        InventarioT invT = mapearInventario(jugador.getInventario());
        PersonajeT jugadorT = new PersonajeT(invT, equipT, nivel, vidaMax, manaMax, exp, expProxNivel, puntosHabilidad, oro);

        return jugadorT;
    }
    
    /**
     * 
     * @param personajeT
     * @return
     */
    private Personaje reconstruirPersonaje(PersonajeT personajeT){
        Inventario inv = reconstruirInventario(personajeT.invJugador.items, ANCHO_INV_PJ, ALTO_INV_PJ);
        Personaje personaje = new Personaje(personajeT.nivel, personajeT.vidaMax, personajeT.manaMax, null, personajeT.exp, personajeT.expProxNivel, personajeT.puntosHabilidad, personajeT.oro);
        equiparPersonaje(personajeT.equipados, personaje);
        personaje.setInventario(inv);
        return personaje;
    }

    /**
     * 
     * @param equipamiento
     * @param personaje
     */
    private void equiparPersonaje(EquipamientoT equipamiento, Personaje personaje){
        personaje.setArmaEquipada((Arma)reconstruirItem(equipamiento.armaEquipada));
        personaje.setCasco((Armadura)reconstruirItem(equipamiento.casco));
        personaje.setPeto((Armadura)reconstruirItem(equipamiento.peto));
        personaje.setPantalones((Armadura)reconstruirItem(equipamiento.pantalones));
        personaje.setGuantes((Armadura)reconstruirItem(equipamiento.guantes));
        personaje.setBotas((Armadura)reconstruirItem(equipamiento.botas));
    }

    /**
     * 
     * @param escT
     * @return
     */
    private Escondite reconstruirEscondite(EsconditeT escT){
        Lista<Inventario> alijo = new Lista<>();
        Inventario invTemp;
        for(int i = 0; i < escT.pestaniasCompradas; i++){
            invTemp = reconstruirInventario(escT.alijo[i].items, ANCHO_ALIJO, ALTO_ALIJO);
            alijo.agregar(invTemp);
        }
        return new Escondite(alijo, escT.pestaniasCompradas);
    }

    /**
     * 
     * @param items
     * @param ancho
     * @param alto
     * @return
     */
    private Inventario reconstruirInventario(ItemT[] items, int ancho, int alto){
        Inventario inv = new Inventario(ancho, alto); 
        Item item;
        for(ItemT i : items){
            item = reconstruirItem(i);
            inv.colocarItem(i.anclaX, i.anclaY, item);
        }
        return inv;
    }

    /**
     * 
     * @param item
     * @return
     */
    private Item reconstruirItem(ItemT item){
        Item itemFinal;
        if(item == null) return null;
        if(item.esArma){
            Arma arma = new Arma(item.id, item.rareza, item.datosArma.tipoArma, item.datosArma.danio);
            itemFinal = arma;
        }else{
            Armadura armadura = new Armadura(item.id, item.ancho, item.altura, item.datosArmadura.defensa, item.rareza, item.datosArmadura.tipoArmadura);
            itemFinal = armadura;
        }
        return itemFinal;
    }
    
    /**
     * 
     * @param inv
     * @return
     */
    private static InventarioT mapearInventario(Inventario inv){
        VectorDinamico<ItemT> invTemporal = new VectorDinamico<>();
        VectorDinamico<Integer> idsGuardados = new VectorDinamico<>();
        for (int y = 0; y < inv.getAlto(); y++) {
            for (int x = 0; x < inv.getAncho(); x++) {
                Item item = inv.obtenerItem(x, y);
                if (item != null && !inv.idYaGuardado(idsGuardados, item.getId())) {
                    Inventario.Coordenada ancla = inv.encontrarAnclaItem(item.getId());
                    invTemporal.agregar(mapearItemT(item, ancla.x(), ancla.y()));
                    idsGuardados.agregar(item.getId());
                }
            }
        }
        ItemT[] invT = new ItemT[invTemporal.tamanio()];
        for(int i = 0; i < invT.length;i++){
            invT[i] = invTemporal.obtener(i);
        }

        return new InventarioT(invT);

    }

    /**
     * 
     * @param item
     * @param x
     * @param y
     * @return
     */
    private static ItemT mapearItemT(Item item, int x, int y){
        ItemT itemFinal = null;
        if(item instanceof Arma arma){
            ArmaT datosArma = new ArmaT(arma.getTipoArma(), arma.getDanio());
            itemFinal = new ItemT(arma.getId(), x, y, item.getAncho(), item.getAlto(), mapearRareza(arma.getRareza()), true, datosArma, null);
        }else if(item instanceof Armadura armadura){
            ArmaduraT datosArmadura = new ArmaduraT(armadura.getDefensa(), armadura.getTipoArmadura());
            itemFinal = new ItemT(armadura.getId(), x, y, item.getAncho(), item.getAlto(), mapearRareza(armadura.getRareza()), false, null, datosArmadura);
        }
        return itemFinal;
    }

    /**
     * 
     * @param valor
     * @return
     */
    private static Rareza mapearRareza(int valor){
        switch(valor){
            case 0:
                return Rareza.NORMAL;
            case 1:
                return Rareza.MAGICO;
            case 2:
                return Rareza.RARO;
            case 3:
                return Rareza.UNICO;
            default:
                return null;
        }
    }

}
