package org.ayed.poe.juego;

import org.ayed.poe.InventarioLlenoException;
import org.ayed.poe.Item;
import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.escondite.Escondite;
import org.ayed.poe.gestorPartida.GestorPartida;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

import java.util.Random;

/**
 * Clase principal que orquesta el juego, gestionando la mazmorra, el personaje y los monstruos.
 * Esta clase contiene la lógica pura del juego y no depende de ninguna interfaz de usuario.
 */
public class Juego {
    private final int PRECIO_PESTANIA = 100;
    private final int ALIJO_MAX_PESTANIAS = 10;

    private Mazmorra mazmorraActual;
    private Personaje jugador;
    private Escondite escondite;
    private GestorPartida gestor;
    private Lista<Monstruo> monstruosVivos;
    private int cantidadItems = 0;

    /**
     * Constructor del juego. Inicializa la mazmorra, el personaje y los monstruos.
     */
    public Juego() {
        this.mazmorraActual = Mazmorra.generarMazmorraInicial();
        this.jugador = new Personaje(100, 50, null);
        this.escondite = new Escondite();
        this.gestor = new GestorPartida(escondite, jugador, cantidadItems);
        this.monstruosVivos = new Lista<>();
        this.jugador.setContexto(this.mazmorraActual);
        this.mazmorraActual.poblarConEntidades(this.jugador, this.monstruosVivos);
    }


    /**
     * Procesa la acción de ataque del jugador y, si es necesario, elimina monstruos vivos.
     */
    public void procesarAtaqueDelJugador() {
        if (jugador == null || !jugador.estaVivo()) {
            return;
        }
        if (jugador.getArmaEquipada().getTipoArma() == TipoArma.VARITA && jugador.getManaActual() >= 3) {
            jugador.gastarMana(3);
            jugador.atacar();
        } else if (jugador.getArmaEquipada().getTipoArma() != TipoArma.VARITA) {
            jugador.atacar();
        }
        Iterador<Monstruo> iterador = (Iterador<Monstruo>) monstruosVivos.iterador();
        while (iterador.haySiguiente()) {
            Monstruo monstruo = iterador.dato();
            if (!monstruo.estaVivo()) {
                eliminarMonstruo(monstruo);
                iterador.eliminar();
            } else {
                iterador.siguiente();
            }
        }

    }
   
    /**
     * Procesa el movimiento del jugador segun la letra ingresada y actualiza la direccion moviendo al jugador al casillero siguiente.
     * @param letra letra que el jugador ingresa en la direccion 'w', 'a', 's' o 'd'.
     */
    public void procesarMovimientoDelJugador(char letra) {
    	Direccion nuevaDireccion = letraDeDireccion(letra);
    	if (jugador != null && jugador.estaVivo() && nuevaDireccion != null) {
    		
    		jugador.setDireccion(nuevaDireccion);
    		Casillero actual = jugador.getCasilleroActual();
    		int nuevaFila = actual.getFila() + desplazarFila(nuevaDireccion);
    		int nuevaColumna = actual.getColumna() + desplazarColumna(nuevaDireccion);
    		Casillero nuevo = mazmorraActual.obtenerCasillero(nuevaFila, nuevaColumna);
    		
    		if (nuevo != null && nuevo.esCaminable() && !nuevo.estaOcupado()) {
    			jugador.moverseACasillero(nuevo);

    		}
    	}
    }
    
    /**
     * Si la letra recibida por parametro es valida le asigna una direccion de movimiento.
     * @param letra ingresada ('w':NORTE, 's':SUR, 'd':ESTE, 'a':OESTE).
     * @return la direccion asignada o null si la letra es invalida.
     */
    private Direccion letraDeDireccion(char letra) {
    	char nuevaLetra = Character.toLowerCase(letra);
    	Direccion direccion = null;
    	if (nuevaLetra == 'w') {
    		direccion = Direccion.NORTE;
    	} else if (nuevaLetra == 's') {
    		direccion = Direccion.SUR;
    	} else if (nuevaLetra == 'd') {
    		direccion = Direccion.ESTE;
    	} else if (nuevaLetra == 'a') {
    		direccion = Direccion.OESTE;
    	}
    	return direccion;
    }
    
    /**
     * Se desplaza verticalmente, si la direccion es NORTE resta 1 fila, si es SUR suma 1 fila,
     * para ESTE y OESTE se mantiene en 0.
     * @param direccion del movimiento del jugador.
     * @return -1 si es NORTE, 1 para SUR, 0 si es otra direccion.
     */
    public int desplazarFila(Direccion direccion) {
    	int cantidad = 0;
    	if (direccion == Direccion.NORTE) {
    		cantidad = -1;
    	} else if (direccion == Direccion.SUR) {
    		cantidad = 1;
    	} 
    	return cantidad;
   	}
   
