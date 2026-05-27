package org.ayed.tda.grafo;

public class HeuristicaPosicionables<T> implements Heuristica<T>{

	@Override
	public int calcularPuntaje(T origen, T destino) {
		return 0;
	}
	
	/*public int calcularPuntaje(T origen, T destino)
	{
		int dx = Math.abs(origen.getX() - destino.getX());
		int dy = Math.abs(origen.getY() - destino.getY());
		return dx + dy;
	}*/

}
