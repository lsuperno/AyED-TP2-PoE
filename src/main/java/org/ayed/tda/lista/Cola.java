package org.ayed.tda.lista;

public class Cola<T> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Cola.
     */
    public Cola() {
        primero = null;
        ultimo = null;
        cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Cola.
     *
     * @param cola Cola a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la cola es nula.
     */
    public Cola(Cola<T> cola) {
        if (cola == null) {
            throw new ExcepcionLista("La cola a copiar no puede ser nula.");
        }
        if (cola.vacio()) {
            this.primero = null;
            this.ultimo = null;
            this.cantidadDatos = 0;
            return;
        }
        this.primero = new Nodo<>(cola.primero.dato);
        this.ultimo = this.primero;
        this.cantidadDatos = 1;
        Nodo<T> actualOriginal = cola.primero.siguiente;
        while (actualOriginal != null) {
            Nodo<T> nuevoNodo = new Nodo<>(actualOriginal.dato);
            this.ultimo.siguiente = nuevoNodo;
            this.ultimo = nuevoNodo;
            this.cantidadDatos++;
            actualOriginal = actualOriginal.siguiente;
        }
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
         Nodo<T> nuevoNodo = new Nodo<>(dato);
         if (vacio()) {
             primero = nuevoNodo;
             ultimo = nuevoNodo;
         } else {
             ultimo.siguiente = nuevoNodo;
             ultimo = nuevoNodo;
         }
         cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("La cola esta vacia");
        }
        T datoEliminado = primero.dato;
        primero = primero.siguiente;
        if (primero == null) {
            ultimo = null;
        }
        cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
        if (vacio()) {
            throw new ExcepcionLista("La cola esta vacia");
        }
        return primero.dato;
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
    }
}
