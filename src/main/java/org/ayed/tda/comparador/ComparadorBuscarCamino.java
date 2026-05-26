package org.ayed.tda.comparador;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Heuristica;

public class ComparadorBuscarCamino<T> implements Comparador<T>{
	private Diccionario<T, Integer> pesos;
	private Heuristica<T> h;
	private T destino;
	
	/**
	 * Constructor de la clase ComparadorBuscarCamino
	 * 
	 * @param pesos
	 * @param h
	 * @param destino
	 */
	public ComparadorBuscarCamino(Diccionario<T, Integer> pesos, Heuristica<T> h, T destino)
	{
		this.pesos = pesos;
		this.h = h;
		this.destino = destino;
	}
	
	@Override
	public int comparar(T dato1, T dato2) {
		int resultado = 0;
		int camino1 = pesos.obtenerValor(dato1) + h.calcularPuntaje(dato1, destino);
		int camino2 = pesos.obtenerValor(dato2) + h.calcularPuntaje(dato2, destino);
		if (camino1 > camino2)
		{
			resultado = 1;
		}
		else if(camino1 < camino2)
		{
			resultado = -1;
		}
		
		return resultado;
	}

	
}
