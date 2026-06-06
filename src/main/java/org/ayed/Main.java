package org.ayed;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.ComparadorGenerico;

public class Main {
    public static void main(String[] args) {
        ComparadorGenerico<Integer> comparador = new ComparadorGenerico<>();
        ColaPrioridad<Integer> Cola = new ColaPrioridad<Integer>(comparador);


        Cola.agregar(20);
        Cola.agregar(5);
        Cola.agregar(5);
        Cola.agregar(5);
        Cola.agregar(1);
        Cola.agregar(2);
        Cola.agregar(2);
        Cola.agregar(2);
        Cola.agregar(2);
        Cola.agregar(10);
        ColaPrioridad<Integer> Cola2 = new ColaPrioridad<>(comparador);
        System.out.println(Cola.tamanio());
        System.out.println("----------------");
        Cola.MostrarCola();
        System.out.println("----------------");
        for(int i = Cola.tamanio(); i > 0; i--){
            System.out.println(Cola.eliminar());
        }
    }
}
