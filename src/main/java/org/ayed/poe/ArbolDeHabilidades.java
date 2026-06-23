package org.ayed.poe;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Scanner;

import org.ayed.poe.pasivas.TipoAtributo;
import org.ayed.poe.pasivas.TipoModificador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.BuscadorCamino;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.HeuristicaArbol;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.VectorDinamico;

public class ArbolDeHabilidades {
	private Grafo<Pasiva> grafo;
	private Conjunto<Pasiva> adquiridas;
	private Diccionario<Integer, Pasiva> pasivasPorId;
	private VectorDinamico<Integer> IdsPasivasAdquiridas;
	private Pasiva primera;
	private int puntosDisponibles;
	private int cantidadPasivas = 0;
	
	/**
	 * Constructor de arbol de habilidades para el jugador
	 */
	public ArbolDeHabilidades()
	{
		this.grafo = new Grafo<>();
		this.pasivasPorId = new Diccionario<>(50);
		this.primera = null;
		this.cargarArbolBase();
		this.adquiridas = new Conjunto<>(cantidadPasivas);
		this.adquiridas.agregar(this.primera);
		this.IdsPasivasAdquiridas = new VectorDinamico<>();
	}

	
	/**
	 * Asigna la pasiva escogida, siempre y cuando cuente con los puntos disponibles. En caso de querer asignar
	 * una pasiva que no se encuentre conectada con las pasivas adquiridas, se adquirirán también aquellas pasivas
	 * necesarias para lograr el camino más corto hacia la pasiva solicitada.
	 * 
	 * @param pasivaId ID de la Pasiva a asignar
	 */
	public void asignarPasiva(int pasivaId)
	{
		Pasiva pasiva = pasivasPorId.obtenerValor(pasivaId);
		if (pasiva == null) return;

		if(!this.adquiridas.contiene(pasiva))
		{
			Lista<Pasiva> camino = this.encontrarCaminoCorto(pasiva);
			if((camino != null) && (camino.tamanio() - 2 <= this.puntosDisponibles))
			{
				for(int i = 2; i < camino.tamanio(); i++)
				{
					this.adquiridas.agregar(camino.dato(i));
					this.IdsPasivasAdquiridas.agregar(pasivaId);
					this.puntosDisponibles -= 1;
				}
			}
		}
	}
	
	/**
	 * Desasigna la pasiva escogida. En caso de tener pasivas que dependan de esta, serán desasignadas también
	 * y los puntos serán devueltos.
	 * 
	 * @param pasiva
	 */
	public void desasignarPasiva(Pasiva pasiva)
	{
		if(!pasiva.equals(this.primera))
		{
			this.adquiridas.eliminar(pasiva);
			Conjunto<Pasiva> nuevoConjunto = encontrarPasivasConectadas();
			this.puntosDisponibles += 1 + (this.adquiridas.tamanio() - nuevoConjunto.tamanio());
			this.adquiridas = nuevoConjunto;
		}
	}
	
