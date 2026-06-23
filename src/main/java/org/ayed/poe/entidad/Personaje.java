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
    private int danioArma;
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

        this.armaEquipada = Arma.generarArmaNormal(0);
        this.danioArma = this.armaEquipada.getDanio();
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
        this(1, vidaMaxima, manaMaximo, casilleroInicial, 0, 30, 0, 0);
    }
    /**
     * Adquiere una nueva habilidad pasiva del árbol de habilidades y la asigna al personaje.
     * @param pasivaId Identificador numérico único de la habilidad pasiva que se asigna.
     */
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
                aplicarPasiva(pasiva);
        }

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
                this.armaEquipada = (Arma) item;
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

    /**
     * Reduce la reserva de energía del personaje tras lanzar una habilidad.
     * @param manaGastado Cantidad de puntos de maná gastado.
     */
    public void gastarMana(int manaGastado) {
        setManaActual(getManaActual() - manaGastado);
    }
    /**
     * Restaura maná al personaje sin exceder el tope máximo.
     * @param manaSumada Cantidad de puntos de maná a restaurar.
     */
    public void sumarMana(int manaSumada) {
        if (this.manaActual + manaSumada > this.manaMaximoBase) {
            this.manaActual = this.manaMaximoBase;
        } else {
            this.manaActual += manaSumada;
        }
    }
    /**
     * Obtiene el nivel del personaje.
     * @return el valor del nivel.
     */
    public int getNivel() {
        return nivel;
    }
    /**
     * Obtiene la experiencia actual del personaje.
     * @return el valor de la xperiencia actual.
     */
    public int getExperienciaActual() {
        return this.experienciaActual;
    }
    /**
     * Obtiene la meta total de experiencia (XP) requerida para saltar al siguiente nivel.
     * @return Los puntos de experiencia totales necesarios para el próximo nivel.
     */
    public int getExperienciaProximoNivel() {
        return this.experienciaProximoNivel;
    }
    /**
     * Devuelve la cantidad de puntos de habilidad disponibles posee el personaje en su árbol.
     * @return cantidad de puntos disponibles para canjear por pasivas.
     */
    public int getPuntosHabilidad() {
        return this.arbolDeHabilidades.getPuntosDisponibles();
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }
    /**
     * Obtiene el valor de mitigación de daño físico del personaje.
     * @return Los puntos de armadura o protección acumulados.
     */
    public int getProteccion() {
        return proteccion;
    }
    /**
     * Modifica el valor de la armadura o protección del personaje.
     * @param proteccion Los nuevos puntos de protección.
     */
    public void setProteccion(int proteccion) {
        this.proteccion = proteccion;
    }
    /**
     * Obtiene el tope máximo de energía base que puede almacenar el personaje.
     * @return El maná máximo de base.
     */
    public int getManaMaximo() {
        return this.manaMaximoBase;
    }
    /**
     * Establece el tope de energía base del personaje.
     * @param manaMaximo El nuevo valor para el maná máximo base.
     */
    public void setManaMaximo(int manaMaximo) {
        this.manaMaximoBase = manaMaximo;
    }
    /**
     * Obtiene la reserva de energía disponible en tiempo real.
     * @return Puntos de maná actuales.
     */
    public int getManaActual() {
        return manaActual;
    }
    /**
     * Establece el volumen de energía disponible en el momento.
     * @param manaActual El nuevo valor de maná en tiempo real.
     */
    public void setManaActual(int manaActual) {
        this.manaActual = manaActual;
    }
    /**
     * Obtiene el arma que el personaje sostiene activamente.
     * @return La arma equipada.
     */
    public Arma getArmaEquipada() {
        return armaEquipada;
    }
    /**
     * Establece el equipamiento de una nueva arma en el slot del personaje actualizando
     * la estadística con los valores del nuevo objeto. 
     * @param armaEquipada La nueva arma a equipar.
     */
    public void setArmaEquipada(Arma armaEquipada) {
        this.armaEquipada = armaEquipada;
        this.danioArma = armaEquipada.getDanio();
        recalcularAtributos();
    }
    /**
     * Obtiene la pieza de armadura equipada casco.
     * @return la Armadura casco o null si está desequipado.
     */
    public Armadura getCasco() {
        return casco;
    }
    /**
     * Asigna un objeto de armadura al slot de la cabeza.
     * @param casco La pieza de tipo casco a equipar.
     */
    public void setCasco(Armadura casco) {
        this.casco = casco;
    }
    /**
     * Obtiene la pieza de armadura equipada en la ranura del torso.
     * @return peto de Armadura o null si está desequipado.
     */
    public Armadura getPeto() {
        return peto;
    }
    /**
     * Asigna un objeto de armadura al slot del torso o pechera.
     * @param peto La pieza de tipo peto a equipar.
     */
    public void setPeto(Armadura peto) {
        this.peto = peto;
    }
    /**
     * Obtiene la pieza de armadura equipada en la ranura de las manos.
     * @return  guantes de Armadura o null si está desequipado.
     */
    public Armadura getGuantes() {
        return guantes;
    }
    /**
     * Asigna un objeto de armadura al slot de los guantes o manos.
     * @param guantes La pieza de tipo guantes a equipar.
     */
    public void setGuantes(Armadura guantes) {
        this.guantes = guantes;
    }
    /**
     * Obtiene la pieza de armadura equipada en la ranura de las piernas.
     * @return pantalones de Armadura o null si está desequipado.
     */
    public Armadura getPantalones() {
        return pantalones;
    }
    /**
     * Asigna un objeto de armadura al slot de los pantalones.
     * @param pantalones La pieza de tipo pantalones a equipar.
     */
    public void setPantalones(Armadura pantalones) {
        this.pantalones = pantalones;
    }
    /**
     * Obtiene la pieza de armadura equipada en la ranura de los pies.
     * @return botas null si está desequipado.
     */
    public Armadura getBotas() {
        return botas;
    }
    /**
     * Asigna un objeto de armadura al slot de las botas o pies.
     * @param botas La pieza de tipo botas a equipar.
     */
    public void setBotas(Armadura botas) {
        this.botas = botas;
    }
    /**
     * Establece el entorno espacial y las reglas geográficas que validarán los impactos del personaje.
     * @param contexto del mapa del nivel actual.
     */
    public void setContexto(ContextoDeAtaque contexto) {
        this.contexto = contexto;
    }
    /**
     * Obtiene la dirección hacia el cual está mirando el personaje en la grilla.
     * @return dirección.
     */
    public Direccion getDireccion() {
        return direccion;
    }
    /**
     * Establece el contenedor de almacenamiento del personaje por uno nuevo.
     * @param inv a indexar.
     */
    public void setInventario(Inventario inv) {
        this.inventario = inv;
    }
    /**
     * Modifica la dirección del frente de acción del personaje.
     * @param direccion El nuevo rumbo cardinal a mirar.
     */
    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }
    /**
     * Obtiene el contenedor de almacenamiento de ítems que posee el personaje.
     * @return inventario.
     */
    public Inventario getInventario() {
        return this.inventario;
    }
    /**
     * Obtiene los fondos monetarios acumulados del personaje.
     * @return Cantidad de oro.
     */
    public int getOro() {
        return this.oro;
    }
    /**
     * Modifica el balance de oro del personaje.
     * @param oro El nuevo monto total de monedas a asignar.
     */
    public void setOro(int oro) {
        this.oro = oro;
    }
    
    public ArbolDeHabilidades getArbolDeHabilidades() {
        return this.arbolDeHabilidades;
    }
}
