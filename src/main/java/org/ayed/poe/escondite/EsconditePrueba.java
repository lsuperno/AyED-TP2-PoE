package org.ayed.poe.escondite;

import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.InventarioLlenoException;

public class EsconditePrueba {
    
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  TEST DE ROBUSTEZ: CONTROL DE ERRORES Y SLOTS    ");
        System.out.println("==================================================\n");

        // --- PREPARACIÓN DEL ENTORNO ---
        Escondite escondite = new Escondite();
        Inventario alijo = escondite.getPestaniaActual();
        
        Personaje jugador = new Personaje(100, 50, null); 
        Inventario mochila = jugador.getInventario();

        // Ítems de prueba iniciales
        Armadura cascoHierro = Armadura.generarArmaduraNormal(2); // ID 2
        Arma hachaGigante = Arma.generarArmaNormal(4);            // ID 4

        alijo.colocarItem(cascoHierro);
        alijo.colocarItem(hachaGigante);

        System.out.println(">>> [INFO] Preparando entorno base...");
        imprimirPantalla(jugador, mochila, alijo);


        // --- PASO 7: CONTROL DE RANURA ERRÓNEA (SLOT VALIDATION) ---
        System.out.println("\n>>> PASO 7: INTENTANDO EQUIPAR UN CASCO EN LA RANURA DE ARMA");
        System.out.println("Acción: Forzar al sistema a meter el Casco [2] en el Slot.ARMA.");
        
        try {
            escondite.equiparItemDesdeInv(jugador, alijo, Personaje.Slot.ARMA, cascoHierro);
            System.out.println("[ALERTA] ¡Mal! El sistema permitió equipar un casco como arma. Revisar validaciones.");
        } catch (IllegalArgumentException e) {
            System.out.println("[ÉXITO TOTAL] Excepción capturada correctamente: \"" + e.getMessage() + "\"");
            System.out.println("El sistema bloqueó el equipamiento absurdo.");
        } catch (Exception e) {
            System.out.println("[ALERTA] Saltó una excepción inesperada: " + e.getClass().getSimpleName() + " -> " + e.getMessage());
        }

        imprimirPantalla(jugador, mochila, alijo);


        // --- PASO 8: CONTROL DE INVENTARIO LLENO (CON IDs ÚNICOS) ---
        System.out.println("\n>>> PASO 8: PRUEBA DE INVENTARIO LLENO");
        System.out.println("Acción: Vamos a llenar la mochila usando IDs incrementales para evitar duplicados...");

        int itemContador = 10; // Arrancamos en 10 para no pisar los IDs 1, 2 y 4
        try {
            while (true) {
                // Pasamos itemContador como ID para que cada uno sea único
                Arma relleno = Arma.generarArmaNormal(itemContador);
                mochila.colocarItem(relleno);
                itemContador++;
            }
        } catch (InventarioLlenoException e) {
            System.out.println("-> [INFO] Mochila completamente llena. Capacidad máxima alcanzada.");
        }

        // Mostramos la mochila llena de IDs secuenciales
        imprimirEstado(mochila, "MOCHILA DEL JUGADOR TOTALMENTE LLENA");

        System.out.println("\nIntento crítico: Intentamos transferir el Hacha [4] del alijo a la mochila llena.");
        try {
            escondite.transferirRapidoDesdeInv(alijo, mochila, hachaGigante);
            System.out.println("[ALERTA] ¡Mal! El ítem se transfirió a pesar de que no había espacio.");
        } catch (InventarioLlenoException e) {
            System.out.println("[ÉXITO TOTAL] Excepción capturada correctamente: \"" + e.getMessage() + "\"");
            System.out.println("El sistema impidió la transferencia por falta de espacio.");
        }

        // El alijo conserva el hacha intacta
        imprimirEstado(mochila, "MOCHILA TRAS EL INTENTO FALLIDO (El Hacha [4] debe seguir acá)");
        imprimirEstado(alijo, "ALIJO TRAS EL INTENTO FALLIDO (El Hacha [4] debe seguir acá)");

        System.out.println("\n==================================================");
        System.out.println("        TESTS DE EXCEPCIONES FINALIZADOS          ");
        System.out.println("==================================================");
    }

    private static void imprimirPantalla(Personaje jugador, Inventario mochila, Inventario alijo) {
        imprimirEquipamiento(jugador);
        imprimirEstado(mochila, "MOCHILA DEL JUGADOR");
        imprimirEstado(alijo, "PESTAÑA ACTUAL DEL ALIJO");
    }

    private static void imprimirEquipamiento(Personaje p) {
        System.out.println("\n--- EQUIPAMIENTO ACTUAL ---");
        System.out.println("ARMA:       " + (p.getArmaEquipada() != null ? "[ID: " + p.getArmaEquipada().getId() + "]" : "[ Vacío ]"));
        System.out.println("CASCO:      " + (p.getCasco() != null ? "[ID: " + p.getCasco().getId() + "]" : "[ Vacío ]"));
    }

    public static void imprimirEstado(Inventario inv, String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        for (int y = 0; y < inv.getAlto(); y++) {
            for (int x = 0; x < inv.getAncho(); x++) {
                Item itemEnCelda = inv.obtenerItem(x, y);
                if (itemEnCelda == null) {
                    System.out.print("[ ] ");
                } else {
                    System.out.print("[" + itemEnCelda.getId() + "] "); 
                }
            }
            System.out.println();
        }
        System.out.println("---------------------------------");
    }
}