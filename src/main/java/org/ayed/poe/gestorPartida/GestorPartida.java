package org.ayed.poe.gestorPartida;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;

import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.objetos.Armadura;
import org.ayed.poe.objetos.TipoArmadura;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.escondite.Escondite;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.poe.Rareza;
import org.ayed.poe.arbolHabilidades.ArbolDeHabilidades;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;

public class GestorPartida {
    private final int ARMA_EQUIPADA = -1;
    private final int ANCHO_ALIJO = 12;
    private final int ALTO_ALIJO = 12;
    private final int ANCHO_INV_PJ = 12;
    private final int ALTO_INV_PJ = 12;

    private Escondite escondite;
    private Personaje personaje;
    private int cantidadItems;

    private record ArmaT(TipoArma tipoArma, int danio){};
    private record ArmaduraT(int defensa, TipoArmadura tipoArmadura){};
    private record ItemT(int id, int anclaX, int anclaY, int ancho, int altura, Rareza rareza, boolean esArma, ArmaT datosArma, ArmaduraT datosArmadura) {};
    private record InventarioT(ItemT[] items) {};
    private record EquipamientoT(ItemT armaEquipada, ItemT casco, ItemT peto, ItemT guantes, ItemT pantalones, ItemT botas) {};
    private record PersonajeT(InventarioT invJugador, EquipamientoT equipados, int nivel, int vidaMax, int manaMax, int exp, int expProxNivel, int puntosHabilidad, int proteccion, int oro, int[] idsPasivas) {};
    private record EsconditeT(InventarioT[] alijo, int pestaniasCompradas) {};
    private record EstadoPartidaT(PersonajeT personaje, EsconditeT escondite, int cantidadItems) {};

    /**
     * Constructor de la clase GestorPartida.
     * 
     * @param escondite escondite del juego.
     * @param personaje personaje jugable.
     */
    public GestorPartida(Escondite escondite, Personaje personaje, int cantidadItems){
        this.escondite = escondite;
        this.personaje = personaje;
        this.cantidadItems = cantidadItems;
    }

