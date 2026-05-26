package org.ayed.tda.grafo;

import java.util.Map;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.ComparadorBuscarCamino;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Lista;

public class BuscadorCamino<T> {
	
	private Grafo<T> grafo;
	private T origen;
	private T destino;
	private ColaPrioridad<T> openSet;
	private Conjunto<T> closeSet;
	private Diccionario<T, Integer> pesosOpciones;
	private Heuristica<T> heuristica;
	
	/**Constructor de BuscadorCamino
	 * 
	 * @param h Heuristica a utilizar
	 */
	public BuscadorCamino(Heuristica<T> h)
	{
		this.heuristica = h;
	}
	
	/**Busca el camino más óptimo desde el origen hasta el destino indicado.
	 * 
	 * @param origen Vertice del que se parte
	 * @param destino Vertice a llegar
	 * @param grafo Grafo necesario para analizar las aristas
	 * @return una lista con los vértices ordenados de origen a destino, con el camino más óptimo encontrado.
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
		this.pesosOpciones.agregar(actual, 0);
		
		while(actual != destino && !openSet.vacio())
		{
			if(!closeSet.contiene(actual))
			{
				opciones = this.grafo.obtenerAdyacentes(actual);
				cargarOpciones(opciones, caminoInvertido, actual);
			}
			
			closeSet.agregar(actual);
			openSet.eliminar();
			if(!openSet.vacio())
			{
				actual = (T) openSet.siguiente();
			}
		}
		
		if(actual == destino)
		{
			ordenarLista(caminoInvertido, caminoASeguir);
		}
		
		return caminoASeguir;
	}
	
	/**Carga las variables que se utilizan en buscarCamino
	 * 
	 * @param origen Vertice donde se empieza
	 * @param destino Vertice a alcanzar
	 * @param grafo Grafo donde estan contenidos los vertices
	 * @param n Cantidad de vértices en el grafo
	 */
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
	
	/**Analiza el Map 'opciones'. Aquellos vértices que no se encuentren registrados, 
	 * serán incluidos en la Open Set y en el diccionario 'pesosOpciones'. En caso de
	 * ya haber sido registradospero se ha encontrado un peso menor, se actualizará 
	 * el diccionario.
	 * 
	 * @param opciones Mapa donde se encuentran todos los adyacentes
	 * @param caminoInvertido Diccionario que víncula cada vértice con su vértice "padre"
	 * @param actual Vertice sobre el que se paró para mirar los adyacentes
	 */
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
					if(openSet.)
					openSet.agregar(opcion);
				}
			}
		}
	}
	
	/**Ordena y arma la lista definitiva que será retornada.
	 * 
	 * @param caminoInvertido Diccionario que víncula a los vértices con sus "padres".
	 * @param caminoASeguir Lista ordenada
	 */
	public void ordenarLista(Diccionario<T, T> caminoInvertido, Lista<T> caminoASeguir)
	{
		Lista<T> aux = new Lista<>();
		T paso = this.destino;
		while(paso != null)
		{
			aux.agregar(paso);
			paso = caminoInvertido.obtenerValor(paso);
		}
		
		for(int i = aux.tamanio() - 1; i >= 0; i--)
		{
			caminoASeguir.agregar(aux.dato(i));
		}
	}
}
