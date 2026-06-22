package org.ayed.poe.informe;

import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Cola; 
import java.util.Map;

public class MedidorBFS<T> {

	//
    public int medirOperaciones(T origen, T destino, Grafo<T> grafo) {
        int nodosExpandidos = 0;

        Cola<T> cola = new Cola<>();
        
        Conjunto<T> visitados = new Conjunto<>(400); 

        cola.agregar(origen);
        visitados.agregar(origen);

        while (!cola.vacio()) {
            T actual = cola.eliminar();
            
            nodosExpandidos++;
            
  
            if (actual.equals(destino)) {
                return nodosExpandidos; 
            }

            Map<T, Integer> adyacentes = grafo.obtenerAdyacentes(actual);
            
            if (adyacentes != null) {
                for (T vecino : adyacentes.keySet()) {
                    if (!visitados.contiene(vecino)) {
                        visitados.agregar(vecino);
                        cola.agregar(vecino);
                    }
                }
            }
        }

        return nodosExpandidos; 
    }
}