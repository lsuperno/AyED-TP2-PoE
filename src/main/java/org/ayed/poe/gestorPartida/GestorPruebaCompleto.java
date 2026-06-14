package org.ayed.poe.gestorPartida;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.TipoTerreno;

public class GestorPruebaCompleto {
    public static void main(String[] args) {
        System.out.println("⚠️ IMPRIMIENDO PRUEBA DE FUEGO: Forzando Referencia Circular... ⚠️");

        // 1. Instanciamos un casillero de tipo PISO (caminable)
        Casillero casilleroInocente = new Casillero(0, 0, TipoTerreno.PISO);

        // 2. Instanciamos el personaje pasándole ese casillero.
        // Ojo: El constructor de Personaje llama a super() y adentro hace:
        // casilleroInicial.colocarOcupante(this); 
        // ¡Acá ya se armó el ciclo cerrado en memoria!
        Personaje personajeCruel = new Personaje(100, 50, casilleroInocente);

        // 3. Intentamos serializar el Personaje DIRECTAMENTE con GSON
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            System.out.println("💥 Intentando convertir Personaje a JSON directo...");
            
            // GSON va a empezar a viajar: Personaje -> Entidad -> Casillero -> Personaje...
            String jsonMortal = gson.toJson(personajeCruel); 
            
            // Si por algún milagro de la física de Java no explota, imprimiría esto:
            System.out.println(jsonMortal);

        } catch (StackOverflowError e) {
            System.out.println("\n💀 ¡BOOM! Explotó la memoria (StackOverflowError) esperado.");
            System.out.println("GSON se quedó atrapado en un bucle infinito entre el Personaje y su Casillero.");
            System.out.println("Estructura de la pila de llamadas colapsada.");
        } catch (Exception e) {
            System.out.println("Ocurrió otro error: " + e.getMessage());
        }
    }
}