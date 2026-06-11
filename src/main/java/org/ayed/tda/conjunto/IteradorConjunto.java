package org.ayed.tda.conjunto;

import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.tupla.Tupla;

public class IteradorConjunto<T> implements Iterador<T> {
	
	private Iterador<Tupla<T, Object>> iteradorDiccionario;
	
	public IteradorConjunto(Diccionario<T, Object> diccionario)
	{
		this.iteradorDiccionario = diccionario.iterador();
	}

	@Override
	public T dato() {
		return this.iteradorDiccionario.dato().clave();
	}

	@Override
	public boolean haySiguiente() {
		return this.iteradorDiccionario.haySiguiente();
	}

	@Override
	public void siguiente() {
		this.iteradorDiccionario.siguiente();
	}

	@Override
	public boolean hayAnterior() {
		return this.iteradorDiccionario.hayAnterior();
	}

	@Override
	public void anterior() {
		this.iteradorDiccionario.anterior();
	}

	@Override
	public void agregar(T dato) {
		this.iteradorDiccionario.agregar(null);
	}

	@Override
	public void modificarDato(T dato) {
		this.iteradorDiccionario.modificarDato(null);
	}

	@Override
	public T eliminar() {
		Tupla<T, Object> eliminado = this.iteradorDiccionario.eliminar();
		return eliminado.clave();
	}
}
