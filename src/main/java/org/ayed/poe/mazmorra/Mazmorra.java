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
     */
    private Mazmorra() {
        this.mapa = new Matriz<>(20, 20);
        this.visitables = new Grafo<>();
        this.rand = new Random();
        this.entradas = new Casillero[2];
        this.salidas = new Casillero[2];
    }

    /**
     * Generador para el nivel inicial.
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
     * Generador para los siguientes niveles.
     * @param salidasAnteriores salidas de la mazmorra anterior.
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
     * Genera una cantidad aleatoria de monstruos (entre 1 y 3).
     * Los casilleros en los que se ubiquen los monstruos deben ser: transitables, no estar ocupados,
     * carecer de trampas o efectos elementales iniciales y encontrarse 
     * a una distancia de Manhattan mínima de 8 casilleros respecto de la posición inicial del jugador.
     * @param jugador referencia de la ubicacion para el cálculo.
     * @param listaMonstruos Colección a ubicar las instancias resultantes.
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
     * Diseña la estructura del mapa combinando celdas estáticas y dinámicas.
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
     * Vuelca la matriz de enteros de una plantilla dentro de las coordenadas de la matriz general.
     * Mapea los enteros del chunk a su representación física (0 para piso, 1 para pared). 
     * Si el valor de la plantilla es igual a 2, la celda tiene un efecto elemental.
     * @param filaInicio fila donde se ancla la esquina superior izquierda del bloque.
     * @param colInicio columna donde se ancla la esquina superior izquierda del bloque.
     * @param chunk matriz de enteros que contiene el mapa del bloque.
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
     * 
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
     * Conecta a un vertice con otro, y le pone una arista de 1 o de 4 dependiendo de si el casillero próximo
     * o en el que se está parado es elemental.
     * 
     * @param actual
     * @param proximo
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
     * Define la celda de piso transitable adyacente a la entrada del mapa para 
     * el ingreso del jugador al aparecer.
     * @return Casillero libre para posicionamiento.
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
     * Devuelve un efecto nocivo para imbuir los peligros de las salas.
     * @return Un EfectoElemental aleatorio.
     */
    private EfectoElemental obtenerEfectoElementalAleatorio() {
        EfectoElemental[] efectosPosibles = {EfectoElemental.ELECTRIFICADA, EfectoElemental.CONGELADA, EfectoElemental.INCENDIADA};
        return efectosPosibles[rand.nextInt(efectosPosibles.length)];
    }
    /**
     * Extrae un patrón matricial aleatorio.
     * @param plantillas Lista de matrices de enteros de chunks disponibles.
     * @return matriz de enteros.
     */
    private int[][] obtenerChunkAleatorio(Lista<int[][]> plantillas) {
        return plantillas.dato(rand.nextInt(plantillas.tamanio()));
    }
    /**
     * Sincroniza la entrada del nuevo mapa con la salida del mapa anterior. 
     * @param salidasAnteriores Arreglo de casilleros de la salida de escape del nivel anterior.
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
     * Elige una direccion aleatoria para fijar la salida del mapa actual.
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
     * Modifica casilleros específicos localizados en los bordes 
     * del mapa para transformarlos en una entrada o salida.
     * @param arregloDePuertas almacena los dos casilleros modificados.
     * @param direccion donde empotrar las puertas.
     * @param esEntrada si es true define portales de inicio, sino portales de escape.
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
    /**
     * Obtiene las celdas que componen las salidas.
     * @return Arreglo de tamaño 2 con los casilleros de escape.
     */
    public Casillero[] getSalidas() {
        return this.salidas;
    }

    public String toString() {
        return mapa.toString();
    }
    /**
     * Añade un casillero a la lista si la coordenada se encuentra en rango y el casillero instanciado no es nulo.
     * @param fila coordenada de fila evaluada.
     * @param col coordenada de columna evaluada.
     * @param lista colección donde agregar..
     */
    private void agregarCasilleroSiValido(int fila, int col, Lista<Casillero> lista) {
        Casillero c = obtenerCasillero(fila, col);
        if (c != null) lista.agregar(c);
    }
    /**
     * Calcula el listado de casilleros afectados por la acción ofensiva 
     * de un personaje basándose en su ubicación, dirección de mirada y tipo de arma portada.
     * @param origen casillero donde está parado el atacante.
     * @param direccion orientación del atacante que determina el eje de rotación del ataque.
     * @param tipoArma arma que define el patrón geométrico del impacto.
     * @return Una Lista conteniendo las casillas de colisión resultantes bajo el área de ataque.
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
    * Rota un vector de coordenadas relativas en función de la dirección. 
    * Permite codificar los patrones de ataque orientados siempre al Norte y traducirlos instantáneamente 
    * al Sur, Este u Oeste.
    * @param filaRel desplazamiento local de filas respecto al origen.
    * @param colRel desplazamiento local de columnas respecto al origen.
    * @param direccion del ataque que actúa como ángulo de rotación
    * @return Un arreglo de tamaño 2 conteniendo fila y columna transformados.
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
