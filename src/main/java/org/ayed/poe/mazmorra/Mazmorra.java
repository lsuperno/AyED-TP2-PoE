package org.ayed.poe.mazmorra;

import org.ayed.poe.ContextoDeAtaque;
import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Lista;

import java.util.Random;

public class Mazmorra implements ContextoDeAtaque {

    private final Matriz<Casillero> mapa;
    private Grafo<Casillero> visitables;
    private final Random rand;
    private final Casillero[] entradas;
    private final Casillero[] salidas;

    /**
     * Constructor de la mazmorra.
     * La mazmorra se genera con una matriz de 20x20 casilleros.
     */
    private Mazmorra() {
        this.mapa = new Matriz<>(20, 20);
        this.visitables = new Grafo<>();
        this.rand = new Random();
        this.entradas = new Casillero[2];
        this.salidas = new Casillero[2];
    }
    
    /**
     * Constructor de la mazmorra para el test
     * @param seed
     */
    private Mazmorra(long seed)
    {
    	this.mapa = new Matriz<>(20, 20);
    	this.visitables = new Grafo<>();
    	this.rand = new Random(seed);
    	this.entradas = new Casillero[2];
    	this.salidas = new Casillero[2];
    }

    /**
     * Generador para el nivel inicial. Con las puertas de entrada al sur y salida aleatoria.
     */
    public static Mazmorra generarMazmorraInicial() {
        Mazmorra nueva = new Mazmorra();
        nueva.generarNivel();
        nueva.asignarPuertas(nueva.entradas, Direccion.SUR, true);
        nueva.generarSalidaAleatoria();
        nueva.cargarVisitables();
        return nueva;
    }

    /**
     * Generador para la mazmorra de test
     * 
     * @param seed
     * @return
     */
    public static Mazmorra generarMazmorraTest(long seed) {
        Mazmorra nueva = new Mazmorra(seed);
        nueva.generarNivel();
        nueva.asignarPuertas(nueva.entradas, Direccion.SUR, true);
        nueva.generarSalidaAleatoria();
        nueva.cargarVisitables();
        return nueva;
    }
    
    /**
     * Generador para los siguientes niveles.
     * @param salidasAnteriores salidas de la mazmorra anterior (utilizadas para la generación de puertas de entrada)
     */
    public static Mazmorra generarMazmorraSiguiente(Casillero[] salidasAnteriores) {
        Mazmorra nueva = new Mazmorra();
        nueva.generarNivel();
        nueva.conectarConHabitacionAnterior(salidasAnteriores);
        nueva.generarSalidaAleatoria();
        nueva.cargarVisitables();
        return nueva;
    }

    /**
     * Coloca al jugador en su posición inicial y genera los monstruos del nivel.
     * @param jugador El personaje principal.
     * @param listaMonstruos La lista (vacía) que se llenará con los monstruos generados.
     */
    public void poblarConEntidades(Personaje jugador, Lista<Monstruo> listaMonstruos) {
        Casillero inicio = obtenerCasilleroInicio();
        jugador.moverseACasillero(inicio);
        generarMonstruos(jugador, listaMonstruos);
    }


    /**
     * Genera de 1 a 3 monstruos en posiciones seguras del mapa.
     * @param jugador jugador de la partida.
     * @param listaMonstruos lista de monstruos a llenar
     */
    private void generarMonstruos(Personaje jugador, Lista<Monstruo> listaMonstruos) {
        int cantidadMonstruos = rand.nextInt(3) + 1;
        int monstruosCreados = 0;
        int filaJugador = jugador.getCasilleroActual().getFila();
        int columnaJugador = jugador.getCasilleroActual().getColumna();


        while (monstruosCreados < cantidadMonstruos) {

            int filaRandom = rand.nextInt(18) + 1;
            int columnaRandom = rand.nextInt(18) + 1;
            Casillero candidato = mapa.elemento(filaRandom, columnaRandom);

            if (candidato.esCaminable() && !candidato.estaOcupado() && candidato.getEfecto() == EfectoElemental.NINGUNO) {
                int distancia = Math.abs(filaRandom - filaJugador) + Math.abs(columnaRandom - columnaJugador);
                if (distancia >= 8) {
                    Monstruo enemigo = Monstruo.generarMonstruoPorNivel(jugador.getNivel(), candidato);
                    listaMonstruos.agregar(enemigo);
                    monstruosCreados++;
                }
            }
        }
    }


