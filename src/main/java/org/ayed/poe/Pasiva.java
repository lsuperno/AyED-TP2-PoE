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
	
	public Pasiva(int id, String nombre, TipoAtributo atributo, TipoModificador tipoModificador, float valor, String descripcion)
	{
		this.id = id;
		this.nombre = nombre;
		this.atributo = atributo;
		this.tipoModificador = tipoModificador;
		this.valor = valor;
		this.descripcion = descripcion;
	}
	
	public int getId()
	{
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public TipoAtributo getAtributo() {
		return atributo;
	}

	public TipoModificador getTipoModificador() {
		return tipoModificador;
	}

	public float getValor() {
		return valor;
	}

	public String getDescripcion() {
		return descripcion;
	}
}