    /**
     * Logica principal para el guardado de partida.
     * Crea un archivo JSON que contiene PersonajeT y EsconditeT
     * para evitar referencias circulares y simplificar los datos.
     * 
     * @param ruta Direccion donde se va a crear el archivo de guardado. Tiene que tener extesion ".json"
     * @param jugador personaje jugable. Debe tener estar correctamente inicializado.
     * @param escondite escondite del personaje.
     * @param cantidadItems cantidad de items generados.
     */
    public void guardarPartida(String ruta, Personaje jugador, Escondite escondite, int cantidadItems){
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        java.io.File destino = new java.io.File(ruta);
        java.io.File contenedora = destino.getParentFile();
        if(contenedora != null && !contenedora.exists()) contenedora.mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(destino))) {

            PersonajeT jugadorT = mapearAPersonajeT(jugador);
            InventarioT[] alijo = new InventarioT[escondite.getPestaniasCompradas()];
            for(int i = 0; i < escondite.getPestaniasCompradas(); i++){
                escondite.cambiarPestania(i);
                alijo[i] = mapearInventario(escondite.getPestaniaActual());
            }
            EsconditeT esconditeT = new EsconditeT(alijo, escondite.getPestaniasCompradas());
            EstadoPartidaT guardado = new EstadoPartidaT(jugadorT, esconditeT, cantidadItems);

            gson.toJson(guardado, writer);

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar partida" + e.toString());
        }
    }

    /**
     * Logica principal para el cargado de partida. 
     * Lee un archivo JSON y reconstruye los datos a
     * personaje y escondite segun corresponda.
     * 
     * @param ruta Direccion del archivo creado por el metodo 'guardarPartida()'.
     * @throws IllegalArgumentException si hubo error al cargar.
     * @return Objeto 'GestorPartida' con los datos del juego.
     */
    public GestorPartida cargarPartida(String ruta){
        try {
            EstadoPartidaT estado = cargarPartidaSerializada(ruta);
            if (estado == null) {
                throw new IllegalArgumentException("Archivo de guardado corrupto o inexistente.");
            }
            Escondite esc = reconstruirEscondite(estado.escondite);
            Personaje personaje = reconstruirPersonaje(estado.personaje);
            int cantidadItems = estado.cantidadItems;
            
            return new GestorPartida(esc, personaje, cantidadItems);    
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Toma la ruta de un archivo JSON creado por el metodo "guardarPartida()"
     * y la transforma a un objeto EstadoPartidaT.
     * 
     * @param ruta Direccion del archivo creado por el metodo 'guardarPartida()'.
     * @return Devuelve un objeto EstadoPartidaT con los datos de la partida.
     * Si ocurre un error devuelve null.
     */
    private EstadoPartidaT cargarPartidaSerializada(String ruta){
        Gson gson = new Gson();
        try(JsonReader reader = new JsonReader(new FileReader(ruta))){
            EstadoPartidaT gestor = gson.fromJson(reader, EstadoPartidaT.class);
            return gestor;
        } catch(Exception e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    /**
     * Pasa las ids de las pasivas adquiridas a un vector estandar
     * para posteriormente ser guardado en un archivo JSON.
     * 
     * @param arbol arbol de habilidades del juego.
     * @return vector con las ids adquiridas por el jugador.
     */
    public int[] mapearIdsArbol(ArbolDeHabilidades arbol){
        VectorDinamico<Integer> idsPasivas = arbol.getIdsPasivasAdquiridas();
        int[] idsPasivasMapeadas = new int[idsPasivas.tamanio()];
        for (int i = 0; i < idsPasivas.tamanio(); i++){
            idsPasivasMapeadas[i] = idsPasivas.obtener(i);
        }
        return idsPasivasMapeadas;
    }

    /**
     * Transforma el objeto Personaje a PersonajeT.
     * 
     * @param jugador personaje principal. Debe estar correctamente inicializado.
     * @return PersonajeT mapeado a partir de `jugador`.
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
        int vidaMaxBase = jugador.getVidaMaximaBase();
        int manaMaxBase = jugador.getManaMaximoBase();
        int exp = jugador.getExperienciaActual();
        int expProxNivel = jugador.getExperienciaProximoNivel();
        int puntosHabilidad = jugador.getArbolDeHabilidades().getPuntosDisponibles();
        int proteccion = jugador.getProteccion();
        int[] idsPasivas = mapearIdsArbol(jugador.getArbolDeHabilidades());
        int oro = jugador.getOro();
        InventarioT invT = mapearInventario(jugador.getInventario());

        return new PersonajeT(invT, equipT, nivel, vidaMaxBase, manaMaxBase, exp, expProxNivel, puntosHabilidad, proteccion, oro, idsPasivas);
    }
    
    /**
     * Transforma un PersonajeT a un Personaje.
     * 
     * @param personajeT objeto del personaje obtenido del archivo de guardado.
     * @return Personaje reconstruido a partir de `personajeT`.
     */
    private Personaje reconstruirPersonaje(PersonajeT personajeT){
        Inventario inv = reconstruirInventario(personajeT.invJugador.items, ANCHO_INV_PJ, ALTO_INV_PJ);
        Personaje personaje = new Personaje(personajeT.nivel, personajeT.vidaMax, personajeT.manaMax, null, personajeT.exp, personajeT.expProxNivel, personajeT.puntosHabilidad, personajeT.proteccion, personajeT.oro);
        ArbolDeHabilidades arbol = reconstruirArbolDeHabilidades(personajeT.idsPasivas, personajeT.puntosHabilidad);
        equiparPersonaje(personajeT.equipados, personaje);
        personaje.setInventario(inv);
        personaje.setArbolDeHabilidades(arbol);

        return personaje;
    }

    /**
     * Equipa al personaje con los items salidos del archivo de guardado.
     * 
     * @param equipamiento Equipamiento del personaje obtenido del archivo de guardado.
     * @param personaje Personaje obtenido y reconstruido del archivo de guardado.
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
     * Reconstruye el arbol de habilidades a partir de las ids de las pasivas. 
     * 
     * @param idsPasivas ids provenientes del archivo de guardado.
     * @param puntosHabilidad puntos de habilidad adquiridos por el personaje.
     * @return arbol de habilidades al momento de ser guardado por el jugador.
     */
    public ArbolDeHabilidades reconstruirArbolDeHabilidades(int[] idsPasivas, int puntosHabilidad){
        ArbolDeHabilidades arbol = new ArbolDeHabilidades();
        arbol.setPuntosDisponibles(999);
        for (int i = 0; i < idsPasivas.length; i++) {
            arbol.asignarPasiva(idsPasivas[i]);
        }
        arbol.setPuntosDisponibles(puntosHabilidad);
        return arbol;
    }

    /**
     * Construye un Escondite a partir de un EsconditeT.
     * 
     * @param escT EsconditeT obtenido del archivo de guardado.
     * @return Escondite reconstruido a partir de `escT`.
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
     * Construye un inventario a partir de un vector de items
     * 
     * @param items Vector de items obtenido a del archivo de guardado.
     * @param ancho ancho del inventario.
     * @param alto alto del inventario.
     * @return Inventario reconstruido a partir del vector `items`.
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
     * Construye un item a partir de un ItemT.
     * 
     * Si se crean nuevos tipos de items hay que actualizar las validaciones de este metodo.
     * 
     * @param itemT item que se quiere reconstruir.
     * @return item reconstruido a partir de `itemT`.
     */
    private Item reconstruirItem(ItemT itemT){
        Item itemReconstruido = null;
        if(itemT == null) return null;
        if(itemT.esArma){
            Arma arma = new Arma(itemT.id, itemT.rareza, itemT.datosArma.tipoArma, itemT.datosArma.danio);
            itemReconstruido = arma;
        }else{
            Armadura armadura = new Armadura(itemT.id, itemT.ancho, itemT.altura, itemT.datosArmadura.defensa, itemT.rareza, itemT.datosArmadura.tipoArmadura);
            itemReconstruido = armadura;
        }
        return itemReconstruido;
    }
    
    /**
     * Transforma un Inventario a un InventarioT.
     * 
     * @param inv inventario que se quiere mapear.
     * @return InventarioT mapeado a partir de `inv`.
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
     * Construte un ItemT a partir de un Item.
     * 
     * @param item item a mapear.
     * @param x ubicacion de `item` en el inventario del que proviene. Si esta equipado se usa -1.
     * @param y ubicacion de `item` en el inventario del que proviene. Si esta equipado se usa -1.
     * @return ItemT mapeado a partir de `item`.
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
     * Transforma el numero obtenido por `"item".getRareza()`
     * y lo pasa a un objeto Rareza.
     * 
     * @param valor rareza obtenida por getRareza().
     * @return Rareza mapeada si `valor` es un numero de rareza valido.
     * null en caso de que no lo sea.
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

    public Personaje getPersonaje(){
        return this.personaje;
    }

    public Escondite getEscondite(){
        return this.escondite;
    }

    public int getCantidadItems(){
        return this.cantidadItems;
    }

}
