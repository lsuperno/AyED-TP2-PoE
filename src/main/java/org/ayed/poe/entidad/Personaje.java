package org.ayed.poe.entidad;

import org.ayed.poe.ArbolDeHabilidades;
import org.ayed.poe.ContextoDeAtaque;
import org.ayed.poe.Inventario;
import org.ayed.poe.Pasiva;
import org.ayed.poe.objetos.Armadura;
import org.ayed.poe.objetos.TipoArmadura;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.EfectoElemental;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.pasivas.TipoAtributo;
import org.ayed.poe.pasivas.TipoModificador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.poe.Item;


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
    private int danio;
    private int proteccion;


    private Arma armaEquipada;
    private Armadura casco;
    private Armadura peto;
    private Armadura guantes;
    private Armadura pantalones;
    private Armadura botas;

    public enum Slot {
        ARMA, CASCO, PETO, GUANTES, PANTALONES, BOTAS
    }

    /**
     * Constructor de Personaje.
     *
     * @param nivel                   nivel del personaje.
     * @param vidaMaxima              vida maxima del personaje.
     * @param manaMaximo              mana maxima del personaje.
     * @param casilleroInicial        casillero inicial del personaje.
     * @param experienciaActual       experiencia actual del personaje.
     * @param experienciaProximoNivel experiencia necesaria para subir de nivel.
     * @param puntosHabilidad         puntos de habilidad del personaje.
     */
    public Personaje(int nivel, int vidaMaxima, int manaMaximo, Casillero casilleroInicial, int experienciaActual, int experienciaProximoNivel, int puntosHabilidad, int proteccion, int oro) {
        super(vidaMaxima, casilleroInicial);
        this.nivel = nivel;
        this.experienciaActual = experienciaActual;
        this.experienciaProximoNivel = experienciaProximoNivel;

        this.oro = oro;
        this.proteccion = proteccion;
        this.vidaMaximaBase = vidaMaxima;
        this.vidaActual = vidaMaxima;
        this.manaMaximoBase = manaMaximo;
        this.manaActual = manaMaximo;
        this.contexto = null;

        this.direccion = Direccion.NORTE;

        this.inventario = new Inventario(12, 12);
        this.arbolDeHabilidades = new ArbolDeHabilidades();
        this.arbolDeHabilidades.setPuntosDisponibles(puntosHabilidad);

        this.armaEquipada = Arma.generarArmaNormal(0);
        this.danio = this.armaEquipada.getDanio();
        this.casco = null;
        this.peto = null;
        this.guantes = null;
        this.pantalones = null;
        this.botas = null;
    }


    /**
     * Constructor de Personaje con nivel 1.
     *
     * @param vidaMaxima       vida maxima del personaje.
     * @param manaMaximo       mana maximo del personaje.
     * @param casilleroInicial casillero inicial del personaje.
     */
    public Personaje(int vidaMaxima, int manaMaximo, Casillero casilleroInicial) {
        this(1, vidaMaxima, manaMaximo, casilleroInicial, 0, 30, 0, 0, 0);
        recalcularAtributos();
    }


    /**
     * Aprende la pasiva recibida por parametro.
     * @param pasivaId id de la pasiva a aprender
     */
    public void aprenderHabilidad(int pasivaId) {
        arbolDeHabilidades.asignarPasiva(pasivaId);
        recalcularAtributos();
    }


    /**
     * Olvida la pasiva recibida por parametro.
     * @param pasivaId id de la pasiva a olvidar
     */
    public void olvidarHabilidad(int pasivaId) {
        Pasiva pasiva = arbolDeHabilidades.getPasivaPorId(pasivaId);
        if (pasiva != null) {
            arbolDeHabilidades.desasignarPasiva(pasiva);
            recalcularAtributos();
        }
    }

    /**
     * Recalcula los atributos del personaje, incluyendo vida, mana, danio y proteccion en base a las pasivas que tenga.
     */
    private void recalcularAtributos() {
        setVidaMaxima(vidaMaximaBase);
        setManaMaximo(manaMaximoBase);
        this.danio = this.armaEquipada.getDanio();
        Conjunto<Pasiva> pasivas = arbolDeHabilidades.getPasivasAdquiridas();
        for (Iterador<Pasiva> it = pasivas.iterador(); it.haySiguiente(); it.siguiente()) {
            Pasiva pasiva = it.dato();
                aplicarPasiva(pasiva);
        }

    }


    /**
     * Aplica una pasiva al personaje a partir de su atributo y valor.
     * @param pasiva pasiva a aplicar
     */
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
                    this.danio += (int) valor;
                } else {
                    this.danio += (int) (this.armaEquipada.getDanio() * (valor / 100.0));
                }
                break;

        }
    }


    /**
     * Aumenta la experiencia del personaje y sube de nivel si es necesario.
     *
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
        setVidaActual(vidaMaximaBase);
        this.manaMaximoBase += 5;
        this.manaActual = manaMaximoBase;
        this.experienciaProximoNivel += 50;
        recalcularAtributos();
    }


    /**
     * Procesa el ataque del personaje en relación con el arma que tiene equipada daniando a los enemigos
     */
    public void atacar() {
        if (this.armaEquipada == null || this.contexto == null) {
            return;
        }

        Lista<Casillero> casillerosAfectados = this.contexto.obtenerCasillerosAfectados(
                this.getCasilleroActual(),
                this.direccion,
                this.armaEquipada.getTipoArma()
        );

        int danio = this.danio;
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

    /**
     * Calcula el danio que se le debe aplicar a la entidad
     * @param cantidad cantidad de danio que se recibe la entidad
     */
    @Override
    public void recibirDanio(int cantidad) {
        double reduccion = Math.min(proteccion / 100.0, 1.0);
        int danioEfectivo = (int) Math.max(1, cantidad * (1.0 - reduccion));
        super.recibirDanio(danioEfectivo);
    }

    /**
     * Valida que el item pasado por parametro sea Armadura.
     *
     * @param item item a validar.
     */
    private void validarArmadura(Item item, TipoArmadura tipoEsperado) {
        if (!(item instanceof Armadura armadura)) {
            throw new IllegalArgumentException("El item no es una armadura.");
        }
        if (armadura.getTipoArmadura() != tipoEsperado) {
            throw new IllegalArgumentException(
                    "Ranura equivocada: se esperaba " + tipoEsperado + " pero el item es " + armadura.getTipoArmadura() + "."
            );
        }
    }

    /**
     * Valida que se quiera equipar el item en la ranura correcta y lo equipa.
     *
     * @param slot Ranura del personaje donde se quiere colocar el item.
     * @param item Item a colocar. No puede ser nulo.
     * @return Item que estaba previamente equipado.
     */
    public Item equiparItem(Slot slot, Item item) {
        Item itemViejo = null;
        switch (slot) {
            case ARMA:
                if (!(item instanceof Arma))
                    throw new IllegalArgumentException("No se puede colocar este item como arma.");
                itemViejo = this.armaEquipada;
                setArmaEquipada((Arma) item);
                break;
            case CASCO:
                validarArmadura(item, TipoArmadura.CASCO);
                itemViejo = this.casco;
                this.casco = (Armadura) item;
                this.proteccion += this.casco.getDefensa();
                break;
            case PETO:
                validarArmadura(item, TipoArmadura.PETO);
                itemViejo = this.peto;
                this.peto = (Armadura) item;
                this.proteccion += this.peto.getDefensa();
                break;
            case GUANTES:
                validarArmadura(item, TipoArmadura.GUANTES);
                itemViejo = this.guantes;
                this.guantes = (Armadura) item;
                this.proteccion += this.guantes.getDefensa();
                break;
            case PANTALONES:
                validarArmadura(item, TipoArmadura.PANTALONES);
                itemViejo = this.pantalones;
                this.pantalones = (Armadura) item;
                this.proteccion += this.pantalones.getDefensa();
                break;
            case BOTAS:
                validarArmadura(item, TipoArmadura.BOTAS);
                itemViejo = this.botas;
                this.botas = (Armadura) item;
                this.proteccion += this.botas.getDefensa();
                break;
        }
        return itemViejo;
    }

    /**
     * Quita un item equipado y lo coloca en el inventario destino.
     *
     * @param slot    Pieza equipada que se quiera remover.
     * @param destino inventario donde va a ser movido el item si hay lugar.
     */
    public void desequiparItem(Slot slot, Inventario destino) {
        Item item = null;
        switch (slot) {
            case ARMA:
                item = this.armaEquipada;
                break;
            case CASCO:
                item = this.casco;
                this.proteccion -= this.casco.getDefensa();
                break;
            case PETO:
                item = this.peto;
                this.proteccion -= this.peto.getDefensa();
                break;
            case GUANTES:
                item = this.guantes;
                this.proteccion -= this.guantes.getDefensa();
                break;
            case PANTALONES:
                item = this.pantalones;
                this.proteccion -= this.pantalones.getDefensa();
                break;
            case BOTAS:
                item = this.botas;
                this.proteccion -= this.botas.getDefensa();
                break;
        }
        if (item == null) return;
        destino.colocarItem(item);
        switch (slot) {
            case ARMA:
                this.armaEquipada = null;
                break;
            case CASCO:
                this.casco = null;
                break;
            case PETO:
                this.peto = null;
                break;
            case GUANTES:
                this.guantes = null;
                break;
            case PANTALONES:
                this.pantalones = null;
                break;
            case BOTAS:
                this.botas = null;
                break;
        }
    }


    public void gastarMana(int manaGastado) {
        setManaActual(getManaActual() - manaGastado);
    }

    /**
     * Suma mana al personaje, si excede el máximo se mantiene en el máximo
     * @param manaSumada cantidad de mana a sumar
     */
    public void sumarMana(int manaSumada) {
        if (this.manaActual + manaSumada > this.manaMaximoBase) {
            this.manaActual = this.manaMaximoBase;
        } else {
            this.manaActual += manaSumada;
        }
    }

    public int getNivel() { return nivel; }

    public int getExperienciaActual() { return this.experienciaActual; }

    public int getExperienciaProximoNivel() { return this.experienciaProximoNivel; }

    public int getPuntosHabilidad() { return this.arbolDeHabilidades.getPuntosDisponibles(); }

    public void setNivel(int nivel) { this.nivel = nivel; }

    public int getProteccion() { return proteccion; }

    public void setProteccion(int proteccion) { this.proteccion = proteccion; }

    public int getManaMaximo() { return this.manaMaximoBase; }

    public void setManaMaximo(int manaMaximo) { this.manaMaximoBase = manaMaximo; }

    public int getManaActual() { return manaActual; }

    public void setManaActual(int manaActual) { this.manaActual = manaActual; }

    public Arma getArmaEquipada() { return armaEquipada; }

    public void setArmaEquipada(Arma armaEquipada) {
        this.armaEquipada = armaEquipada;
        this.danio = armaEquipada.getDanio();
        recalcularAtributos();
    }
    public int getDanio() { return danio;}

    public Armadura getCasco() { return casco; }

    public void setCasco(Armadura casco) { this.casco = casco; }

    public Armadura getPeto() { return peto; }

    public void setPeto(Armadura peto) { this.peto = peto; }

    public Armadura getGuantes() { return guantes; }

    public void setGuantes(Armadura guantes) { this.guantes = guantes; }

    public Armadura getPantalones() { return pantalones; }

    public void setPantalones(Armadura pantalones) { this.pantalones = pantalones; }

    public Armadura getBotas() { return botas; }

    public void setBotas(Armadura botas) { this.botas = botas; }

    public void setContexto(ContextoDeAtaque contexto) { this.contexto = contexto; }

    public Direccion getDireccion() { return direccion; }

    public void setInventario(Inventario inv) { this.inventario = inv; }

    public void setDireccion(Direccion direccion) { this.direccion = direccion; }

    public Inventario getInventario() { return this.inventario; }

    public int getOro() { return this.oro; }

    public void setOro(int oro) { this.oro = oro; }

    public ArbolDeHabilidades getArbolDeHabilidades() { return arbolDeHabilidades; }

    public void setArbolDeHabilidades(ArbolDeHabilidades arbol){
        this.arbolDeHabilidades = arbol;
    }

}
