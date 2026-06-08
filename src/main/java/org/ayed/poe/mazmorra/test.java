package org.ayed.poe.mazmorra;

import org.ayed.poe.entidad.MovimientoJugador;
import org.ayed.poe.entidad.Personaje;

public class test {
    public static void main(String[] args) {

        Personaje oso = new Personaje(12, 12, null);
        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 1");
        Mazmorra mazmorra1 = Mazmorra.generarMazmorraInicial(oso);
        System.out.println(mazmorra1);
       /* Casillero[] salidasM1 = mazmorra1.getSalidas();
        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 2 (CONECTADA CON LA DE ARRIBA)");
        Mazmorra mazmorra2 =Mazmorra.generarMazmorraSiguiente(salidasM1, oso);
        System.out.println(mazmorra2);
        Casillero[] salidasM2 = mazmorra2.getSalidas();
        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 3 (CONECTADA CON LA DE ARRIBA)");
        Mazmorra mazmorra3 = Mazmorra.generarMazmorraSiguiente(salidasM2, oso);
        System.out.println(mazmorra3);
        */
        
        System.out.println(" -------------------- ");
        MovimientoJugador.generarMovimiento(oso, mazmorra1);
    }
    }

