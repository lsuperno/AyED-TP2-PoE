package org.ayed.poe.mazmorra;

import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;
import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.lista.Lista;
import java.util.Random;

public class Mazmorra {

    private final Matriz<Casillero> mapa;
    private final Random rand;
    private final Casillero[] entradas;
    private final Casillero[] salidas;
    private Personaje jugador;
    private final Lista<Monstruo> monstruosVivos;

    public Mazmorra(Personaje jugador) {
        this(null, jugador);
    }


    /**
     * Constructor de la mazmorra.
     * La mazmorra se genera con una matriz de 20x20 casilleros.
     * @param salidasAnteriores casilleros de las salidas anteriores, si es null, la mazmorra se genera desde el sur.
     *                          Se usa para generar la entrada de la mazmorra del lado opuesto a la salida anterior
     */
    public Mazmorra(Casillero[] salidasAnteriores, Personaje jugador) {
        this.mapa = new Matriz<>(20, 20);
        this.rand = new Random();
        this.entradas = new Casillero[2];
        this.salidas = new Casillero[2];
        this.monstruosVivos = new Lista<>();
        generarNivel();
        if (salidasAnteriores == null) {
            asignarPuertas(this.entradas, Direccion.SUR, true);
        } else {
            conectarConHabitacionAnterior(salidasAnteriores);
        }
        generarSalidaAleatoria();
        generarEntidades(jugador);
    }


