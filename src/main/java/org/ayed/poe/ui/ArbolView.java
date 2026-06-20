package org.ayed.poe.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import org.ayed.poe.ArbolDeHabilidades;
import org.ayed.poe.Pasiva;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.pasivas.TipoAtributo;
import org.ayed.tda.grafo.BuscadorCamino;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.grafo.HeuristicaArbol;
import org.ayed.tda.lista.Lista;

import java.util.Map;
import java.util.HashMap;

import org.ayed.poe.Juego;

public class ArbolView extends VBox {

    private Stage primaryStage;
    private ArbolDeHabilidades arbolLogico;
    private Pane lienzoGrafo;
    private Label lblPuntos;
    private javafx.scene.text.TextFlow txtFlowDetalle;
    private VBox panelInfoInferior;
    private Pasiva pasivaSeleccionada;
    private Map<Integer, javafx.geometry.Point2D> posicionesEstaticas;
    Personaje personaje;

    /**
     * Constructor de la vista del árbol de pasivas.
     *
     * @param primaryStage La ventana de la vista del árbol (se cierra al presionar "Volver").
     * @param arbolLogico  El arbol de habilidades del jugador
     */
    public ArbolView(Stage primaryStage, ArbolDeHabilidades arbolLogico, Personaje personaje) {
        this.primaryStage = primaryStage;
        this.arbolLogico = arbolLogico;
        this.personaje = personaje;

        this.setStyle("-fx-background-color: #243135;");
        this.setAlignment(Pos.CENTER);
        this.setSpacing(15);
        this.setPadding(new Insets(20));

        this.lienzoGrafo = new Pane();
        this.lienzoGrafo.setPrefSize(850, 420);
        this.lienzoGrafo.setMaxSize(850, 420);

        HBox contenedorLienzo = new HBox(lienzoGrafo);
        contenedorLienzo.setAlignment(Pos.CENTER);

        this.panelInfoInferior = crearPanelInfoInferior();
        this.posicionesEstaticas = new HashMap<>();

        this.getChildren().addAll(contenedorLienzo, this.panelInfoInferior);

        this.calcularEstructura(this.posicionesEstaticas);
        this.refrescarPantalla();
    }

    /**
     * Refresca la pantalla, redibujando los nodos y las aristas desde 0.
     */
    public void refrescarPantalla() {
        lienzoGrafo.getChildren().clear();
        lblPuntos.setText("Puntos disponibles: " + arbolLogico.getPuntosDisponibles());
        this.calcularEstructura(this.posicionesEstaticas);
        this.dibujarAristas(this.posicionesEstaticas);
        this.dibujarNodos(this.posicionesEstaticas);
    }

    /**
     * Crea el panel de información de las pasivas. Además, crea un botón para regresar al menú principal.
     *
     * @return El panel con sus funcionalidades cargadas
     */
    private VBox crearPanelInfoInferior() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #14191b; -fx-border-color: #55666a; -fx-border-width: 1;");
        panel.setPrefWidth(850);
        panel.setMaxWidth(850);
        panel.setAlignment(Pos.CENTER);

        lblPuntos = new Label();
        lblPuntos.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        txtFlowDetalle = new javafx.scene.text.TextFlow();
        txtFlowDetalle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        javafx.scene.text.Text txtInicio = new javafx.scene.text.Text("Hacé un clic para inspeccionar. Doble clic para adquirir.");
        txtInicio.setFill(Color.web("#99aab5"));
        txtInicio.setFont(new javafx.scene.text.Font("Arial", 13));
        txtFlowDetalle.getChildren().add(txtInicio);

        Button btnVolver = new Button("Volver al Menú");
        btnVolver.setStyle("-fx-background-color: #14191b; -fx-text-fill: white; -fx-border-color: #55666a;");
        btnVolver.setPrefWidth(150);
        btnVolver.setOnAction(e -> primaryStage.close());

