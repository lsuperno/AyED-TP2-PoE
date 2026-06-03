package org.ayed.poe.mazmorra;

public class test {
    public static void main(String[] args) {
        Mazmorra mazmorra = new Mazmorra();
        System.out.println(mazmorra);
        Mazmorra mazmorra2 = new Mazmorra();
        System.out.println(mazmorra2);
        Mazmorra mazmorra3 = new Mazmorra();
        System.out.println(mazmorra3);

        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 4");
        Mazmorra mazmorra4 = new Mazmorra();
        System.out.println(mazmorra4);
        Casillero[] salidasM1 = mazmorra4.getSalidas();
        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 5 (CONECRADA CON LA DE ARRIBA)");
        Mazmorra mazmorra5 = new Mazmorra(salidasM1);
        System.out.println(mazmorra5);
        Casillero[] salidasM4 = mazmorra5.getSalidas();
        System.out.println("///////////////////////////////////////////////////////////////");
        System.out.println("MAZMORRA 6 (CONECRADA CON LA DE ARRIBA)");
        Mazmorra mazmorra6 = new Mazmorra(salidasM4);
        System.out.println(mazmorra6);
    }
    }