    /**
     * Genera el nivel esqueleto de la mazmorra(sin puertas ni entidades).
     * Se hace utilizando las plantillas de mazmorra que se colocan de manera aleatoria
     * en los 4 cuadrantes del tablero.
     */
    private void generarNivel() {
        for (int i = 0; i < 20; i++) {
            mapa.asignar(0, i, new Casillero(0, i, TipoTerreno.PARED));
            mapa.asignar(19, i, new Casillero(19, i, TipoTerreno.PARED));
            if (i > 0 && i < 19) {
                mapa.asignar(i, 0, new Casillero(i, 0, TipoTerreno.PARED));
                mapa.asignar(i, 19, new Casillero(i, 19, TipoTerreno.PARED));
            }
        }
        for (int i = 1; i < 19; i++) {
            mapa.asignar(i, 9, new Casillero(i, 9, TipoTerreno.PISO));
            mapa.asignar(i, 10, new Casillero(i, 10, TipoTerreno.PISO));
            mapa.asignar(9, i, new Casillero(9, i, TipoTerreno.PISO));
            mapa.asignar(10, i, new Casillero(10, i, TipoTerreno.PISO));
        }
        Lista<int[][]> plantillas = PlantillasMazmorra.obtenerPlantillas();
        colocarChunk(1, 1, obtenerChunkAleatorio(plantillas));
        colocarChunk(1, 11, obtenerChunkAleatorio(plantillas));
        colocarChunk(11, 1, obtenerChunkAleatorio(plantillas));
        colocarChunk(11, 11, obtenerChunkAleatorio(plantillas));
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
                if (valorMatriz == 1) terreno = TipoTerreno.PARED;
                if (valorMatriz == 2) efecto = efectoRandom;
                mapa.asignar(filaInicio + i, colInicio + j, new Casillero(filaInicio + i, colInicio + j, terreno, efecto));
            }
        }
    }
    
    /**
     * Carga un grafo que contiene como vertices a aquellos casilleros que son caminables.
     */
    private void cargarVisitables()
    {
    	for(int i = 1; i < 19; i++)
    	{
    		for(int j = 1; j < 19; j++)
    		{
    			Casillero actual = this.obtenerCasillero(i, j);
    			if(actual.esCaminable())
    			{
    				this.visitables.agregarVertice(actual);
    			}
    		}
    	}
    	
    	for(int i = 1; i < 19; i++)
    	{
    		for(int j = 1; j < 19; j++)
    		{
    			Casillero actual = this.obtenerCasillero(i, j);
    			if(actual.esCaminable())
    			{
        			Casillero derecha = this.obtenerCasillero(i, j + 1);
        			Casillero abajo = this.obtenerCasillero(i + 1, j);
        			this.conectarCasillerosVisitables(actual, derecha);
    				this.conectarCasillerosVisitables(actual, abajo);
    			}
    		}
    	}
    }
    
    /**
     * Conecta a un vertice con otro, y le pone una arista de 1 o de 3 dependiendo de si el casillero próximo
     * o en el que se está parado es elemental.
     * 
     * @param actual casillero actual
     * @param proximo casillero proximo
     */
    private void conectarCasillerosVisitables(Casillero actual, Casillero proximo)
    {
    	if(proximo.esCaminable())
    	{
    		int pesoArista;
    		if(actual.getEfecto() == EfectoElemental.NINGUNO && proximo.getEfecto() == EfectoElemental.NINGUNO)
    		{
    			pesoArista = 1;
    		}
    		else
    		{
    			pesoArista = 3;
    		}
    		this.visitables.agregarArista(actual, proximo, pesoArista);
    	}
    }
    
    /**
     * Obtiene el grafo de casilleros caminables.
     * 
     * @return El grafo 'visitables'
     */
    public Grafo<Casillero> getVisitables()
    {
    	return visitables;
    }


    /**
     * Calcula la posición inicial del jugador, un paso hacia adentro desde la puerta de entrada
     * @return casillero inicial del jugador.
     */
    private Casillero obtenerCasilleroInicio() {
        Casillero entrada = this.entradas[0];
        int fila = entrada.getFila();
        int columna = entrada.getColumna();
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
        EfectoElemental[] efectosPosibles = {EfectoElemental.ELECTRIFICADA, EfectoElemental.CONGELADA, EfectoElemental.INCENDIADA};
        return efectosPosibles[rand.nextInt(efectosPosibles.length)];
    }


    /**
     * Devuelve una plantilla aleatoria para un chunk
     * @param plantillas Lista de plantillas
     * @return mapa del chunk
     */
    private int[][] obtenerChunkAleatorio(Lista<int[][]> plantillas) {
        return plantillas.dato(rand.nextInt(plantillas.tamanio()));
    }


    /**
     * Crea la entrada de la mazmorra del lado opuesto a la salida anterior para que parezcan conectadas
     * @param salidasAnteriores casilleros de las salidas anteriores
     */
    private void conectarConHabitacionAnterior(Casillero[] salidasAnteriores) {
        Direccion direccionAnterior = obtenerDireccion(salidasAnteriores[0]);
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
        do {
            direccionSalida = Direccion.values()[rand.nextInt(Direccion.values().length)];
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
        } else{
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

    public String toString() {
        return mapa.toString();
    }


    /**
     * Agrega el casillero a la lista si es valido.
     * @param fila fila del casillero
     * @param col col
     * @param lista lista a agregar el casillero
     */
    private void agregarCasilleroSiValido(int fila, int col, Lista<Casillero> lista) {
        Casillero c = obtenerCasillero(fila, col);
        if (c != null) lista.agregar(c);
    }


    /**
     * Obtiene la lista de casilleros que serían afectados por un ataque.
     * @param origen    El casillero desde donde se origina el ataque.
     * @param direccion La dirección del ataque.
     * @param tipoArma  El tipo de arma que define el patrón de ataque.
     * @return La lista de casilleros afectados por el ataque.
     */
    @Override
    public Lista<Casillero> obtenerCasillerosAfectados(Casillero origen, Direccion direccion, TipoArma tipoArma) {
        Lista<Casillero> afectados = new Lista<>();
        if (origen == null) return afectados;
        int filaOrigen = origen.getFila();
        int colOrigen = origen.getColumna();
        switch (tipoArma) {
            case ESPADA_LARGA:
                for (int i = 1; i <= 3; i++) {
                    int ancho = 5 - 2 * (i - 1);
                    int mitadAncho = (ancho - 1) / 2;
                    for (int j = -mitadAncho; j <= mitadAncho; j++) {
                        int[] coords = rotarCoordenadas(i, j, direccion);
                        agregarCasilleroSiValido(filaOrigen + coords[0], colOrigen + coords[1], afectados);
                    }
                }
                break;
            case MAZA:
                int[] centroMaza = rotarCoordenadas(1, 0, direccion);
                int filaCentro = filaOrigen + centroMaza[0];
                int colCentro = colOrigen + centroMaza[1];
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        agregarCasilleroSiValido(filaCentro + i, colCentro + j, afectados);
                    }
                }
                break;
            case ARCO:
                for (int i = 1; i <= 5; i++) {
                    int[] coords = rotarCoordenadas(i, 0, direccion);
                    Casillero c = obtenerCasillero(filaOrigen + coords[0], colOrigen + coords[1]);
                    if (c != null && c.esCaminable()) {
                        afectados.agregar(c);
                    } else {
                        break;
                    }
                }
                break;
            case VARITA:
                int[] centroX = rotarCoordenadas(2, 0, direccion);
                int filaCentroX = filaOrigen + centroX[0];
                int colCentroX = colOrigen + centroX[1];
                for (int i = -2; i <= 2; i++) {
                    agregarCasilleroSiValido(filaCentroX + i, colCentroX + i, afectados);
                    if (i != 0) {
                        agregarCasilleroSiValido(filaCentroX + i, colCentroX - i, afectados);
                    }
                }
                break;
        }
        return afectados;
    }


    /**
     * Rota las coordendas recibidas en función a la direccion recibida.
     * @param filaRel posición de la fila
     * @param colRel posición de la columna
     * @param direccion dirección a la que se debe rotar
     * @return las coordenadas rotadas
     */
    private int[] rotarCoordenadas(int filaRel, int colRel, Direccion direccion) {
        return switch (direccion) {
            case NORTE -> new int[]{-filaRel, colRel};
            case SUR -> new int[]{filaRel, colRel};
            case ESTE -> new int[]{colRel, filaRel};
            case OESTE -> new int[]{-colRel, -filaRel};
        };
    }
}
