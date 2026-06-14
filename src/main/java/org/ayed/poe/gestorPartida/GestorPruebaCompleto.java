package org.ayed.poe.gestorPartida;

import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.Rareza;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.armadura.TipoArmadura;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.escondite.Escondite;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.objetos.TipoArma;

public class GestorPruebaCompleto {
    public static void main(String[] args) {
        System.out.println("=== 🎮 INICIANDO TEST DE GUARDADO Y CARGA COMPLETO 🎮 ===\n");

        // -------------------------------------------------------------------------
        // 1. CREACIÓN DEL ESTADO INICIAL DEL JUEGO
        // -------------------------------------------------------------------------
        // Creamos un personaje nivel 5 con 150 de vida y 60 de maná (sin casillero inicial por ahora)
        Personaje personajeOriginal = new Personaje(5, 150, 60, null, 20, 100, 3);
        Escondite esconditeOriginal = new Escondite();

        // Creamos los ítems reales del juego usando sus constructores lógicos
        // (Asumimos ID, rareza ordinaria, tipo, daño/defensa y en armaduras: ancho y alto)
        Arma espadaExcalibur = new Arma(10, Rareza.NORMAL, TipoArma.ESPADA_LARGA, 120); // ID 10, Única (3)
        Armadura cascoVikingo = new Armadura(20, 2, 2, 45, Rareza.NORMAL, TipoArmadura.CASCO); // ID 20, Rara (2), tamaño 2x2

        // Equipamos la espada y metemos el casco en la mochila del jugador
        personajeOriginal.setArmaEquipada(espadaExcalibur);
        personajeOriginal.getInventario().colocarItem(0, 0, cascoVikingo);

        // Agregamos una pestaña extra al alijo y metemos otro casco idéntico en la pestaña 2
        esconditeOriginal.comprarPestania(10); // Le pasamos oro suficiente
        esconditeOriginal.cambiarPestania(1);  // Nos movemos a la segunda pestaña
        esconditeOriginal.getPestaniaActual().colocarItem(5, 5, cascoVikingo);
        esconditeOriginal.cambiarPestania(0);  // Volvemos a la primera

        System.out.println("--- 🛠️ ESTADO INICIAL ANTES DE GUARDAR ---");
        imprimirEstado(personajeOriginal, esconditeOriginal);

        // -------------------------------------------------------------------------
        // 2. EJECUCIÓN DEL GUARDADO
        // -------------------------------------------------------------------------
        GestorPartida gestor = new GestorPartida(esconditeOriginal, personajeOriginal);
        String rutaArchivo = "partida_final.json";
        
        System.out.println("\n💾 Guardando partida en '" + rutaArchivo + "'...");
        gestor.guardarPartida(rutaArchivo, personajeOriginal, esconditeOriginal);
        System.out.println("✨ ¡Guardado exitoso!");

        // -------------------------------------------------------------------------
        // 3. VACIADO ABSOLUTO DE LA MEMORIA (Simulación de cerrar el juego)
        // -------------------------------------------------------------------------
        System.out.println("\n🧹 [VACIANDO DATOS] Eliminando ítems y reiniciando personajes en memoria...");
        
        // Desequipamos y limpiamos las grillas reemplazando las instancias
        personajeOriginal = null;
        esconditeOriginal = null;
        
        System.out.println("❌ Estado actual en memoria: personajeOriginal = null, esconditeOriginal = null");

        // -------------------------------------------------------------------------
        // 4. EJECUCIÓN DE LA CARGA Y RECONSTRUCCIÓN
        // -------------------------------------------------------------------------
        System.out.println("\n🔄 Cargando y reconstruyendo desde el archivo JSON...");
        
        // Creamos un gestor vacío temporal para ejecutar la carga
        GestorPartida gestorCarga = new GestorPartida(null, null);
        GestorPartida resultadoCarga = gestorCarga.cargarPartida(rutaArchivo);

        if (resultadoCarga != null) {
            Personaje personajeCargado = resultadoCarga.getPersonaje();
            Escondite esconditeCargado = resultadoCarga.getEscondite();

            System.out.println("✨ ¡Carga y reconstrucción completada con éxito!");
            
            System.out.println("\n--- 📜 ESTADO RECONSTRUIDO POST-CARGA ---");
            imprimirEstado(personajeCargado, esconditeCargado);
            
            // Verificación doble de que los objetos recuperaron sus métodos lógicos
            if (personajeCargado.getArmaEquipada() != null) {
                System.out.println("\n✅ Test de comportamiento: El arma cargada mantiene su tipo lógico: " 
                    + personajeCargado.getArmaEquipada().getTipoArma());
            }
        } else {
            System.err.println("🚨 Error crítico: No se pudo cargar el archivo de partida.");
        }
    }

    /**
     * Método auxiliar para mostrar de forma compacta qué tienen los objetos en la consola
     */
    private static void imprimirEstado(Personaje pj, Escondite esc) {
        System.out.println("👤 PERSONAJE:");
        System.out.println("   • Nivel: " + pj.getNivel() + " | Vida Máx: " + pj.getVidaMaxima() + " | Puntos Habilidad: " + pj.getPuntosHabilidad());
        
        Item arma = pj.getArmaEquipada();
        System.out.println("   • Ranura Arma: " + (arma != null ? "[ID: " + arma.getId() + " - Arma Tipo " + ((Arma)arma).getTipoArma() + " / Daño: " + ((Arma)arma).getDanio() + "]" : "VACÍO"));
        
        // Chequeamos si hay algo en la coordenada 0,0 de la mochila
        Item itemMochila = pj.getInventario().obtenerItem(0, 0);
        System.out.println("   • Mochila (Casillero 0,0): " + (itemMochila != null ? "[ID: " + itemMochila.getId() + " - Armadura Tipo " + ((Armadura)itemMochila).getTipoArmadura() + "]" : "VACÍO"));

        System.out.println("📦 ESCONDITE:");
        System.out.println("   • Pestañas compradas: " + esc.getPestaniasCompradas());
        
        esc.cambiarPestania(1); // Revisamos la pestaña 2 que creamos
        Item itemAlijo = esc.getPestaniaActual().obtenerItem(5, 5);
        System.out.println("   • Alijo Pestaña 2 (Casillero 5,5): " + (itemAlijo != null ? "[ID: " + itemAlijo.getId() + " - Detectado]" : "VACÍO"));
        esc.cambiarPestania(0); // Dejamos en orden
    }
}