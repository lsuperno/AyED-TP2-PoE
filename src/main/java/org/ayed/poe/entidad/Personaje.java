package org.ayed.poe.entidad;

import org.ayed.poe.ArbolDeHabilidades;
import org.ayed.poe.ContextoDeAtaque;
import org.ayed.poe.Inventario;
import org.ayed.poe.Pasiva;
import org.ayed.poe.armadura.Armadura;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.EfectoElemental;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.pasivas.TipoAtributo;
import org.ayed.poe.pasivas.TipoModificador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;


public class Personaje extends Entidad {
    private int nivel;
    private int experienciaActual;
    private int experienciaProximoNivel;
    private int oro;

    private Direccion direccion;
    private Inventario inventario;
    private ContextoDeAtaque contexto;
    private ArbolDeHabilidades arbolDeHabilidades;


    private int vidaMaximaBase;
    private int vidaActual;
    private int manaMaximoBase;
    private int manaActual;
    private int danioArma;
    private int proteccion;


    private Arma armaEquipada;
    private Armadura casco;
    private Armadura peto;
    private Armadura guantes;
    private Armadura pantalones;
    private Armadura botas;

    /**
     * Constructor de Personaje.
     * @param nivel nivel del personaje.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maxima del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     * @param experienciaActual experiencia actual del personaje.
     * @param experienciaProximoNivel experiencia necesaria para subir de nivel.
     * @param puntosHabilidad puntos de habilidad del personaje.
     */
    public Personaje(int nivel, int vidaMaxima, int manaMaximo, Casillero casilleroInicial, int experienciaActual, int experienciaProximoNivel, int puntosHabilidad, int oro) {
        super(vidaMaxima, casilleroInicial);
        this.nivel = nivel;
        this.experienciaActual = experienciaActual;
        this.experienciaProximoNivel = experienciaProximoNivel;

        this.oro = oro;
        this.proteccion = 0;
        this.vidaMaximaBase = vidaMaxima;
        this.vidaActual = vidaMaxima;
        this.manaMaximoBase = manaMaximo;
        this.manaActual = manaMaximo;
        this.contexto = null;

        this.direccion = Direccion.NORTE;

        this.inventario = new Inventario(12, 12);
        this.arbolDeHabilidades = new ArbolDeHabilidades();
        this.arbolDeHabilidades.setPuntosDisponibles(puntosHabilidad);

        this.armaEquipada = Arma.generarArmaNormal(1);
        this.danioArma = this.armaEquipada.getDanio();
        this.casco = null;
        this.peto = null;
        this.guantes = null;
        this.pantalones = null;
        this.botas = null;
    }


    /**
     * Constructor de Personaje con nivel 1.
     * @param vidaMaxima vida maxima del personaje.
     * @param manaMaximo mana maximo del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     */
    public Personaje(int vidaMaxima, int manaMaximo, Casillero casilleroInicial) {
        this(1, vidaMaxima, manaMaximo, casilleroInicial, 0, 30, 0, 0);
    }

    public void aprenderHabilidad(int pasivaId) {
        arbolDeHabilidades.asignarPasiva(pasivaId);
        recalcularAtributos();
    }

    public void olvidarHabilidad(int pasivaId) {
        Pasiva pasiva = arbolDeHabilidades.getPasivaPorId(pasivaId);
        if (pasiva != null) {
            arbolDeHabilidades.desasignarPasiva(pasiva);
            recalcularAtributos();
        }
    }

    private void recalcularAtributos() {

        setVidaMaxima(vidaMaximaBase);
        setManaMaximo(manaMaximoBase);
        this.danioArma = this.armaEquipada.getDanio();

        Conjunto<Pasiva> pasivas = arbolDeHabilidades.getPasivasAdquiridas();
        System.out.println("pasivas: " + pasivas.tamanio());
        for (Iterador<Pasiva> it = pasivas.iterador(); it.haySiguiente(); it.siguiente()) {
            Pasiva pasiva = it.dato();
            if (pasiva.getTipoModificador() == TipoModificador.PORCENTAJE) {
                aplicarPasiva(pasiva);
            }
        }


        for (Iterador<Pasiva> it = pasivas.iterador(); it.haySiguiente(); it.siguiente()) {
            Pasiva pasiva = it.dato();
            if (pasiva.getTipoModificador() == TipoModificador.PLANO) {
                aplicarPasiva(pasiva);
            }
        }


        setVidaActual(getVidaMaxima());
        setManaActual(getManaMaximo());
    }