        panel.getChildren().addAll(lblPuntos, txtFlowDetalle, btnVolver);
        return panel;
    }

    /**
     * Se encarga de llamar a las funciones que permiten ordenar todas las pasivas en niveles, guardando
     * cada pasiva en el Map "posiciones" con su ID y con sus posiciones X e Y dependiendo del nivel
     * en el que se encuentren.
     *
     * @param posiciones Map con la ID de las pasivas, y sus posiciones X e Y.
     */
    private void calcularEstructura(Map<Integer, javafx.geometry.Point2D> posiciones) {
        Map<Integer, Integer> pasivasPorNivel = new HashMap<>();
        Map<Integer, Integer> nivelesReales = new HashMap<>();

        this.asignarNiveles(nivelesReales, pasivasPorNivel);
        this.asignarPosiciones(nivelesReales, pasivasPorNivel, posiciones);
    }

    /**
     * Le asigna un nivel a cada pasiva dependiendo de la distancia a la que se encuentren del origen.
     * Si es hijo directo del origen, es nivel 1, por ejemplo.
     *
     * @param niveles         Map que guarda ID, nivel asignado.
     * @param pasivasPorNivel Mapa que guarda nivel, cantidad de pasivas por nivel.
     */
    private void asignarNiveles(Map<Integer, Integer> niveles, Map<Integer, Integer> pasivasPorNivel) {
        for (int id = 1; id <= 20; id++) {
            Pasiva p = arbolLogico.getPasivaPorId(id);
            if (p != null) {
                int nivel = 0;
                if (id != 1) {
                    Heuristica<Pasiva> h = new HeuristicaArbol<>();
                    BuscadorCamino<Pasiva> buscador = new BuscadorCamino<>(h);
                    Lista<Pasiva> camino = buscador.buscarCamino(arbolLogico.getPasivaPorId(1), p, arbolLogico.getGrafo());
                    if (camino != null) {
                        nivel = camino.tamanio() - 1;
                    }
                }

                niveles.put(id, nivel);
                pasivasPorNivel.put(nivel, pasivasPorNivel.getOrDefault(nivel, 0) + 1);
            }
        }
    }

    /**
     * Le asigna una posición a cada pasiva, basandose en su nivel y en la cantidad de pasivas que están
     * en su mismo nivel para lograr que los nodos se repartan equitativamente.
     *
     * @param niveles         Map que contiene ID, nivel asignado.
     * @param pasivasPorNivel Map que contiene nivel, cantidad de pasivas en el nivel.
     * @param posiciones      Map que guardará ID, posicion (X, Y).
     */
    private void asignarPosiciones(Map<Integer, Integer> niveles, Map<Integer, Integer> pasivasPorNivel, Map<Integer, javafx.geometry.Point2D> posiciones) {
        Map<Integer, Integer> indiceActualNivel = new HashMap<>();
        for (int id = 1; id <= 20; id++) {
            Pasiva p = arbolLogico.getPasivaPorId(id);
            if (p != null) {
                int nivel = niveles.get(id);
                double y = 380 - (nivel * 75);

                int totalEnEsteNivel = pasivasPorNivel.get(nivel);
                int indice = indiceActualNivel.getOrDefault(nivel, 0);
                indiceActualNivel.put(nivel, indice + 1);

                double anchoLienzo = 850;
                double x = (anchoLienzo / (totalEnEsteNivel + 1)) * (indice + 1);

                posiciones.put(id, new javafx.geometry.Point2D(x, y));
            }
        }
    }

    /**
     * Dibuja las aristas del arbol, conectando con una linea a aquellos nodos que se encuentren conectados
     * lógicamente en la memoria.
     *
     * @param posiciones Map que guarda ID, posicion (X, Y).
     */
    private void dibujarAristas(Map<Integer, javafx.geometry.Point2D> posiciones) {
        for (int id = 1; id <= 20; id++) {
            Pasiva p = arbolLogico.getPasivaPorId(id);
            if (p != null) {
                javafx.geometry.Point2D posOrigen = posiciones.get(id);

                java.util.Map<Pasiva, Integer> vecinos = arbolLogico.getGrafo().obtenerAdyacentes(p);

                for (Pasiva vecino : vecinos.keySet()) {
                    if (vecino.getId() <= p.getId()) continue;

                    javafx.geometry.Point2D posDestino = posiciones.get(vecino.getId());
                    if (posDestino != null) {
                        Line linea = new Line(posOrigen.getX(), posOrigen.getY(), posDestino.getX(), posDestino.getY());

                        if (arbolLogico.getPasivasAdquiridas().contiene(p) && arbolLogico.getPasivasAdquiridas().contiene(vecino)) {
                            linea.setStroke(obtenerColorAtributo(p.getAtributo(), true));
                            linea.setStrokeWidth(3.0);
                        } else {
                            linea.setStroke(Color.web("#14191b"));
                            linea.setStrokeWidth(1.5);
                        }
                        lienzoGrafo.getChildren().add(linea);
                    }
                }
            }
        }
    }

    /**
     * Dibuja los nodos en la pantalla.
     *
     * @param posiciones Map que guarda ID, posicion (X, Y).
     */
    private void dibujarNodos(Map<Integer, javafx.geometry.Point2D> posiciones) {
        posiciones.forEach((id, pos) -> {
            Pasiva p = arbolLogico.getPasivaPorId(id);
            if (p != null) {
                Circle nodoVisual = crearPasivaInteractiva(p, pos.getX(), pos.getY());
                lienzoGrafo.getChildren().add(nodoVisual);
            }
        });
    }

    /**
     * Crea el círculo gráfico que representa una pasiva, asignandole funcionalidades en cuanto son clickeados.
     *
     * @param p Pasiva que será graficada
     * @param x Posicion X de la pasiva
     * @param y Posición Y de la pasiva
     * @return El círculo graficado con sus funcionalidades
     */
    private Circle crearPasivaInteractiva(Pasiva p, double x, double y) {
        Circle nodoVisual = new Circle(x, y, 15);
        boolean yaAdquirida = arbolLogico.getPasivasAdquiridas().contiene(p);


        if (p.getId() == 1) {
            nodoVisual.setFill(Color.web("#14191b"));
            nodoVisual.setStroke(Color.WHITE);
        } else {
            nodoVisual.setFill(obtenerColorAtributo(p.getAtributo(), yaAdquirida));
            nodoVisual.setStroke(obtenerColorBorde(p.getAtributo(), yaAdquirida));
        }
        nodoVisual.setStrokeWidth(2.5);

        nodoVisual.setOnMouseEntered(e -> nodoVisual.setRadius(18));
        nodoVisual.setOnMouseExited(e -> nodoVisual.setRadius(15));

        nodoVisual.setOnMouseClicked(e -> {
            pasivaSeleccionada = p;

            javafx.application.Platform.runLater(() -> {
                txtFlowDetalle.getChildren().clear();

                javafx.scene.text.Text txtNombre = new javafx.scene.text.Text(p.getNombre().toUpperCase() + "\n\n");
                txtNombre.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 16));
                txtNombre.setFill(Color.WHITE);

                javafx.scene.text.Text txtDesc = new javafx.scene.text.Text(p.getDescripcion());
                txtDesc.setFont(new javafx.scene.text.Font("Arial", 13));
                txtDesc.setFill(Color.web("#e0e0e0"));

                txtFlowDetalle.getChildren().addAll(txtNombre, txtDesc);

                txtFlowDetalle.layout();
                panelInfoInferior.layout();
            });
            if (e.getClickCount() == 3) {
                if (arbolLogico.getPasivasAdquiridas().contiene(p)) {
                    personaje.olvidarHabilidad(p.getId());
                    refrescarPantalla();
                }
            }
            if (e.getClickCount() == 2) {
                if (!arbolLogico.getPasivasAdquiridas().contiene(p)) {
                    personaje.aprenderHabilidad(p.getId());
                    refrescarPantalla();
                }
            }

        });

        return nodoVisual;
    }

    /**
     * Devuelve un color dependiendo del atributo ingresado por parametro, y de si está adquirida o no.
     * DAÑO: Rojo
     * VIDA: Verde
     * MANÁ: Azul
     * PROTECCIÓN: Amarillo
     * CUALQUIER OTRO: Gris
     * NULL = Blanco
     *
     * @param atributo  Atributo a ser evaluado
     * @param adquirida Boolean que dice si está adquirida o no la pasiva
     * @return El color seleccionado
     */
    private Color obtenerColorAtributo(TipoAtributo atributo, boolean adquirida) {
        if (atributo == null) return Color.WHITE;

        switch (atributo) {
            case DANIO:
                return adquirida ? Color.web("#b13c3c") : Color.web("#3d1a1a");
            case VIDA:
                return adquirida ? Color.web("#278545") : Color.web("#142d1b");
            case MANA:
                return adquirida ? Color.web("#2463bf") : Color.web("#14223b");
            case PROTECCION:
                return adquirida ? Color.web("#cc9a06") : Color.web("#3a2f10");
            default:
                return Color.GRAY;
        }
    }

    /**
     * Devuelve un color para el borde dependiendo del atributo ingresado por parametro, y de si está adquirida o no.
     * DAÑO: Rojo
     * VIDA: Verde
     * MANÁ: Azul
     * PROTECCIÓN: Amarillo
     * CUALQUIER OTRO: Gris
     * NULL = Gris
     *
     * @param atributo  Atributo a ser evaluado
     * @param adquirida Boolean que dice si está adquirida o no la pasiva
     * @return El color seleccionado
     */
    private Color obtenerColorBorde(TipoAtributo atributo, boolean adquirida) {
        if (atributo == null) return Color.web("#55666a");

        switch (atributo) {
            case DANIO:
                return adquirida ? Color.web("#ff8888") : Color.web("#663333");
            case VIDA:
                return adquirida ? Color.web("#77dd77") : Color.web("#224d2a");
            case MANA:
                return adquirida ? Color.web("#88b5ff") : Color.web("#22375c");
            case PROTECCION:
                return adquirida ? Color.web("#ffdf88") : Color.web("#5c4b1d");
            default:
                return Color.web("#55666a");
        }
    }

}