package org.ayed.tda.grafo;

public class HeuristicaAlgorithm<T> implements Heuristica<T>{
	
	public int calcularPuntaje(T origen, T destino)
	{
		int dx = Math.abs(origen.getX() - destino.getX());
		int dy = Math.abs(origen.getY() - destino.getY());
		return dx + dy;
	}
}
