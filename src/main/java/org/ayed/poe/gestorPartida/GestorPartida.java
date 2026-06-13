package org.ayed.poe.gestorPartida;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Vector;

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

import com.google.gson.Gson;

public class GestorPartida {
    private final int ARMA_EQUIPADA = -1;

    public record ArmaT(TipoArma tipoArma, int danio){};
    public record ArmaduraT(int defensa, TipoArmadura tipoArmadura){};
    public record ItemT(int id, int x, int y, int rareza, boolean esArma, ArmaT datosArma, ArmaduraT datosArmadura) {};
    public record InventarioT(ItemT[] items) {};
    public record EquipamientoT(ItemT armaEquipada, ItemT casco, ItemT peto, ItemT guantes, ItemT pantalones, ItemT botas) {};
    public record PersonajeT(InventarioT invJugador, EquipamientoT equipados) {};
    public record EsconditeT(InventarioT[] alijo, int pestaniasCompradas) {};
    public record EstadoPartidaT(PersonajeT jugador, EsconditeT escondite) {};

    public void guardarPartida(String ruta, Personaje jugador, Escondite escondite){
        Gson gson = new Gson();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta))) {
            InventarioT invT = mapearInventario(jugador.getInventario());

            ItemT arma = mapearAItemT(jugador.getArmaEquipada(), ARMA_EQUIPADA, ARMA_EQUIPADA);
            ItemT casco = mapearAItemT(jugador.getCasco(),ARMA_EQUIPADA, ARMA_EQUIPADA);
            ItemT peto = mapearAItemT(jugador.getPeto(), ARMA_EQUIPADA, ARMA_EQUIPADA);
            ItemT guantes = mapearAItemT(jugador.getGuantes(), ARMA_EQUIPADA, ARMA_EQUIPADA);
            ItemT pantalones = mapearAItemT(jugador.getPantalones(), ARMA_EQUIPADA, ARMA_EQUIPADA);
            ItemT botas = mapearAItemT(jugador.getBotas(), ARMA_EQUIPADA, ARMA_EQUIPADA);
            
            EquipamientoT equipT = new EquipamientoT(arma, casco, peto, guantes, pantalones, botas);

            PersonajeT jugadorT = new PersonajeT(invT, equipT);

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
    
    private static InventarioT mapearInventario(Inventario inv){
        VectorDinamico<ItemT> invTemporal = new VectorDinamico<>();
        VectorDinamico<Integer> idsGuardados = new VectorDinamico<>();

        for (int y = 0; y < inv.getAlto(); y++) {
            for (int x = 0; x < inv.getAncho(); x++) {
                Item item = inv.obtenerItem(x, y);
                if (item != null && !inv.idYaGuardado(idsGuardados, item.getId())) {
                    invTemporal.agregar(mapearAItemT(item, x, y));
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
    private static ItemT mapearAItemT(Item item, int x, int y){
        ItemT itemFinal;
        if(item instanceof Arma arma){
            ArmaT datosArma = new ArmaT(arma.getTipoArma(), arma.getDanio());
            return itemFinal = new ItemT(arma.getId(), x, y, arma.getRareza(), true, datosArma, null);
        }else if(item instanceof Armadura armadura){
            ArmaduraT datosArmadura = new ArmaduraT(armadura.getDefensa(), armadura.getTipoArmadura());
            return itemFinal = new ItemT(armadura.getId(), x, y, armadura.getRareza(), false, null, datosArmadura);
        }
        return null;
    }
}
