package org.ayed.tda.comparador;

public class ComparadorGenerico<T extends Comparable<T>> implements Comparador<T>  {
	
	@Override
	public int comparar(T dato1, T dato2) {
		int valor = 0;
		if (dato1.compareTo(dato2) < 0) {
			valor = -1;
		}
		if (dato1.compareTo(dato2) > 0) {
			valor = 1;
		}
		return valor;
	}
}
