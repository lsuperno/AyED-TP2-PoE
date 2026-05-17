package org.ayed.tda.lista;

public class Pila<T> {
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Pila.
     */
    public Pila() {
        ultimo = null;
        cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Pila.
     *
     * @param pila Pila a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la pila es nula.
     */
    public Pila(Pila<T> pila) {
        if (pila == null) {
            throw new ExcepcionLista("La pila no puede ser nula.");
        }
        this.cantidadDatos = pila.cantidadDatos;
        if (pila.ultimo != null) {
            this.ultimo = new Nodo<>(pila.ultimo.dato);
            Nodo<T> actualOriginal = pila.ultimo.siguiente;
            Nodo<T> actualNuevo = this.ultimo;
            //copio todos los nodos
            while (actualOriginal != null) {
                Nodo<T> nuevoNodo = new Nodo<>(actualOriginal.dato);
                actualNuevo.siguiente = nuevoNodo;
                actualNuevo = nuevoNodo;
                actualOriginal = actualOriginal.siguiente;
            }
        }
    }

    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato);
        nuevoNodo.siguiente = ultimo;
        ultimo = nuevoNodo;
        cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("No se puede eliminar en una pila vacia");
        }
        T datoEliminado = ultimo.dato;
        ultimo = ultimo.siguiente;
        cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T siguiente() {
        if (vacio()) {
            throw new ExcepcionLista("La pila esta vacia");
        }
        return ultimo.dato;
    }

    /**
     * Obtiene el tamaño de la pila.
     *
     * @return el tamaño de la pila.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la pila está vacía.
     *
     * @return true si la pila está vacía.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
    }
}
