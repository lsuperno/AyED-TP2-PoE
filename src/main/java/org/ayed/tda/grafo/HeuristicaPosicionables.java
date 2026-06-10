package org.ayed.tda.grafo;

import org.ayed.poe.mazmorra.Casillero;

public class HeuristicaPosicionables implements Heuristica<Casillero>{

	@Override
	public int calcularPuntaje(Casillero origen, Casillero destino)
	{
		int dx = Math.abs(origen.getColumna() - destino.getColumna());
		int dy = Math.abs(origen.getFila() - destino.getFila());
		return dx + dy;
	}

}
