package org.ayed.poe.informe;

import java.util.Map;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.ComparadorBuscarCamino;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.lista.Lista;

public class MedidorAEstrella<T> {
    
	//
    private Grafo<T> grafo;
    private T origen;
    private T destino;
    private ColaPrioridad<T> openSet;
    private Conjunto<T> closeSet;
    private Diccionario<T, Integer> pesosOpciones;
    private Heuristica<T> heuristica;
    
    public MedidorAEstrella(Heuristica<T> h) {
        this.heuristica = h;
    }
    
    public int medirOperaciones(T origen, T destino, Grafo<T> grafo) {
        int nodosExpandidos = 0;
        
        int totalCasilleros = grafo.cantidadVertices();
        Diccionario<T, T> caminoInvertido = new Diccionario<>(totalCasilleros);
        Map<T, Integer> opciones;
        
        cargarVariables(origen, destino, grafo, totalCasilleros);
        
        this.openSet.agregar(origen);
        this.pesosOpciones.agregar(origen, 0);
        T actual = null;
        
        while(actual != destino && !openSet.vacio()) {
            actual = (T) this.openSet.siguiente();
            openSet.eliminar();
            
            nodosExpandidos++;
            
            if(!closeSet.contiene(actual)) {
                closeSet.agregar(actual);
                opciones = this.grafo.obtenerAdyacentes(actual);
                cargarOpciones(opciones, caminoInvertido, actual);
            }
        }
        
        return nodosExpandidos;
    }
	
	public void cargarVariables(T origen, T destino, Grafo grafo, int n)
	{
		this.pesosOpciones = new Diccionario<>(n);
		ComparadorBuscarCamino<T> comparador = new ComparadorBuscarCamino<>(pesosOpciones, heuristica, destino);
		this.grafo = grafo;
		this.origen = origen;
		this.destino = destino;
		this.openSet = new ColaPrioridad<>(comparador);
		this.closeSet = new Conjunto<>(n);
	}
	
	public void cargarOpciones(Map<T, Integer> opciones, Diccionario<T, T> caminoInvertido, T actual)
	{
		for(T opcion : opciones.keySet())
		{
			if(!closeSet.contiene(opcion))
			{
				int costoAcumulado = pesosOpciones.obtenerValor(actual) + grafo.obtenerArista(actual, opcion);
				if(pesosOpciones.obtenerValor(opcion) == null || pesosOpciones.obtenerValor(opcion) > costoAcumulado)
				{
					pesosOpciones.agregar(opcion, costoAcumulado);
					caminoInvertido.agregar(opcion, actual);
					openSet.agregar(opcion);
				}
			}
		}
	}
}
