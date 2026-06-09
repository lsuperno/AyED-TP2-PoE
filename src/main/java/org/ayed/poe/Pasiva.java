package org.ayed.poe;

public class Pasiva {
	private int id;
	private String nombre;
	private String atributo;
	private int valor;
	
	public Pasiva(int id, String nombre, String atributo, int valor)
	{
		this.id = id;
		this.nombre = nombre;
		this.atributo = atributo;
		this.valor = valor;
	}
	
	public int getId()
	{
		return id;
	}
}
