package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.Iterador;

class IteradorLista<T> implements Iterador<T> {
    private Lista<T> lista;
    private Nodo<T> cursor;
    private int indice;

    /**
     * Constructor de Iter.
     *
     * @param lista Lista a iterar.
     */
    IteradorLista(Lista<T> lista) {
        this.lista = lista;
        this.indice = 0;
        this.cursor = lista.primero;
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        this.lista = lista;
        this.indice = 0;
        this.cursor = lista.primero;
        for (int i = 0; i < indice; i++) {
            siguiente();
        }
    }

    @Override
    public T dato() {
        if (this.cursor == null) {
            throw new ExcepcionNoHayDato("No hay datos en el iterador.");
        }
        return cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
        return this.cursor != null;
    }

    @Override
    public void siguiente() {
        if (!haySiguiente()) {
            throw new ExcepcionNoHayDato("No hay dato siguiente.");
        }
        this.cursor = this.cursor.siguiente;
        this.indice++;
    }

    @Override
    public boolean hayAnterior() {
        return indice > 0;
    }

    @Override
    public void anterior() {
        if (!hayAnterior()) {
            throw new ExcepcionNoHayDato("No hay dato anterior.");
        }
        if (cursor == null) {
            this.cursor = lista.ultimo;
        } else {
            this.cursor = cursor.anterior;
        }
        this.indice--;
    }

    @Override
    public void agregar(T dato) {
        lista.agregar(dato, this.indice);
        this.indice++;
    }

    @Override
    public void modificarDato(T dato) {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("No hay dato para modificar.");
        }
        cursor.dato = dato;
    }

    @Override
    public T eliminar() {
        if (this.cursor == null) {
            throw new ExcepcionNoHayDato("No hay dato para eliminar (el iterador está al final).");
        }
        this.cursor = this.cursor.siguiente;
        return lista.eliminar(this.indice);
    }
}
