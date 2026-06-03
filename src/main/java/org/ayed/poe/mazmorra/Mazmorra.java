package org.ayed.poe.mazmorra;

import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.lista.Lista;
import java.util.Random;

public class Mazmorra {

    private final Matriz<Casillero> mapa;
    private Casillero entrada;
    private Casillero salida;
    private final Random rand;
    private final Casillero[] entradas;
    private final Casillero[] salidas;
    //private final Lista<Monstruo> monstruosVivos; despues se va a usar para tema de turnos

    public Mazmorra() {
        this.mapa = new Matriz<>(20, 20);
        this.rand = new Random();
        this.entradas = new Casillero[2];
        this.salidas = new Casillero[2];
        generarNivel();
    }

    private void generarNivel() {
// 1. Dibujar bordes (Paredes)
        for (int i = 0; i < 20; i++) {
            // Bordes horizontales (Arriba y Abajo)
            mapa.asignar(0, i, new Casillero(0, i, TipoTerreno.PARED));
            mapa.asignar(19, i, new Casillero(19, i, TipoTerreno.PARED));
            // Bordes verticales (Izquierda y Derecha), evitando pisar las esquinas que ya dibujamos
            if (i > 0 && i < 19) {
                mapa.asignar(i, 0, new Casillero(i, 0, TipoTerreno.PARED));
                mapa.asignar(i, 19, new Casillero(i, 19, TipoTerreno.PARED));
            }
        }
        // 2. Dibujar la cruz central (Piso)
        for (int i = 1; i < 19; i++) {
            // Pasillo vertical (columnas 9 y 10)
            mapa.asignar(i, 9, new Casillero(i, 9, TipoTerreno.PISO));
            mapa.asignar(i, 10, new Casillero(i, 10, TipoTerreno.PISO));
            mapa.asignar(9, i, new Casillero(9, i, TipoTerreno.PISO));
            mapa.asignar(10, i, new Casillero(10, i, TipoTerreno.PISO));
        }
        Lista<int[][]> plantillas = obtenerPlantillas();
        colocarChunk(1, 1, obtenerChunkAleatorio(plantillas));   // Arriba - Izquierda
        colocarChunk(1, 11, obtenerChunkAleatorio(plantillas));  // Arriba - Derecha
        colocarChunk(11, 1, obtenerChunkAleatorio(plantillas));  // Abajo - Izquierda
        colocarChunk(11, 11, obtenerChunkAleatorio(plantillas)); // Abajo - Derecha

        this.entradas[0] = mapa.elemento(18, 9);
        this.entradas[0].setEsEntrada(true);

        this.entradas[1] = mapa.elemento(18, 10);
        this.entradas[1].setEsEntrada(true);

        // 4. Asignar las dos Salidas (Fila 18, columnas 9 y 10)
        this.salidas[0] = mapa.elemento(1, 9);
        this.salidas[0].setEsSalida(true);

        this.salidas[1] = mapa.elemento(1, 10);
        this.salidas[1].setEsSalida(true);
    }


    /**
     * Coloca un chunk en la mazmorra en la posición indicada
     * @param filaInicio inicio de fila
     * @param colInicio inicio de columna
     * @param chunk chunk a colocar
     */
    private void colocarChunk(int filaInicio, int colInicio, int[][] chunk) {
        EfectoElemental efectoRandom = obtenerEfectoElementalAleatorio();
        for (int i = 0; i < chunk.length; i++) {
            for (int j = 0; j < chunk[0].length; j++) {
                int valorMatriz = chunk[i][j];
                TipoTerreno terreno = TipoTerreno.PISO;
                EfectoElemental efecto = EfectoElemental.NINGUNO;
                if (valorMatriz == 1) {
                    terreno = TipoTerreno.PARED;
                }
                if (valorMatriz == 2) {
                    efecto = efectoRandom;
                }
                mapa.asignar(filaInicio + i, colInicio + j,
                        new Casillero(filaInicio + i, colInicio + j, terreno, efecto)
                );
            }
        }
    }


