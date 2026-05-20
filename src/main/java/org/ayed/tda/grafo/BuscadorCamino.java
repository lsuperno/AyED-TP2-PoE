package org.ayed.tda.grafo;

import java.util.Map;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.ComparadorGenerico;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Lista;

public class BuscadorCamino<T> {
	
	private Grafo grafo;
	private T origen;
	private T destino;
	private ColaPrioridad<T> openSet;
	private Conjunto<T> closeSet;
	private Diccionario<T, Integer> pesosOpciones;
	
	/**
	 * 
	 * @param origen
	 * @param destino
	 * @param grafo
	 * @return
	 */
	public Lista<T> buscarCamino(T origen, T destino, Grafo grafo)
	{
		int totalCasilleros = grafo.adyacencias.size();
		Lista<T> caminoASeguir = new Lista();
		Diccionario<T, T> caminoInvertido = new Diccionario<>(totalCasilleros);
		Map<T, Integer> opciones;
		cargarVariables(origen, destino, grafo, totalCasilleros);
		
		this.openSet.agregar(origen);
		T actual = (T) this.openSet.siguiente();
		
		while(actual != destino)
		{
			opciones = this.grafo.obtenerAdyacentes(actual);
			cargarOpciones(opciones, caminoInvertido, actual);
			
			closeSet.agregar(openSet.eliminar());
			actual = (T) openSet.siguiente();
		}
		
		ordenarLista(caminoInvertido, caminoASeguir);
		
		return caminoASeguir;
	}
	
	/**
	 * 
	 * @param origen
	 * @param destino
	 * @param grafo
	 * @param n
	 */
	public void cargarVariables(T origen, T destino, Grafo grafo, int n)
	{
		ComparadorGenerico comparador = new ComparadorGenerico<>();
		this.grafo = grafo;
		this.origen = origen;
		this.destino = destino;
		this.openSet = new ColaPrioridad<>(comparador);
		this.closeSet = new Conjunto<>(n);
		this.pesosOpciones = new Diccionario<>(n);
	}
	
	/**
	 * 
	 * @param opciones
	 * @param caminoInvertido
	 * @param actual
	 */
	public void cargarOpciones(Map<T, Integer> opciones, Diccionario<T, T> caminoInvertido, T actual)
	{
		for(T opcion : opciones.keySet())
		{
			if(!closeSet.contiene(opcion))
			{
				int pesoOpcion = grafo.obtenerArista(actual, opcion) + heuristica(opcion, destino);
				pesosOpciones.agregar(opcion, pesoOpcion);
				caminoInvertido.agregar(opcion, actual);
				openSet.agregar(opcion);
			}
		}
	}
	
	/**
	 * 
	 * @param caminoInvertido
	 * @param caminoASeguir
	 */
	public void ordenarLista(Diccionario<T, T> caminoInvertido, Lista<T> caminoASeguir)
	{
		T paso = this.destino;
		for(int i = caminoInvertido.tamanio() - 1; i >= 0; i--)
		{
			caminoASeguir.agregar(paso, i);
			paso = caminoInvertido.obtenerValor(paso);
		}
	}
}
