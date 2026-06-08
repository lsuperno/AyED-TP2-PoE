package org.ayed.poe.entidad;

import java.util.Scanner;
import org.ayed.poe.mazmorra.Mazmorra;

public class MovimientoJugador {
	
	/**
	 * Imprime el movimiento del personaje en la mazmorra en cada ciclo y de acuerdo a la direccion ingresada por teclado
	 * @param personaje el personaje elegido por el jugador.
	 * @param mazmorra mazmorra inicial donde se encuentra el personaje.
	 */
	public static void generarMovimiento(Personaje personaje, Mazmorra mazmorra) {
		Scanner scanner = new Scanner(System.in);
		Mazmorra mazmorraActual = mazmorra;
		boolean jugando = true;
		String linea;
		
		while (jugando) {
			System.out.println(mazmorraActual);
			System.out.print("Ingrese W,A,S o D para mover el personaje: ");
			linea = scanner.nextLine().trim();
			
			if (!linea.isEmpty()) {
				char tecla = Character.toLowerCase(linea.charAt(0));
				try {
					mazmorraActual = validarTecla(tecla, personaje, mazmorraActual);
				} catch (IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
		}
		scanner.close();
	}
	
	/**
	 * Valida la tecla para efectuar el movimiento del personaje en la mazmorra.
	 * @param tecla letra de la direccion ingresada.
	 * @param personaje personaje a mover.
	 * @param mazmorraActual mazmorra donde se encuentra el personaje actualmente
	 * @return la mazmorra actual o la siguiente si se llegó a la salida
	 */
	public static Mazmorra validarTecla(char tecla, Personaje personaje, Mazmorra mazmorraActual) {
		Mazmorra actual = mazmorraActual;
		if (tecla == 'w' || tecla == 'a' || tecla == 's' || tecla == 'd') {
			actual = obtenerMovimiento(tecla, personaje, mazmorraActual);
		} else {
			throw new IllegalArgumentException("Tecla invalida.");
		}
		return actual;
	}
	
	/**
	 * Obtiene el movimiento del personaje en la mazmorra en la direccion indicada y verifica si llego a la salida.
	 * @param tecla letra de la direccion ingresada
	 * @param personaje personaje a mover.
	 * @param mazmorraActual mazmorra donde se encuentra el personaje actualmente.
	 * @return la mazmorra actual o la siguiente si se llego a la salida.
	 */
	public static Mazmorra obtenerMovimiento(char tecla, Personaje personaje, Mazmorra mazmorraActual) {
		Mazmorra resultado = mazmorraActual;
		boolean seMovio = personaje.moverPersonaje(tecla, mazmorraActual);
		
		if (seMovio && personaje.getCasilleroActual().isEsSalida()) {
			resultado = Mazmorra.generarMazmorraSiguiente(mazmorraActual.getSalidas(), personaje);
			System.out.println("Siguiente nivel: ");
		} else if (!seMovio) {
			System.out.println("Movimiento inválido.");
		}
		return resultado;
	}
}
