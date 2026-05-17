package org.ayed.tda.lista;

import org.ayed.tda.iterador.Iterador;

public class Lista<T> {
    Nodo<T> primero;
    Nodo<T> ultimo;
    int cantidadDatos;

    /**
     * Constructor de Lista.
     */
    public Lista() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Lista.
     *
     * @param lista Lista a copiar.
     *              No puede ser nula.
     * @throws ExcepcionLista si la lista es nula.
     */
    public Lista(Lista<T> lista) {
        if (lista == null) {
            throw new ExcepcionLista("La lista a copiar no puede ser nula.");
        }
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
        Nodo<T> actual = lista.primero;
        while (actual != null) {
            this.agregar(actual.dato);
            actual = actual.siguiente;
        }
    }

    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato, ultimo, null);
        if (cantidadDatos == 0) {
            primero = nuevoNodo;
        } else {
            ultimo.siguiente = nuevoNodo;
        }
        ultimo = nuevoNodo;
        cantidadDatos++;
    }

    /**
     * Agrega un dato a la lista en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * agregar(4, 1);
     * >> 0 -> 4 -> 1 -> 5 -> 3
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void agregar(T dato, int indice) {
        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("Indice fuera de rango: " + indice);
        }
        if (indice == cantidadDatos) {
            agregar(dato);
        } else if (indice == 0) {
            Nodo<T> nuevoNodo = new Nodo<>(dato, null, primero);
            primero.anterior = nuevoNodo;
            primero = nuevoNodo;
            cantidadDatos++;
        } else {
            Nodo<T> nodoSiguiente = obtenerNodo(indice);
            Nodo<T> nodoAnterior = nodoSiguiente.anterior;
            Nodo<T> nuevoNodo = new Nodo<>(dato, nodoAnterior, nodoSiguiente);
            nodoAnterior.siguiente = nuevoNodo;
            nodoSiguiente.anterior = nuevoNodo;
            cantidadDatos++;
        }
    }

    /**
     * Elimina el último dato de la lista
     *
     * @return el dato eliminado.
     * @throws ExcepcionLista si la lista está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("La lista esta vacia");
        }
        T dato;
        if (cantidadDatos == 1) {
            dato = primero.dato;
            primero = null;
            ultimo = null;
        } else {
            dato = ultimo.dato;
            ultimo = ultimo.anterior;
            ultimo.siguiente = null;
        }
        cantidadDatos--;
        return dato;
    }

    /**
     * Elimina el dato de la lista en el índice indicado por parámetro.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * eliminar(1);
     * >> 0 -> 5 -> 3
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato eliminado.
     */
    public T eliminar(int indice) {
        if (indice < 0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("Indice fuera de rango: " + indice);
        }
        T dato;
        if (indice == cantidadDatos - 1) {
            dato = ultimo.dato;
            eliminar();
        } else if (indice == 0) {
            dato = primero.dato;
            primero = primero.siguiente;
            primero.anterior = null;
            cantidadDatos--;
        } else {
            Nodo<T> nodoEliminar = obtenerNodo(indice);
            dato = nodoEliminar.dato;
            Nodo<T> nodoAnterior = nodoEliminar.anterior;
            Nodo<T> nodoSiguiente = nodoEliminar.siguiente;
            nodoAnterior.siguiente = nodoSiguiente;
            nodoSiguiente.anterior = nodoAnterior;
            cantidadDatos--;
        }
        return dato;
    }

    /**
     * Obtiene el dato de la lista en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato en el índice indicado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T dato(int indice) {
        if (indice < 0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("Indice fuera de rango: " + indice);
        }
        Nodo<T> nodoEncontrado = obtenerNodo(indice);
        return nodoEncontrado.dato;
    }

    /**
     * Modifica el dato de la lista en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {
        if (indice < 0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("Indice fuera de rango: " + indice);
        }
        Nodo<T> nodoEncontrado = obtenerNodo(indice);
        nodoEncontrado.dato = dato;
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el primer dato de la lista.
     *
     * @return el iterador.
     * @see Iterador
     */
    public Iterador<T> iterador() {
        return new IteradorLista<>(this);
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el índice indicado por parámetro.
     *
     * @param indice Índice del nodo inicial del iterador.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @return el iterador.
     * @throws ExcepcionLista si el índice no es válido.
     * @see Iterador
     */
    public Iterador<T> iterador(int indice) {
        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("Indice fuera de rango: " + indice);
        }
        return new IteradorLista<>(this, indice);
    }


    /**
     *Obtiene el nodo en un índice específico.
     * Asume que el índice ya fue validado.
     */
    private Nodo<T> obtenerNodo(int indice) {
        Nodo<T> actual;
        if (indice < cantidadDatos / 2) {
            actual = primero;
            for (int i = 0; i < indice; i++) {
                actual = actual.siguiente;
            }
        } else {
            actual = ultimo;
            for (int i = cantidadDatos - 1; i > indice; i--) {
                actual = actual.anterior;
            }
        }
        return actual;
    }
}
