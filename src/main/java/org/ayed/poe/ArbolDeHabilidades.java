package org.ayed.poe;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.grafo.Grafo;

public class ArbolDeHabilidades {
	private Grafo<Pasiva> grafo;
	private Conjunto<Pasiva> adquiridas;
	private int puntosDisponibles;
	private int cantidadPasivas = 0;
	
	public ArbolDeHabilidades()
	{
		this.grafo = new Grafo<>();
		/*this.cargarArbolBase();*/
		this.adquiridas = new Conjunto<>(cantidadPasivas);
	}
	
	/*private void cargarArbolBase()
	{
		File arbolBase = new File("src/resources/arbolbase.csv");
		try
		{
			Scanner scanner = new Scanner(arbolBase);
			
			if (scanner.hasNextLine()) {
	            scanner.nextLine(); 
	        }
			
			while(scanner.hasNextLine())
			{
				String linea = scanner.nextLine().trim();
				
				if(!linea.isEmpty())
				{
					String[] datos = linea.split(",");
					int id = Integer.parseInt(datos[0].trim());
					String nombre = datos[1].trim();
					String atributo = datos[2].trim();
					int valor = Integer.parseInt(datos[3].trim());
					Pasiva pasiva = new Pasiva(id, nombre, atributo, valor);
					this.grafo.agregarVertice(pasiva);
					this.cantidadPasivas += 1;
				}
			}
			
			scanner.close();
		}
		catch(FileNotFoundException e)
		{
			System.out.println(e.getMessage());		
		}
	}*/
	
	/*public void asignarPasiva()
	{
		Pasiva aux = new Pasiva(-1, "aux", "aux", 0);
		this.grafo.agregarVertice(aux);
		for(Pasiva p : this.adquiridas)
		{
			
		}
	}*/
	
	public void desasignarPasiva()
	{
		
	}
}
