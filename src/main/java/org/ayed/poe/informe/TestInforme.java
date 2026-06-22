package org.ayed.poe.informe;

import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.grafo.HeuristicaPosicionables;

public class TestInforme {
	
	//
	public static void main(String[] args)
	{
		long semilla = 35L;
		Mazmorra mazmorra = Mazmorra.generarMazmorraTest(semilla);
		Casillero origen = mazmorra.obtenerCasillero(5, 12);
		Casillero destino = mazmorra.obtenerCasillero(12, 18);
		
		Grafo<Casillero> grafo = mazmorra.getVisitables();
		
		MedidorBFS<Casillero> medidorBFS = new MedidorBFS<>();
		MedidorDFS<Casillero> medidorDFS = new MedidorDFS<>();
		Heuristica<Casillero> heuristica = new HeuristicaPosicionables();
		MedidorAEstrella<Casillero> medidorAStar = new MedidorAEstrella<>(heuristica);
		
		int iteraciones = 100; 
		long tiempoTotalBFS = 0, tiempoTotalDFS = 0, tiempoTotalAEstrella = 0;
		int opsBFS = 0, opsDFS = 0, opsAEstrella = 0;
		
		System.out.println("Iniciando test. (" + iteraciones + " iteraciones)\n");

		for(int i = 0; i < iteraciones; i++) {
			long inicio = System.nanoTime();
			opsBFS = medidorBFS.medirOperaciones(origen, destino, grafo);
			long fin = System.nanoTime();
			tiempoTotalBFS += (fin - inicio);
		}

		for(int i = 0; i < iteraciones; i++) {
			long inicio = System.nanoTime();
			opsDFS = medidorDFS.medirOperaciones(origen, destino, grafo);
			long fin = System.nanoTime();
			tiempoTotalDFS += (fin - inicio);
		}

		for(int i = 0; i < iteraciones; i++) {
			long inicio = System.nanoTime();
			opsAEstrella = medidorAStar.medirOperaciones(origen, destino, grafo);
			long fin = System.nanoTime();
			tiempoTotalAEstrella += (fin - inicio);
		}

		System.out.println("Resultados (Semilla " + semilla + "):");
		System.out.println("Origen: (" + origen.getFila() + "," + origen.getColumna() + ") -> Destino: (" + destino.getFila() + "," + destino.getColumna() + ")\n");

		System.out.println("1. BFS");
		System.out.println("   Operaciones (Nodos Expandidos): " + opsBFS);
		System.out.println("   Tiempo Promedio: " + (tiempoTotalBFS / iteraciones) + " ns\n");

		System.out.println("2. DFS");
		System.out.println("   Operaciones (Nodos Expandidos): " + opsDFS);
		System.out.println("   Tiempo Promedio: " + (tiempoTotalDFS / iteraciones) + " ns\n");

		System.out.println("3. A*");
		System.out.println("   Operaciones (Nodos Expandidos): " + opsAEstrella);
		System.out.println("   Tiempo Promedio: " + (tiempoTotalAEstrella / iteraciones) + " ns\n");
	}
}