	/**
	 * Carga el arbol base al grafo de la clase a partir de un archivo de texto.
	 */
	private void cargarArbolBase()
	{
		File arbolBase = new File("src/main/resources/arbol/arbolbase.csv");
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
					TipoAtributo atributo = TipoAtributo.valueOf(datos[2].trim().toUpperCase());
					TipoModificador tipoModificador = TipoModificador.valueOf(datos[3].trim().toUpperCase());
					float valor = Float.parseFloat(datos[4].trim());
					String descripcion = datos[5].trim();
					Pasiva pasiva = new Pasiva(id, nombre, atributo, tipoModificador, valor, descripcion);
					this.grafo.agregarVertice(pasiva);
					this.pasivasPorId.agregar(pasiva.getId(), pasiva);
					this.cantidadPasivas += 1;
					
					if(primera == null)
					{
						primera = pasiva;
					}
				}
			}
			
			this.cargarAristasBase(this.pasivasPorId);
			scanner.close();
			
		}
		catch(FileNotFoundException e)
		{
			System.out.println(e.getMessage());		
		}
	}
	
	/**
	 * Conecta las pasivas del grafo, creando aristas entre pares descritos en un archivo de texto.
	 * 
	 * @param pasivasCargadas Diccionario que contiene todas las pasivas cargadas en cargarArbolBase.
	 */
	private void cargarAristasBase(Diccionario<Integer, Pasiva> pasivasCargadas)
	{
		File aristasBase = new File("src/main/resources/arbol/aristasarbolbase.csv");
		try
		{
			Scanner scanner = new Scanner(aristasBase);
			
			if (scanner.hasNextLine()) {
	            scanner.nextLine(); 
	        }
			
			while(scanner.hasNextLine())
			{
				String linea = scanner.nextLine().trim();
				
				if(!linea.isEmpty())
				{
					String[] datos = linea.split(",");
					int idUno = Integer.parseInt(datos[0]);
					int idDos = Integer.parseInt(datos[1]);
					
				    Pasiva uno = pasivasCargadas.obtenerValor(idUno);
				    Pasiva dos = pasivasCargadas.obtenerValor(idDos);
					if(uno != null && dos != null)
					{
						this.grafo.agregarArista(uno, dos, 1);
					}
				}
			}
			
			scanner.close();
			
		}
		catch(FileNotFoundException e)
		{
			System.out.println(e.getMessage());		
		}
	}

	/**
	 * Encuentra el camino más eficiente para llegar hasta una pasiva, utilizando una pasiva auxiliar
	 * que se conecta con todas las pasivas ya adquiridas, por lo que la lista será algo como:
	 * [AUX, ADQUIRIDO, NO ADQUIRIDO, NO ADQUIRIDO...., DESTINO]
	 * 
	 * @param pasiva Destino de la busqueda
	 * @return Lista con el camino más eficiente
	 */
	private Lista<Pasiva> encontrarCaminoCorto(Pasiva pasiva)
	{
		Pasiva aux = new Pasiva(-1, "aux", null, null, 0, "");
		this.grafo.agregarVertice(aux);
		
		Iterador<Pasiva> iteradorAdquiridas = this.adquiridas.iterador();
		while(iteradorAdquiridas.haySiguiente())
		{
			Pasiva procesada = iteradorAdquiridas.dato();
			this.grafo.agregarArista(aux, procesada, 0);
			iteradorAdquiridas.siguiente();
		}

		HeuristicaArbol<Pasiva> h = new HeuristicaArbol<>();
		BuscadorCamino<Pasiva> buscador = new BuscadorCamino<>(h);
		Lista<Pasiva> camino = buscador.buscarCamino(aux, pasiva, grafo);
		this.grafo.eliminarVertice(aux);
		return camino;
	}
	
	/**
	 * Busqueda BFS para ver que pasivas se encuentran conectadas entre sí.
	 * 
	 * @return Conjunto con todas las pasivas conectadas
	 */
	private Conjunto<Pasiva> encontrarPasivasConectadas()
	{
		Conjunto<Pasiva> nuevoConjunto = new Conjunto<>(cantidadPasivas);
		Cola<Pasiva> cola = new Cola<>();
		
		cola.agregar(primera);
		nuevoConjunto.agregar(primera);
		
		while(!cola.vacio())
		{
			Pasiva aux = cola.eliminar();
			Map<Pasiva, Integer> vecinos = this.grafo.obtenerAdyacentes(aux);
			for(Pasiva p : vecinos.keySet())
			{
				if(this.adquiridas.contiene(p) && !nuevoConjunto.contiene(p))
				{
					cola.agregar(p);
					nuevoConjunto.agregar(p);
				}
			}
		}
		
		return nuevoConjunto;
	}
	
	/**
     * Devuelve una pasiva en base a su clave ID.
     * @param id identificador numérico.
     * @return La instancia de la pasiva asociada.
     */
	public Pasiva getPasivaPorId(int id) {
		return pasivasPorId.obtenerValor(id);
	}
	
	/**
     * Obtiene el saldo de puntos del Árbol de Habilidades del jugador.
     * @return Entero con los puntos de habilidad libres.
     */
	public int getPuntosDisponibles()
	{
		return puntosDisponibles;
	}
	
	/**
     * Actualiza una nueva cantidad de puntos disponibles al árbol.
     * @param puntosDisponibles El nuevo entero de puntos de reserva.
     */
	public void setPuntosDisponibles(int puntosDisponibles)
	{
		this.puntosDisponibles = puntosDisponibles;
	}
	/**
     * Obtiene el conjunto completo de pasivas compradas por la entidad jugador.
     * @return Conjunto con las pasivas adquiridas.
     */
	public Conjunto<Pasiva> getPasivasAdquiridas() {
		return adquiridas;
	}
	
	/**
     * Devuelve el vector con los IDs de las pasivas adquiridas.
     * @return VectorDinamico con los enteros de identificación.
     */
	public VectorDinamico<Integer> getIdsPasivasAdquiridas()
	{
		return IdsPasivasAdquiridas;
	}
	/**
     * Devuelve la estructura interna de Grafo principal del árbol.
     * @return El Grafo de pasivas.
     */
	public Grafo<Pasiva> getGrafo()
	{
		return this.grafo;
	}
}
