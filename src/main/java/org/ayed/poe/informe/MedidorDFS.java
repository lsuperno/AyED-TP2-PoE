package org.ayed.poe.informe;

import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Pila;
import org.ayed.tda.conjunto.Conjunto;
import java.util.Map;

public class MedidorDFS<T> {

	//
    public int medirOperaciones(T origen, T destino, Grafo<T> grafo) {
        int nodosExpandidos = 0;
        Pila<T> pila = new Pila<>();
        Conjunto<T> visitados = new Conjunto<>(400); 

        pila.agregar(origen);

        while (!pila.vacio()) {
            T actual = pila.eliminar();
            
            if (!visitados.contiene(actual)) {
                visitados.agregar(actual);
                nodosExpandidos++;

                if (actual.equals(destino)) {
                    return nodosExpandidos;
                }

                Map<T, Integer> adyacentes = grafo.obtenerAdyacentes(actual);
                if (adyacentes != null) {
                    for (T vecino : adyacentes.keySet()) {
                        if (!visitados.contiene(vecino)) {
                            pila.agregar(vecino);
                        }
                    }
                }
            }
        }
        return nodosExpandidos; 
    }
}