    /**
     * Se desplaza horizontalmente.Si la direccion es OESTE resta 1 columna, si es ESTE suma 1 columna,
     * para NORTE y SUR se mantiene en 0.
     * @param direccion del movimiento del jugador.
     * @return -1 si es OESTE, 1 si es ESTE, 0 si es otra direccion.
     */
    public int desplazarColumna(Direccion direccion) {
    	int cantidad = 0;
    	if (direccion == Direccion.ESTE) {
    		cantidad = 1;
    	} else if (direccion == Direccion.OESTE) {
    		cantidad = -1;
    	}
    	return cantidad;
    }

    /**
     * Guarda el progreso actual.
     * 
     * @param ruta Donde se va a almacenar el archivo de guardado.
     * Debe tener extension .json
     * @return Devuelve OPERACION_EXITOSA si pudo guardar partida.
     * ERROR_NO_ESCONDITE si el personaje no esta en el escondite.
     */
    public ResultadoOperacion guardarJuego(String ruta, boolean enEscondite){
        if(!enEscondite){
            return ResultadoOperacion.ERROR_NO_ESCONDITE;
        }
        try {
            this.gestor.guardarPartida(ruta, this.jugador, this.escondite, this.cantidadItems);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (Exception e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_GUARDADO;
        }
    }

    /**
     * Carga los datos del archivo en `ruta`.
     * 
     * @param ruta Archivo de guardado.
     * @return OPERACION_EXITOSA si cargo los datos correctamente.
     * ERROR_CARGADO si ocurrio algun error durante el cargado.
     */
    public ResultadoOperacion cargarJuego(String ruta){
        try {
            GestorPartida nuevo = this.gestor.cargarPartida(ruta);
            this.gestor = nuevo;
            this.jugador = this.gestor.getPersonaje();
            this.escondite = this.gestor.getEscondite();
            this.cantidadItems = this.gestor.getCantidadItems();
            this.jugador.setContexto(mazmorraActual);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (Exception e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_CARGADO;
        }
    }

    /**
     * Transfiere un item desde el inventario a la
     * pestania actual del alijo, respetando las coordenadas pasadas.
     * 
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param item item a transferir.
     * @param x coordenada en X(ancla) del lugar de destino.
     * @param y coordenada en Y(ancla) del lugar de destino.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeInvAAlijoCoord(boolean esEscondite, Item item, int x, int y){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.transferirCoordDesdeInv(this.jugador.getInventario(), this.escondite.getPestaniaActual(), item, x, y);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Transfiere un item desde la pestania actual del alijo
     * al inventario del jugador, respetando las coordenadas pasadas.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param item item a transferir.
     * @param x coordenada en X(ancla) del lugar de destino.
     * @param y coordenada en Y(ancla) del lugar de destino.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeAlijoAInvCoord(boolean esEscondite, Item item, int x, int y){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.transferirCoordDesdeInv(this.escondite.getPestaniaActual(), this.jugador.getInventario(), item, x, y);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Transfiere automaticamente un item desde el inventario del jugador
     * a la pestania actual del alijo, si es que hay espacio.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param item item a transferir.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeInvAAlijoRapido(boolean esEscondite, Item item){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.transferirRapidoDesdeInv(this.jugador.getInventario(), this.escondite.getPestaniaActual(), item);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Transfiere automaticamente un item desde la pestania actual del alijo
     * al inventario del jugador, si es que hay espacio.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param item
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeAlijoAInvRapido(boolean esEscondite, Item item){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.transferirRapidoDesdeInv(this.escondite.getPestaniaActual(), this.jugador.getInventario(), item);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Desequipa un item y lo guarda automaticamente en el inventario, si es que hay espacio.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param slot Ranura del item que se quiere desequipar.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeEquipados(boolean esEscondite, Personaje.Slot slot){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.transferirRapidoDesdeEquipados(this.jugador, this.jugador.getInventario(), slot);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            try{
                this.escondite.transferirRapidoDesdeEquipados(this.jugador, this.escondite.getPestaniaActual(), slot);
                return ResultadoOperacion.OPERACION_EXITOSA;
            }catch(InventarioLlenoException e2){
                System.err.println(e2.toString());
                return ResultadoOperacion.ERROR_INV_LLENO;
            }
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Equipa automaticamente un item desde el inventario.
     * Si la ranura esta ocupada y hay espacio, intercambia los items.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param slot Ranura del item que se quiere equipar.
     * @param item item a equipar.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeInvAEquipados(boolean esEscondite, Personaje.Slot slot, Item item){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.equiparItemDesdeInv(this.jugador, this.jugador.getInventario(), slot, item);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Equipa automaticamente un item desde el alijo.
     * Si la ranura esta ocupada y hay espacio, intercambia los items.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param slot Ranura del item que se quiere equipar.
     * @param item item a equipar.
     * @return OPERACION_EXITOSA si se transfirio correctamente a `item`.
     * ERROR_TRANSFERENCIA_ITEM si hubo algun error inesperado.
     * ERROR_INV_LLENO si no se logro la transferencia por falta de espacio.
     */
    public ResultadoOperacion moverDesdeAlijoAEquipados(boolean esEscondite, Personaje.Slot slot, Item item){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        try {
            this.escondite.equiparItemDesdeInv(this.jugador, this.escondite.getPestaniaActual(), slot, item);
            return ResultadoOperacion.OPERACION_EXITOSA;
        } catch (InventarioLlenoException e) {
            System.err.println(e.toString());
            return ResultadoOperacion.ERROR_INV_LLENO;
        } catch(Exception e2){
            System.err.println(e2.toString());
            return ResultadoOperacion.ERROR_TRANSFERENCIA_ITEM;
        }
    }

    /**
     * Compra una nueva pestania para el alijo.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @return OPERACION_EXITOSA si se compro exitosamente la pestania.
     * ERROR_ORO_INSUFICIENTE si el jugador no tiene oro suficiente.
     * ERROR_PESTANIAS_MAX_ALCANZADAS si ya se tenia el limite de pestanias.
     */
    public ResultadoOperacion comprarPestaniaNueva(boolean esEscondite){
        if(!esEscondite) return ResultadoOperacion.ERROR_NO_ESCONDITE;
        if(this.escondite.getPestaniasCompradas() >= ALIJO_MAX_PESTANIAS) 
            return ResultadoOperacion.ERROR_PESTANIAS_MAX_ALCANZADAS;
        int oro = this.jugador.getOro();
        if(oro >= PRECIO_PESTANIA){
            this.escondite.comprarPestania();
            this.jugador.setOro((oro-=PRECIO_PESTANIA));
            return ResultadoOperacion.OPERACION_EXITOSA;
        }
        return ResultadoOperacion.ERROR_ORO_INSUFICIENTE;
    }

    /**
     * Cambia la pestania actual del alijo.
     * 
     * @param esEscondite true si el jugador esta en el escondite. False en caso contrario.
     * @param nuevaPestania Debe ser un valor mayor a 0 y menor a ALIJO_MAX_PESTANIAS(5).
     */
    public void cambiarPestania(boolean esEscondite, int nuevaPestania){
        if(!esEscondite) return;
        this.escondite.cambiarPestania(nuevaPestania);
    }


    /**
     * Función encargada de la eliminación de un monstruo. Esta otorga exp, oro y mana al jugador, además
     * de generar un item aleatorio en la posición del monstruo que va a ser eliminado y removido de su
     * casillero
     * @param monstruo monstruo que se va a eliminar.
     */
    private void eliminarMonstruo(Monstruo monstruo) {
        jugador.ganarExperiencia(monstruo.getXpOtorgada());
        generarOro();
        this.cantidadItems++;
        Item loot = monstruo.generarLoot(cantidadItems);
        monstruo.getCasilleroActual().setLoot(loot);
        jugador.sumarMana(5);
        monstruo.getCasilleroActual().removerOcupante();
    }


    /**
     * Genera una cantidad de oro random entre 5 y 15 y lo suma a la cantidad total de oro del jugador.
     */
    private void generarOro() {
        Random rand = new Random();
        int cantidadOro = rand.nextInt(5, 15);
        jugador.setOro(jugador.getOro() + cantidadOro);
    }

    /**
     * Procesa el turno de todos los monstruos vivos en la mazmorra.
     */
    public void procesarTurnoDeMonstruos() {
        Iterador<Monstruo> iterador = this.monstruosVivos.iterador();
        while(iterador.haySiguiente())
        {
        	Monstruo monstruo = iterador.dato();
        	monstruo.accionMonstruo(mazmorraActual, jugador);
        	iterador.siguiente();
        }
    }


    /**
     * Verifica si el jugador elimino todos los enemigos de la sala, si es el caso activa las
     * casillas de salida y cambia la mazmorra actual.
     */
    public void activarSalida() {
        if (jugador.getCasilleroActual().isEsSalida() && this.monstruosVivos.vacio()) {
            Casillero[] salidas = mazmorraActual.getSalidas();
            this.mazmorraActual = Mazmorra.generarMazmorraSiguiente(salidas);
            this.jugador.setContexto(this.mazmorraActual);
            this.mazmorraActual.poblarConEntidades(this.jugador, this.monstruosVivos);
        }
    }


    /**
     * Genera una nueva mazmorra inicial desde cero y ubica al jugador en ella.
     * Usar al entrar a la mazmorra desde el escondite.
     */
    public void reiniciarMazmorra() {
        this.monstruosVivos = new Lista<>();
        this.mazmorraActual = Mazmorra.generarMazmorraInicial();
        this.jugador.setContexto(this.mazmorraActual);
        this.mazmorraActual.poblarConEntidades(this.jugador, this.monstruosVivos);
    }

    /**
     * @return La mazmorra actual, que contiene el mapa del nivel.
     */
    public Mazmorra getMazmorraActual() {
        return mazmorraActual;
    }

    /**
     * @return El objeto del personaje principal.
     */
    public Personaje getJugador() {
        return jugador;
    }

    /**
     * @return La lista de todos los monstruos actualmente en la mazmorra.
     */
    public Lista<Monstruo> getMonstruosVivos() {
        return monstruosVivos;
    }

    /**
     * @return El escondite del jugador.
     */
    public Escondite getEscondite() {
        return escondite;
    }
}

