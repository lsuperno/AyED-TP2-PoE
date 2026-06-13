package org.ayed.poe.gestorPartida;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.poe.armadura.TipoArmadura;
import java.io.FileWriter;
import java.io.IOException;

public class GestorPruebaCompleto {
    public static void main(String[] args) {
        System.out.println("=== Iniciando Testeo Completo (Items Equipados y Multiples Pestañas) ===");

        // -------------------------------------------------------------------------
        // 1. CREACIÓN DE ÍTEMS DE PRUEBA
        // -------------------------------------------------------------------------
        // Armas
        GestorPartida.ArmaT espadaLarga = new GestorPartida.ArmaT(TipoArma.ESPADA_LARGA, 50);
        GestorPartida.ItemT itemEspada = new GestorPartida.ItemT(1, -1, -1, 3, true, espadaLarga, null); // x, y en -1 porque va equipada

        GestorPartida.ArmaT arcoCorto = new GestorPartida.ArmaT(TipoArma.ARCO, 35);
        GestorPartida.ItemT itemArco = new GestorPartida.ItemT(2, 0, 0, 1, true, arcoCorto, null);

        // Armaduras
        GestorPartida.ArmaduraT petoPlacas = new GestorPartida.ArmaduraT(80, TipoArmadura.PETO);
        GestorPartida.ItemT itemPeto = new GestorPartida.ItemT(3, -1, -1, 2, false, null, petoPlacas); // x, y en -1 porque va equipado

        GestorPartida.ArmaduraT botasCuero = new GestorPartida.ArmaduraT(15, TipoArmadura.BOTAS);
        GestorPartida.ItemT itemBotas = new GestorPartida.ItemT(4, 2, 1, 1, false, null, botasCuero);

        GestorPartida.ArmaduraT cascoHierro = new GestorPartida.ArmaduraT(30, TipoArmadura.CASCO);
        GestorPartida.ItemT itemCasco = new GestorPartida.ItemT(5, 0, 0, 2, false, null, cascoHierro);


        // -------------------------------------------------------------------------
        // 2. MOCHILA DEL JUGADOR E ÍTEMS EQUIPADOS
        // -------------------------------------------------------------------------
        // El jugador lleva el arco y las botas sueltas en la mochila
        GestorPartida.ItemT[] itemsMochila = new GestorPartida.ItemT[] { itemArco, itemBotas };
        GestorPartida.InventarioT mochilaDTO = new GestorPartida.InventarioT(itemsMochila);

        // El jugador tiene equipada la espada y el peto. Lo demás queda en null (vacío)
        GestorPartida.EquipamientoT equipDTO = new GestorPartida.EquipamientoT(
            itemEspada, // armaEquipada
            null,       // casco
            itemPeto,   // peto
            null,       // guantes
            null,       // pantalones
            null        // botas
        );

        GestorPartida.PersonajeT personajeDTO = new GestorPartida.PersonajeT(mochilaDTO, equipDTO);


        // -------------------------------------------------------------------------
        // 3. ESCONDITE CON MÚLTIPLES PESTAÑAS (ALIJO)
        // -------------------------------------------------------------------------
        // Pestaña 1: Supongamos que guardamos un duplicado de la mochila actual
        GestorPartida.InventarioT pestania1 = new GestorPartida.InventarioT(new GestorPartida.ItemT[] { itemArco });

        // Pestaña 2: Guardamos un casco tirado en el piso del alijo (coordenadas 0,0 de esa pestaña)
        GestorPartida.InventarioT pestania2 = new GestorPartida.InventarioT(new GestorPartida.ItemT[] { itemCasco });

        // Juntamos las pestañas en el arreglo del alijo (Tamaño 2)
        GestorPartida.InventarioT[] alijoArreglo = new GestorPartida.InventarioT[] { pestania1, pestania2 };
        GestorPartida.EsconditeT esconditeDTO = new GestorPartida.EsconditeT(alijoArreglo, 2); // 2 pestañas compradas


        // -------------------------------------------------------------------------
        // 4. SERIALIZACIÓN A JSON
        // -------------------------------------------------------------------------
        GestorPartida.EstadoPartidaT partidaCompleta = new GestorPartida.EstadoPartidaT(personajeDTO, esconditeDTO);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String rutaArchivo = "partida_completa_limpia.json";

        try (FileWriter writer = new FileWriter(rutaArchivo)) {
            gson.toJson(partidaCompleta, writer);
            System.out.println("✨ ¡Archivo '" + rutaArchivo + "' generado con éxito!");
            System.out.println("👉 Revisalo para ver cómo conviven los equipados y las múltiples pestañas del alijo en corchetes nativos.");
        } catch (IOException e) {
            System.err.println("Error al escribir el archivo: " + e.getMessage());
        }
    }
}