    private void aplicarPasiva(Pasiva pasiva) {
        TipoAtributo atributo = pasiva.getAtributo();
        double valor = pasiva.getValor();

        switch (atributo) {
            case VIDA:
                if (pasiva.getTipoModificador() == TipoModificador.PLANO) {
                    setVidaMaxima(getVidaMaxima() + (int) valor);
                } else {
                    setVidaMaxima(getVidaMaxima() + (int) (vidaMaximaBase * (valor / 100.0)));
                }
                break;
            case MANA:
                if (pasiva.getTipoModificador() == TipoModificador.PLANO) {
                    setManaMaximo(getManaMaximo() + (int) valor);
                } else {
                    setManaMaximo(getManaMaximo() + (int) (manaMaximoBase * (valor / 100.0)));
                }
                break;
            case PROTECCION:
                 setProteccion(getProteccion() + (int) valor);
                break;
            case DANIO:
                if (pasiva.getTipoModificador() == TipoModificador.PLANO) {
                    this.danioArma += (int) valor;
                } else {
                    this.danioArma += (int) (this.armaEquipada.getDanio() * (valor / 100.0));
                }
                break;

        }
    }


    /**
     * Aumenta la experiencia del personaje y sube de nivel si es necesario.
     * @param cantidadXP cantidad de experiencia a aumentar
     */
    public void ganarExperiencia(int cantidadXP) {
        this.experienciaActual += cantidadXP;
        while (this.experienciaActual >= this.experienciaProximoNivel) {
            subirNivel();
        }
    }


    /**
     * Sube de nivel el personaje y aumenta sus atributos (vida, mana, puntos de habilidad).
     * También restablece vida y mana
     */
    private void subirNivel() {
        this.experienciaActual -= this.experienciaProximoNivel;
        this.nivel++;
        arbolDeHabilidades.setPuntosDisponibles(arbolDeHabilidades.getPuntosDisponibles() + 1);
        this.vidaMaximaBase += 10;
        this.vidaActual = vidaMaximaBase;
        this.manaMaximoBase += 5;
        this.manaActual = manaMaximoBase;
        this.experienciaProximoNivel += 50;
        recalcularAtributos();
    }



    public void atacar() {
        if (this.armaEquipada == null || this.contexto == null) {
            return;
        }

        Lista<Casillero> casillerosAfectados = this.contexto.obtenerCasillerosAfectados(
                this.getCasilleroActual(),
                this.direccion,
                this.armaEquipada.getTipoArma()
        );

        int danio = this.armaEquipada.getDanio();
        if (this.getCasilleroActual().getEfecto() == EfectoElemental.CONGELADA) {
            danio = (int) (danio * 0.8);
        }

        Iterador<Casillero> it = casillerosAfectados.iterador();
        while (it.haySiguiente()) {
            Casillero c = it.dato();

            if (c != null && c.estaOcupado()) {
                Entidad ocupante = (Entidad) c.getOcupante();
                if (ocupante instanceof Monstruo) {
                    ocupante.recibirDanio(danio);
                }
            }
            it.siguiente();
        }
    }


    public void gastarMana(int manaGastado){
        setManaActual(getManaActual() - manaGastado);
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public int getProteccion() {
        return proteccion;
    }

    public void setProteccion(int proteccion) {
        this.proteccion = proteccion;
    }

    public int getManaMaximo() {
        return this.manaMaximoBase;
    }

    public void setManaMaximo(int manaMaximo) {
        this.manaMaximoBase = manaMaximo;
    }

    public int getManaActual() {
        return manaActual;
    }

    public void setManaActual(int manaActual) {
        this.manaActual = manaActual;
    }

    public Arma getArmaEquipada() {
        return armaEquipada;
    }

    public void setArmaEquipada(Arma armaEquipada) {
        this.armaEquipada = armaEquipada;
        this.danioArma = armaEquipada.getDanio();
        recalcularAtributos();
    }

    public Armadura getCasco() {
        return casco;
    }

    public void setCasco(Armadura casco) {
        this.casco = casco;
    }

    public Armadura getPeto() {
        return peto;
    }

    public void setPeto(Armadura peto) {
        this.peto = peto;
    }

    public Armadura getGuantes() {
        return guantes;
    }

    public void setGuantes(Armadura guantes) {
        this.guantes = guantes;
    }

    public Armadura getPantalones() {
        return pantalones;
    }

    public void setPantalones(Armadura pantalones) {
        this.pantalones = pantalones;
    }

    public Armadura getBotas() {
        return botas;
    }

    public void setBotas(Armadura botas) {
        this.botas = botas;
    }
    
    public void setContexto(ContextoDeAtaque contexto) {
        this.contexto = contexto;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) { this.direccion = direccion; }

    public Inventario getInventario() { return this.inventario; }

    public int getOro() { return this.oro; }

    public void setOro(int oro) { this.oro = oro; }
    
    public ArbolDeHabilidades getArbolDeHabilidades()
    {
    	return this.arbolDeHabilidades;
    }
}
