package org.ayed.poe;

import org.ayed.poe.pasivas.TipoAtributo;
import org.ayed.poe.pasivas.TipoModificador;

public class Pasiva {
	private int id;
	private String nombre;
	private TipoAtributo atributo;
	private TipoModificador tipoModificador;
	private float valor;
	private String descripcion;
	
	/**
     * Constructor.Inicializa una nueva habilidad pasiva con todos sus atributos definidos.
     *
     * @param id identificador único de la pasiva.
     * @param nombre nombre de la habilidad.
     * @param atributo estadística afectada del personaje.
     * @param tipoModificador la mecánica de alteración (Porcentaje/Suma).
     * @param valor Cantidad o factor de la modificacion.
     * @param descripcion descripcion del efecto.
     */
	public Pasiva(int id, String nombre, TipoAtributo atributo, TipoModificador tipoModificador, float valor, String descripcion)
	{
		this.id = id;
		this.nombre = nombre;
		this.atributo = atributo;
		this.tipoModificador = tipoModificador;
		this.valor = valor;
		this.descripcion = descripcion;
	}
	/**
     * Devuelve el identificador único de la pasiva.
     *
     * @return El ID numérico.
     */
	public int getId()
	{
		return id;
	}
	/**
     * Devuelve el nombre de la habilidad pasiva.
     *
     * @return String con el nombre.
     */
	public String getNombre() {
		return nombre;
	}
	/**
     * Obtiene el atributo del personaje que modifica la pasiva.
     *
     * @return El tipo de atributo asociado
     */
	public TipoAtributo getAtributo() {
		return atributo;
	}
	/**
     * Obtiene la operación aritmetica del modificador.
     *
     * @return El tipo de modificador
     */
	public TipoModificador getTipoModificador() {
		return tipoModificador;
	}
	/**
     * Recupera el valor numérico de la bonificación.
     *
     * @return Flotante que representa el valor del modificador.
     */
	public float getValor() {
		return valor;
	}
	/**
     * Obtiene la descripción de la pasiva.
     *
     * @return String con el detalle de la habilidad.
     */
	public String getDescripcion() {
		return descripcion;
	}
}