    /**
     * Devuelve un efecto elemental aleatorio.
     * @return efecto elemental aleatorio.
     */
    private EfectoElemental obtenerEfectoElementalAleatorio() {
        EfectoElemental[] efectosPosibles = {
                EfectoElemental.ELECTRIFICADA,
                EfectoElemental.CONGELADA,
                EfectoElemental.INCENDIADA
        };
        return efectosPosibles[rand.nextInt(efectosPosibles.length)];
    }


    /**
     * Devuelve una plantilla aleatoria para un chunk
     * @param plantillas Lista de plantillas
     * @return mapa del chunk
     */
    private int[][] obtenerChunkAleatorio(Lista<int[][]> plantillas) {
        int indice = rand.nextInt(plantillas.tamanio());
        return plantillas.dato(indice);
    }


    /**
     * Lista de posibles plantillas para el nivel.
     * 0 significa piso, 1 significa pared y 2 significa elemental.
     *
     * @return Lista de posibles plantillas.
     */
    private Lista<int[][]> obtenerPlantillas() {
        Lista<int[][]> plantillas = new Lista<>();

        int[][] chunk1 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 1, 1, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 2, 2, 2, 2, 0, 0},
                {0, 0, 2, 2, 2, 2, 0, 0},
                {0, 0, 1, 1, 1, 1, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk1);
        int[][] chunk2 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 1, 2, 2, 0, 0, 0},
                {0, 0, 1, 2, 2, 0, 0, 0},
                {0, 0, 1, 2, 2, 0, 0, 0},
                {0, 0, 1, 2, 2, 0, 1, 0},
                {0, 0, 1, 2, 2, 0, 1, 0},
                {0, 0, 1, 2, 2, 0, 1, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk2);
        int[][] chunk3 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 1, 1, 1, 1, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 2, 1, 0},
                {0, 0, 0, 0, 0, 2, 1, 0},
                {0, 2, 2, 0, 0, 2, 1, 0},
                {0, 2, 2, 0, 0, 2, 1, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk3);
        int[][] chunk4 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 2, 1, 1, 1, 1, 0, 0},
                {0, 2, 1, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 2, 1, 0, 0, 0, 0, 0},
                {0, 2, 1, 1, 1, 1, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk4);
        int[][] chunk5 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 1, 1, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 2, 2, 0},
                {0, 1, 1, 0, 0, 2, 2, 0},
                {0, 1, 1, 0, 0, 2, 2, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk5);
        int[][] chunk6 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 1, 1, 1, 1, 0, 0},
                {0, 1, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 2, 2, 2, 2, 2, 2, 0},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk6);
        int[][] chunk7 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 1, 1, 0},
                {0, 0, 0, 0, 0, 1, 1, 0},
                {0, 2, 2, 0, 0, 2, 2, 0},
                {0, 2, 2, 0, 0, 2, 2, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk7);
        int[][] chunk8 = {
                {1, 1, 0, 0, 0, 1, 1, 0},
                {1, 1, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 2, 2, 0, 0, 0, 0},
                {0, 0, 2, 2, 0, 1, 1, 0},
                {0, 1, 2, 2, 0, 1, 1, 0},
                {0, 1, 2, 2, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk8);
        int[][] chunk9 = {
                {2, 2, 0, 0, 0, 0, 2, 2},
                {0, 0, 0, 1, 1, 0, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {0, 0, 0, 1, 1, 0, 0, 0},
                {0, 0, 0, 1, 1, 0, 0, 0},
                {2, 2, 0, 0, 0, 0, 2, 2}
        };
        plantillas.agregar(chunk9);
        int[][] chunk10 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 2, 2, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 1, 1, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 2, 2, 0, 0, 1, 1, 0},
                {0, 2, 2, 0, 0, 1, 1, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk10);
        int[][] chunk11 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 1, 0, 0, 1, 2, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk11);
        int[][] chunk12 = {
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 1, 0, 0, 0, 0, 0},
                {0, 0, 1, 0, 0, 0, 0, 0},
                {0, 1, 1, 1, 1, 1, 1, 0},
                {0, 0, 1, 2, 0, 0, 0, 0},
                {0, 0, 1, 2, 0, 0, 0, 0},
                {0, 0, 1, 2, 0, 1, 1, 0},
                {0, 0, 0, 0, 0, 0, 0, 0}
        };
        plantillas.agregar(chunk12);
        return plantillas;
    }

    public String toString() {
        return mapa.toString();
    }
}