    /**
     * Genera el nivel de la mazmorra.
     */
    private void generarNivel() {
        // Se crean los bordes(paredes)
        for (int i = 0; i < 20; i++) {
            mapa.asignar(0, i, new Casillero(0, i, TipoTerreno.PARED));
            mapa.asignar(19, i, new Casillero(19, i, TipoTerreno.PARED));
            if (i > 0 && i < 19) {
                mapa.asignar(i, 0, new Casillero(i, 0, TipoTerreno.PARED));
                mapa.asignar(i, 19, new Casillero(i, 19, TipoTerreno.PARED));
            }
        }
        // Se arma la cruz central(piso)
        for (int i = 1; i < 19; i++) {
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
     * Genera de 1 a 3 monstruos en posiciones seguras del mapa.
     */
    private void generarMonstruos() {
        int cantidadMonstruos = rand.nextInt(3) + 1;
        int monstruosCreados = 0;
        int filaJugador = this.jugador.getCasilleroActual().getFila();
        int columnaJugador = this.jugador.getCasilleroActual().getColumna();

        while (monstruosCreados < cantidadMonstruos) {
            int filaRandom = rand.nextInt(18) + 1;
            int columnaRandom = rand.nextInt(18) + 1;
            Casillero candidato = mapa.elemento(filaRandom, columnaRandom);

            if (candidato.esCaminable() && !candidato.estaOcupado() && candidato.getEfecto() == EfectoElemental.NINGUNO) {
                // nos fijamos que la distancia al jugador sea mayor que 8 para que no estén pegados
                int distancia = Math.abs(filaRandom - filaJugador) + Math.abs(columnaRandom - columnaJugador);
                if (distancia >= 8) {
                    Monstruo enemigo = Monstruo.generarMonstruoPorNivel(this.jugador.getNivel(), candidato);
                    this.monstruosVivos.agregar(enemigo);
                    monstruosCreados++;
                }
            }
        }
    }

    /**
     * Prepara las entidades ubicando al jugador y generando los enemigos.
     * @param jugador El personaje principal.
     */
    private void generarEntidades(Personaje jugador) {
        this.jugador = jugador;
        Casillero inicio = obtenerCasilleroInicio();
        jugador.moverseACasillero(inicio);
        generarMonstruos();
    }

    /**
     * Calcula la posición inicial del jugador, un paso hacia adentro desde la puerta de entrada
     * @return casillero inicial del jugador.
     */
    private Casillero obtenerCasilleroInicio() {
        Casillero entrada = this.entradas[0];
        int fila = entrada.getFila();
        int columna = entrada.getColumna();
        // vamos una casilla adelante
        Direccion direccion = obtenerDireccion(entrada);
        switch (direccion) {
            case SUR ->   fila--;
            case NORTE -> fila++;
            case ESTE ->  columna--;
            case OESTE -> columna++;
        }
        return mapa.elemento(fila, columna);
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
     * Crea la entrada de la mazmorra del lado opuesto a la salida anterior para que parezcan conectadas
     * @param salidasAnteriores casilleros de las salidas anteriores
     */
    private void conectarConHabitacionAnterior(Casillero[] salidasAnteriores) {
        // Vemos de qué lado es la salida anterior
        Direccion direccionAnterior = obtenerDireccion(salidasAnteriores[0]);
        // Entramos por el lado opuesto
        switch (direccionAnterior) {
            case SUR ->   asignarPuertas(this.entradas, Direccion.NORTE, true);
            case NORTE -> asignarPuertas(this.entradas, Direccion.SUR, true);
            case ESTE ->  asignarPuertas(this.entradas, Direccion.OESTE, true);
            case OESTE -> asignarPuertas(this.entradas, Direccion.ESTE, true);
        }
    }


    /**
     * Genera las salidas de la mazmorra de forma aleatoria en una posición segura
     */
    private void generarSalidaAleatoria() {
        Direccion direccionSalida;
        Direccion direccionEntrada = obtenerDireccion(this.entradas[0]);
        Direccion[] todasLasDirecciones = Direccion.values();
        do {
            direccionSalida = todasLasDirecciones[rand.nextInt(todasLasDirecciones.length)];
        } while (direccionSalida == direccionEntrada);
        asignarPuertas(this.salidas, direccionSalida, false);
    }


    /**
     * Asigna el rol de puertas de salida o entrada en la mazmorra.
     *
     * @param arregloDePuertas arreglo de casilleros a asignar tipo (el atributo de entradas o salidas)
     * @param direccion dirreccion de la puerta
     * @param esEntrada true si es una entrada, false si es una salida
     */
    private void asignarPuertas(Casillero[] arregloDePuertas, Direccion direccion, boolean esEntrada) {
        switch (direccion) {
            case NORTE -> { arregloDePuertas[0] = mapa.elemento(1, 9); arregloDePuertas[1] = mapa.elemento(1, 10); }
            case SUR ->   { arregloDePuertas[0] = mapa.elemento(18, 9); arregloDePuertas[1] = mapa.elemento(18, 10); }
            case ESTE ->  { arregloDePuertas[0] = mapa.elemento(9, 18); arregloDePuertas[1] = mapa.elemento(10, 18); }
            case OESTE -> { arregloDePuertas[0] = mapa.elemento(9, 1); arregloDePuertas[1] = mapa.elemento(10, 1); }
        }
        if (esEntrada) {
            arregloDePuertas[0].setEsEntrada(true);
            arregloDePuertas[1].setEsEntrada(true);
        } else {
            arregloDePuertas[0].setEsSalida(true);
            arregloDePuertas[1].setEsSalida(true);
        }
    }


    /**
     * Obtiene la direccion del casillero que recibe, es decir su posición relativa al tablero(para las salidas)
     *
     * @param casillero casillero a evaluar
     * @return dirección del casillero
     */
    private Direccion obtenerDireccion(Casillero casillero) {
        if (casillero == null) return null;
        if (casillero.getFila() == 1) return Direccion.NORTE;
        if (casillero.getFila() == 18) return Direccion.SUR;
        if (casillero.getColumna() == 18) return Direccion.ESTE;
        return Direccion.OESTE;
    }


    /**
     * Devuelve el casillero en la coordenada recibida.
     * @return el casillero si esta en rango null si no
     */
    public Casillero obtenerCasillero(int fila, int columna) {
        if (fila >= 0 && fila < 20 && columna >= 0 && columna < 20) {
            return this.mapa.elemento(fila, columna);
        }
        return null;
    }


    public Casillero[] getSalidas() {
        return this.salidas;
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