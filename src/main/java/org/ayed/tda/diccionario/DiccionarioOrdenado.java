package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import org.ayed.tda.lista.Cola;

/**
 * Diccionario asociativo (clave, valor) que mantiene
 * el orden de los datos en base a su clave y al
 * comparador utilizado. Está implementado con un
 * árbol binario de búsqueda no balanceado.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe ser comparable.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class DiccionarioOrdenado<C, V> {
    private Nodo<C, V> raiz;
    private Comparador<C> comparador;
    private int cantidadDatos;

    /**
     * Constructor.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionDiccionario si el comparador es nulo.
     */
    public DiccionarioOrdenado(Comparador<C> comparador) {
        if (comparador == null) {
            throw new ExcepcionDiccionario("El comparador no puede ser nulo.");
        }
        this.comparador = comparador;
        this.raiz = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de DiccionarioOrdenado.
     * <p>
     * TIP: Implementar un método que clone un subárbol.
     *
     * @param diccionarioOrdenado Diccionario a copiar.
     *                            No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public DiccionarioOrdenado(DiccionarioOrdenado<C, V> diccionarioOrdenado) {
        if (diccionarioOrdenado == null) {
            throw new ExcepcionDiccionario("El diccionario no puede ser nulo.");
        }
        this.comparador = diccionarioOrdenado.comparador;
        this.cantidadDatos = diccionarioOrdenado.cantidadDatos;
        this.raiz = clonarSubarbol(diccionarioOrdenado.raiz, null);
    }

    /**
     * Clona un subárbol de forma recursiva a partir de un nodo origen, copiando también
     * todos sus hijos.
     *
     * @param nodoActual El nodo raíz del subárbol que se quiere clonar
     * @param nodoPadre  El nodo que será asignado como padre del primer nodo
     * @return El nuevo nodo raíz del subárbol clonado con sus conexiones.
     */
    private Nodo<C, V> clonarSubarbol(Nodo<C, V> nodoActual, Nodo<C, V> nodoPadre) {
        if (nodoActual == null) {
            return null;
        }
        Nodo<C, V> nuevo = new Nodo<>(nodoActual.clave, nodoActual.valor, nodoPadre);
        nuevo.hijoIzquierdo = clonarSubarbol(nodoActual.hijoIzquierdo, nuevo);
        nuevo.hijoDerecho = clonarSubarbol(nodoActual.hijoDerecho, nuevo);
        return nuevo;
    }

    /**
     * Obtiene el sucesor inmediato del nodo.
     *
     * @param nodo Nodo inicial.
     * @return el sucesor inmediato.
     */
    private Nodo<C, V> obtenerSucesorInmediato(Nodo<C, V> nodo) {
        return obtenerNodoSucesor(nodo.hijoDerecho);
    }

    /**
     * Funcion recursiva que obtiene el nodo sucesor del nodo recibido.
     * Pre: nodo!= null
     *
     * @param nodo Nodo inicial.
     * @return el nodo sucesor.
     */
    private Nodo<C, V> obtenerNodoSucesor(Nodo<C, V> nodo) {
        if (nodo.hijoIzquierdo == null) {
            return nodo;
        }
        return obtenerNodoSucesor(nodo.hijoIzquierdo);
    }

    /**
     * Agrega un mapeo {clave, valor} al diccionario.
     * Si ya existía la clave en el diccionario, reemplaza
     * el valor anterior y lo devuelve.
     *
     * @param clave Clave a agregar.
     * @param valor Valor a agregar.
     * @return el valor anterior. Si no había un valor
     * anterior, devuelve null.
     */
    public V agregar(C clave, V valor) {
        if (this.raiz == null) {
            this.raiz = new Nodo<>(clave, valor);
            this.cantidadDatos++;
            return null;
        }
        return insertarOActualizar(this.raiz, clave, valor);
    }

    /**
     * Inserta o actualiza un mapeo {clave, valor} en el diccionario.
     * Pre: el arbol debe tener un nodo raiz
     *
     * @param nodo nodo raiz del arbol
     * @param clave clave del nodo a insertar
     * @param valor valor del nodo a insertar
     * @return el valor anterior asociado a la clave o null si es nuevo.
     */
    private V insertarOActualizar(Nodo<C, V> nodo, C clave, V valor) {
        int comparacion = this.comparador.comparar(clave, nodo.clave);

        if (comparacion == 0) {
            V valorViejo = nodo.valor;
            nodo.valor = valor;
            return valorViejo;
        }

        if (comparacion < 0) {
            if (nodo.hijoIzquierdo == null) {
                nodo.hijoIzquierdo = new Nodo<>(clave, valor, nodo);
                this.cantidadDatos++;
                return null;
            }
            return insertarOActualizar(nodo.hijoIzquierdo, clave, valor);
        }
        //comparacion > 0
        if (nodo.hijoDerecho == null) {
            nodo.hijoDerecho = new Nodo<>(clave, valor, nodo);
            this.cantidadDatos++;
            return null;
        }
        return insertarOActualizar(nodo.hijoDerecho, clave, valor);
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * <p>
     * NOTA: Para eliminar nodos interiores, se utiliza
     * el sucesor inmediato.
     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
        Nodo<C, V> nodoAEliminar = buscarNodo(this.raiz, clave);
        if (nodoAEliminar == null) {
            return null;
        }
        V valorEliminado = nodoAEliminar.valor;
        eliminarNodo(nodoAEliminar);
        this.cantidadDatos--;
        return valorEliminado;
    }

    /**
     * Función recursiva que busca un nodo en el árbol a partir de una clave.
     *
     * @param actual nodo actual del arbol
     * @param clave clave a buscar
     * @return el nodo encontrado o null si no existe
     */
    private Nodo<C, V> buscarNodo(Nodo<C, V> actual, C clave) {
        if (actual == null) {
            return null;
        }
        int comparacion = this.comparador.comparar(clave, actual.clave);
        if (comparacion == 0) {
            return actual;
        } else if (comparacion < 0) {
            return buscarNodo(actual.hijoIzquierdo, clave);
        } else {
            return buscarNodo(actual.hijoDerecho, clave);
        }
    }

    /**
     * Elimina el nodo recibido del arbol
     *
     * @param nodo nodo a eliminar
     */
    private void eliminarNodo(Nodo<C, V> nodo) {
        // si el nodo tiene dos hijos, se reemplaza por el sucesor inmediato
        if (nodo.hijoIzquierdo != null && nodo.hijoDerecho != null) {
            Nodo<C, V> sucesor = obtenerSucesorInmediato(nodo);
            nodo.clave = sucesor.clave;
            nodo.valor = sucesor.valor;
            eliminarNodo(sucesor);
        }
        else if (nodo.hijoIzquierdo != null) {
            reemplazarNodoEnPadre(nodo, nodo.hijoIzquierdo);
        }
        else {
            reemplazarNodoEnPadre(nodo, nodo.hijoDerecho);
        }
    }

    /**
     * Modifica las conexiones dentro del arbol, eliminando el nodoAEliminar y reemplazarlo por el nodoNuevo.
     *
     * @param nodoAEliminar nodo que se quiere eliminar
     * @param nodoNuevo nodo que se quiere reemplazar por el nodoAEliminar
     */
    private void reemplazarNodoEnPadre(Nodo<C, V> nodoAEliminar, Nodo<C, V> nodoNuevo) {
        if (nodoAEliminar.padre == null) {
            //el nodo a eliminar es el nodo raiz
            this.raiz = nodoNuevo;
        } else if (nodoAEliminar == nodoAEliminar.padre.hijoIzquierdo) {
            //el nodo a eliminar es el hijo izquierdo de su padre
            nodoAEliminar.padre.hijoIzquierdo = nodoNuevo;
        } else {
            //el nodo a eliminar es el hijo derecho de su padre
            nodoAEliminar.padre.hijoDerecho = nodoNuevo;
        }
        // actualiza el padre del nodo nuevo
        if (nodoNuevo != null) {
            nodoNuevo.padre = nodoAEliminar.padre;
        }
    }

    /**
     * Obtiene un mapeo {clave, valor} del diccionario,
     * si existe.
     *
     * @param clave Clave a buscar.
     * @return el valor buscado. Si no existe, devuelve
     * null.
     */
    public V obtenerValor(C clave) {
        Nodo<C, V> nodoABuscar = buscarNodo(this.raiz, clave);
        if (nodoABuscar == null) {
            return null;
        }
        return nodoABuscar.valor;
    }

    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> inorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        inorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    /**
     * Función recursiva auxiliar para el recorrido inorder.
     *
     * @param actual El nodo actual que se está visitando.
     * @param lista La lista donde se guardan las tuplas.
     */
    private void inorderRecursivo(Nodo<C, V> actual, Lista<Tupla<C, V>> lista) {
        if (actual == null) {
            return;
        }
        inorderRecursivo(actual.hijoIzquierdo, lista);
        lista.agregar(new Tupla<>(actual.clave, actual.valor));
        inorderRecursivo(actual.hijoDerecho, lista);
    }

    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> preorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        preorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    /**
     * Función recursiva auxiliar para el recorrido preorder.
     *
     * @param actual El nodo actual que se está visitando.
     * @param lista La lista donde se guardan las tuplas.
     */
    private void preorderRecursivo(Nodo<C, V> actual, Lista<Tupla<C, V>> lista) {
        if (actual == null) {
            return;
        }
        lista.agregar(new Tupla<>(actual.clave, actual.valor));
        preorderRecursivo(actual.hijoIzquierdo, lista);
        preorderRecursivo(actual.hijoDerecho, lista);
    }

    /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        postorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    /**
     * Función recursiva auxiliar para el recorrido postorder.
     *
     * @param actual El nodo actual que se está visitando.
     * @param lista La lista donde se guardan las tuplas.
     */
    private void postorderRecursivo(Nodo<C, V> actual, Lista<Tupla<C, V>> lista) {
        if (actual == null) {
            return;
        }
        postorderRecursivo(actual.hijoIzquierdo, lista);
        postorderRecursivo(actual.hijoDerecho, lista);
        lista.agregar(new Tupla<>(actual.clave, actual.valor));
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        if (this.raiz == null) {
            return recorrido;
        }
        Cola<Nodo<C, V>> cola = new Cola<>();
        cola.agregar(this.raiz);
        while (!cola.vacio()) {
            Nodo<C, V> actual = cola.eliminar();
            recorrido.agregar(new Tupla<>(actual.clave, actual.valor));
            if (actual.hijoIzquierdo != null) {
                cola.agregar(actual.hijoIzquierdo);
            }
            if (actual.hijoDerecho != null) {
                cola.agregar(actual.hijoDerecho);
            }
        }
        return recorrido;
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
}
