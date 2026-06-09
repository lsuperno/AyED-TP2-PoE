package org.ayed.tda.diccionario;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.ExcepcionOperacionNoPermitida;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import org.ayed.tda.vector.VectorEstatico;

public class IteradorDiccionario<C, V> implements Iterador<Tupla<C, V>> {

	private Diccionario<C, V> diccionario;
    private VectorEstatico<Lista<Tupla<C, V>>> datos;
    private Tupla<C, V> actual;
    private int indiceVector;
    private int indiceLista;

    /**
     * Constructor del Iterador del Diccionario
     * @param diccionario Diccionario en el cual se iterará
     * @param datos Estructura con la que fue creada el diccionario el cual se iterará
     */
    public IteradorDiccionario(Diccionario<C, V> diccionario, VectorEstatico<Lista<Tupla<C, V>>> datos) 
    {
    	this.diccionario = diccionario;
        this.datos = datos;
        this.indiceVector = 0;
        this.indiceLista = 0;
        this.actual = null;
        this.buscarProximoValido();
    }

    /**
     * Se encarga de buscar al próximo valor válido entre la estructura de datos
     */
    private void buscarProximoValido() {
    	this.actual = null;
        while (this.actual == null && this.indiceVector < this.datos.tamanio()) 
        {
            Lista<Tupla<C, V>> listaActual = this.datos.obtener(this.indiceVector);
            
            if (listaActual != null && this.indiceLista <= listaActual.tamanio()) 
            {
                this.actual = listaActual.dato(this.indiceLista);
            }
            else
            {
            	this.indiceVector++;
            	this.indiceLista = 0;
            }
        }
    }

    @Override
    public Tupla<C, V> dato() {
        if (!this.haySiguiente()) {
            throw new ExcepcionNoHayDato("Se llegó al final del iterador.");
        }
        return this.actual;
    }

    @Override
    public boolean haySiguiente() {
        return this.actual != null;
    }

    @Override
    public void siguiente() {
        if (!this.haySiguiente()) {
            throw new ExcepcionNoHayDato("Se llegó al final del iterador.");
        }
        this.indiceLista++;
        this.buscarProximoValido();
    }

    @Override
    public boolean hayAnterior() {
        return false;
    }

    @Override
    public void anterior() {
        throw new ExcepcionOperacionNoPermitida("El iterador del diccionario no permite retroceder.");
    }

    @Override
    public void agregar(Tupla<C, V> dato) {
        throw new ExcepcionOperacionNoPermitida("Operación no permitida en iterador de diccionario.");
    }

    @Override
    public void modificarDato(Tupla<C, V> dato) {
        throw new ExcepcionOperacionNoPermitida("Operación no permitida en iterador de diccionario.");
    }

    @Override
    public Tupla<C, V> eliminar() 
    {
    	if (!this.haySiguiente()) 
    	{
            throw new ExcepcionNoHayDato("No hay dato para eliminar (el iterador está al final).");
        }

        Lista<Tupla<C, V>> listaActual = this.datos.obtener(this.indiceVector);
        Tupla<C, V> datoEliminado = listaActual.eliminar(this.indiceLista);
        this.buscarProximoValido();
        this.diccionario.decrementarCantidadDatos();
        
        return datoEliminado;
    }
}
