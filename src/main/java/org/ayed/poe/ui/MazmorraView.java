package org.ayed.poe.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.ayed.poe.juego.Juego;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.juego.ResultadoOperacion;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.mazmorra.TipoTerreno;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.objetos.Arma;
import org.ayed.poe.objetos.Armadura;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.iterador.Iterador;
import org.ayed.poe.ui.resourceManagers.SpriteManager;

public class MazmorraView {

    private Juego juego;
    private Stage stage;
    private GridPane panel;
    private final int TAMANIO_CASILLERO = 43;
    private boolean mostrarSpriteAtaque = false;
    private Lista<Casillero> areaDeAtaque;
    private BorderPane root;
    private StackPane sceneRoot;
    private HBox barraStatus;
    private final Runnable goToEscondite;
    private final Runnable reiniciarPartida;

    // --- Constantes y variables para el Inventario ---
    private VBox panelInventarioDerecho;
    private static final int CELL_SIZE = 32;
    private static final int GAP = 2;
    private static final Color COLOR_VACIO = Color.rgb(40, 40, 40);
    private static final Color COLOR_NORMAL = Color.rgb(180, 180, 180);
    private static final Color COLOR_MAGICO = Color.rgb(80, 130, 200);
    private static final Color COLOR_RARO = Color.rgb(200, 180, 60);
    private static final Color COLOR_UNICO = Color.rgb(200, 100, 30);
    private static final Color COLOR_SELECCIONADO = Color.rgb(0, 210, 210);

    private Item itemSeleccionado = null;
    private Personaje.Slot slotOrigen = null;


    public MazmorraView(Stage stage, Juego juego, Runnable goToEscondite, Runnable reiniciarPartida) {
        this.goToEscondite = goToEscondite;
        this.reiniciarPartida = reiniciarPartida;
        this.stage = stage;
        this.juego = juego;
        this.panel = new GridPane();
        this.panel.setAlignment(Pos.CENTER);
        this.areaDeAtaque = new Lista<>();
        this.root = new BorderPane();
        this.barraStatus = createStatusBar();
        root.setTop(barraStatus);

        this.panelInventarioDerecho = new VBox(20);
        this.panelInventarioDerecho.setAlignment(Pos.TOP_CENTER);
        this.panelInventarioDerecho.setPadding(new Insets(0, 20, 0, 0));

        HBox centerContainer = new HBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setBackground(new Background(new BackgroundFill(Color.DARKSLATEGRAY, CornerRadii.EMPTY, Insets.EMPTY)));
        
        VBox glossary = crearGlosario();
        
        centerContainer.getChildren().addAll(glossary, panel, panelInventarioDerecho);
        root.setCenter(centerContainer);

        this.sceneRoot = new StackPane(root);

        actualizarAreaDeAtaque();
        actualizarVista();
    }


    /**
     * Crea la escena principal y procesa los inputs
     */
    public Scene createScene() {
        Scene scene = new Scene(sceneRoot);
        scene.setOnKeyPressed(event -> {
            if (!juego.getJugador().estaVivo()) return;
            Personaje jugador = juego.getJugador();
            switch (event.getCode()) {
                case W:
                    juego.procesarMovimientoDelJugador('w');
                    juego.procesarTurnoDeMonstruos();
                    juego.activarSalida();
                    break;
                case S:
                    juego.procesarMovimientoDelJugador('s');
                    juego.procesarTurnoDeMonstruos();
                    juego.activarSalida();
                    break;
                case A:
                    juego.procesarMovimientoDelJugador('a');
                    juego.procesarTurnoDeMonstruos();
                    juego.activarSalida();
                    break;
                case D:
                    juego.procesarMovimientoDelJugador('d');
                    juego.procesarTurnoDeMonstruos();
                    juego.activarSalida();
                    break;
                case I:
                    jugador.setDireccion(Direccion.NORTE);
                    break;
                case K:
                    jugador.setDireccion(Direccion.SUR);
                    break;
                case J:
                    jugador.setDireccion(Direccion.OESTE);
                    break;
                case L:
                    jugador.setDireccion(Direccion.ESTE);
                    break;
                case F:
                    juego.procesarAtaqueDelJugador();
                    juego.procesarTurnoDeMonstruos();
                    animarAtaque();
                    break;
                case E:
                    if (jugador.getCasilleroActual().tieneLoot()) {
                        try {
                            jugador.getInventario().colocarItem(jugador.getCasilleroActual().getLoot());
                            jugador.getCasilleroActual().setLoot(null);
                        } catch (Exception e) {
                            System.out.println("No hay espacio disponible en el inventario");
                        }
                    }
                default:
                    break;
            }
            actualizarAreaDeAtaque();
            actualizarVista();
        });

        return scene;
    }

    /**
     * Cambia la imagen del personaje por la de ataque según el arma
     */
    private void animarAtaque() {
        Personaje jugador = juego.getJugador();
        if(jugador.getArmaEquipada() == null) return;
        
        if(jugador.getArmaEquipada().getTipoArma() != TipoArma.VARITA) {
            mostrarSpriteAtaque = true;
            actualizarVista();
            PauseTransition pausa = new PauseTransition(Duration.seconds(0.3));
            pausa.setOnFinished(e -> {
                mostrarSpriteAtaque = false;
                actualizarVista();
            });
            pausa.play();
        } else if (jugador.getArmaEquipada().getTipoArma() == TipoArma.VARITA && jugador.getManaActual() >= 3 ) {
            mostrarSpriteAtaque = true;
            actualizarVista();
            PauseTransition pausa = new PauseTransition(Duration.seconds(0.3));
            pausa.setOnFinished(e -> {
                mostrarSpriteAtaque = false;
                actualizarVista();
            });
            pausa.play();
        }
    }

    /**
     * Crea la barra de estadistica
     */
    private HBox createStatusBar() {
        HBox barraStatus = new HBox(20);
        barraStatus.setPadding(new Insets(10));
        barraStatus.setAlignment(Pos.CENTER);
        barraStatus.setBackground(new Background(new BackgroundFill(Color.rgb(20, 20, 20), CornerRadii.EMPTY, Insets.EMPTY)));
        return barraStatus;
    }

    /**
     * Actualiza la visual de las barras de estadistica
     */
    private void actualizarBarraEstadisticas() {
        barraStatus.getChildren().clear();
        Personaje jugador = juego.getJugador();

        Label etiquetaNivel = new Label("Nivel: " + jugador.getNivel());
        etiquetaNivel.setFont(new Font("Arial", 18));
        etiquetaNivel.setTextFill(Color.WHITE);

        VBox healthBox = createStatBar("Vida", jugador.getVidaActual(), jugador.getVidaMaxima(), Color.RED);
        VBox manaBox = createStatBar("Maná", jugador.getManaActual(), jugador.getManaMaximo(), Color.BLUE);

        Button btnEscondite = new Button("Ir al escondite");
        btnEscondite.setOnAction(e -> goToEscondite.run());

        Button btnSalir = new Button("Salir del juego");
        btnSalir.setOnAction(e -> System.exit(0));

        barraStatus.getChildren().addAll(etiquetaNivel, healthBox, manaBox, btnEscondite, btnSalir);
    }

    /**
     * crea la visual de las barras de estadistica.
     *
     * @param name nombre de la estadistica
     * @param currentValue valor actual de la estadistica
     * @param maxValue valor maximo de la estadistica
     * @param color color de la barra de la estadistica
     * @return VBox con la visual de la barra de estadistica
     */
    private VBox createStatBar(String name, int currentValue, int maxValue, Color color) {
        VBox cajaEstadisticas = new VBox(5);
        cajaEstadisticas.setAlignment(Pos.CENTER_LEFT);

        Label etiqueta = new Label(name + ": " + currentValue + " / " + maxValue);
        etiqueta.setFont(new Font("Arial", 16));
        etiqueta.setTextFill(Color.WHITE);

        ProgressBar progressBar = new ProgressBar(maxValue > 0 ? (double) currentValue / maxValue : 0);
        progressBar.setStyle("-fx-accent: " + toHex(color) + ";");
        progressBar.setPrefWidth(200);

        cajaEstadisticas.getChildren().addAll(etiqueta, progressBar);
        return cajaEstadisticas;
    }

    /**
     * convierte un color en hexadecimal
     *
     * @param color color a convertir
     * @return color en hexadecimal
     */
    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    /**
     * crea el glosario de las casillas del juego
     */
    private VBox crearGlosario() {
        VBox glosario = new VBox(10);
        glosario.setAlignment(Pos.CENTER_LEFT);
        glosario.setPadding(new Insets(20));

        glosario.getChildren().add(crearEntradaGlosario("M", "Monstruo", Color.PURPLE));
        glosario.getChildren().add(crearEntradaGlosario(" ", "Pared", Color.BLACK));
        glosario.getChildren().add(crearEntradaGlosario("C", "Congelado", Color.LIGHTBLUE));
        glosario.getChildren().add(crearEntradaGlosario("E", "Eléctrico", Color.YELLOW));
        glosario.getChildren().add(crearEntradaGlosario("I", "Incendiado", Color.ORANGE));
        glosario.getChildren().add(crearEntradaGlosario("P", "Entrada", Color.WHITE));
        glosario.getChildren().add(crearEntradaGlosario("S", "Salida", Color.GREEN));
        glosario.getChildren().add(crearEntradaGlosario(" ", "Ataque", Color.RED.interpolate(Color.GRAY, 0.5)));

        Region separator = new Region();
        separator.setPrefHeight(20);
        glosario.getChildren().add(separator);
        Label controlesTitulo = new Label("Controles");
        controlesTitulo.setFont(new Font("Arial", 18));
        controlesTitulo.setTextFill(Color.WHITE);

        GridPane teclado = new GridPane();
        teclado.setHgap(5);
        teclado.setVgap(5);
        teclado.setAlignment(Pos.CENTER_LEFT);

        teclado.add(crearCajaTecla("W", "Arriba"), 1, 0);
        teclado.add(crearCajaTecla("A", "Izq"), 0, 1);
        teclado.add(crearCajaTecla("S", "Abajo"), 1, 1);
        teclado.add(crearCajaTecla("D", "Der"), 2, 1);

        teclado.add(crearCajaTecla("I", "Norte"), 1, 2);
        teclado.add(crearCajaTecla("J", "Oeste"), 0, 3);
        teclado.add(crearCajaTecla("K", "Sur"), 1, 3);
        teclado.add(crearCajaTecla("L", "Este"), 2, 3);

        HBox acciones = new HBox(10);
        acciones.setAlignment(Pos.CENTER_LEFT);
        acciones.getChildren().addAll(
                crearCajaTecla("F", "Atacar"),
                crearCajaTecla("E", "Loot")
        );

        glosario.getChildren().addAll(controlesTitulo, teclado, acciones);
        return glosario;
    }


    /**
     * Crea el glosario de inputs del jugador
     *
     * @param symbol simbolo del input
     * @param description descripcion del input
     * @param color color
     * @return glosario de inputs del jugador
     */
    private HBox crearEntradaGlosario(String symbol, String description, Color color) {
        HBox entrada = new HBox(10);
        entrada.setAlignment(Pos.CENTER_LEFT);

        Label etiquetaSimbolo = new Label(symbol);
        etiquetaSimbolo.setPrefSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
        etiquetaSimbolo.setAlignment(Pos.CENTER);
        etiquetaSimbolo.setFont(new Font("Arial", TAMANIO_CASILLERO / 1.5));
        etiquetaSimbolo.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
        etiquetaSimbolo.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        etiquetaSimbolo.setTextFill(Color.BLACK);

        Label etiquetaDescripcion = new Label(description);
        etiquetaDescripcion.setFont(new Font("Arial", 16));
        etiquetaDescripcion.setTextFill(Color.WHITE);

        entrada.getChildren().addAll(etiquetaSimbolo, etiquetaDescripcion);
        return entrada;
    }


    /**
     * Crea una caja de teclado con su diseño y descripción
     *
     * @param key tecla del teclado
     * @param desc descripción de la tecla
     * @return caja de teclado con su diseño y descripción
     */
    private VBox crearCajaTecla(String key, String desc) {
        VBox caja = new VBox(3);
        caja.setAlignment(Pos.CENTER);

        Label etiquetaTecla = new Label(key);
        etiquetaTecla.setPrefSize(35, 35);
        etiquetaTecla.setAlignment(Pos.CENTER);
        etiquetaTecla.setFont(new Font("Arial", 14));
        etiquetaTecla.setTextFill(Color.WHITE);
        etiquetaTecla.setBackground(new Background(new BackgroundFill(Color.DARKGRAY, new CornerRadii(5), Insets.EMPTY)));
        etiquetaTecla.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, new CornerRadii(5), BorderWidths.DEFAULT)));

        Label etiquetaDescripcion = new Label(desc);
        etiquetaDescripcion.setFont(new Font("Arial", 10));
        etiquetaDescripcion.setTextFill(Color.WHITE);

        caja.getChildren().addAll(etiquetaTecla, etiquetaDescripcion);
        return caja;
    }


    /**
     * Actualiza el área de ataque del jugador según el arma equipada y su dirección
     */
    private void actualizarAreaDeAtaque() {
        Personaje jugador = juego.getJugador();
        if (jugador.getArmaEquipada() != null) {
            this.areaDeAtaque = juego.getMazmorraActual().obtenerCasillerosAfectados(
                    jugador.getCasilleroActual(),
                    jugador.getDireccion(),
                    jugador.getArmaEquipada().getTipoArma()
            );
        }
    }


    /**
     * Muestra el overlay de muerte del jugador con dos botones, salir y reiniciar
     */
    private void mostrarOverlayMuerte() {
        if (sceneRoot.getChildren().size() > 1) return;

        VBox overlay = new VBox(30);
        overlay.setAlignment(Pos.CENTER);
        overlay.setBackground(new Background(new BackgroundFill(Color.rgb(0, 0, 0, 0.75), CornerRadii.EMPTY, Insets.EMPTY)));

        Label titulo = new Label("MORISTE");
        titulo.setFont(new Font("Arial", 80));
        titulo.setTextFill(Color.RED);

        Button btnReiniciar = new Button("Reiniciar partida");
        btnReiniciar.setStyle("-fx-font-size: 18px; -fx-padding: 10 20;");
        btnReiniciar.setOnAction(e -> reiniciarPartida.run());

        Button btnSalir = new Button("Salir del juego");
        btnSalir.setStyle("-fx-font-size: 18px; -fx-padding: 10 20;");
        btnSalir.setOnAction(e -> System.exit(0));

        overlay.getChildren().addAll(titulo, btnReiniciar, btnSalir);
        sceneRoot.getChildren().add(overlay);
    }


    /**
     * Actualiza la vista del juego actualizando todos sus elementos y dándole su color a cada casilla
     */
    private void actualizarVista() {
        actualizarBarraEstadisticas();
        actualizarPanelInventarioDerecho();
        
        panel.getChildren().clear();
        Mazmorra mazmorra = juego.getMazmorraActual();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 20; j++) {
                Casillero casillero = mazmorra.obtenerCasillero(i, j);
                Color color;

                if (casillero.getTerreno() == TipoTerreno.PARED) {
                    color = Color.BLACK;
                } else {
                    color = switch (casillero.getEfecto()) {
                        case CONGELADA -> Color.LIGHTBLUE;
                        case ELECTRIFICADA -> Color.YELLOW;
                        case INCENDIADA -> Color.ORANGE;
                        default -> Color.GRAY;
                    };
                }

                if (casillero.estaOcupado()) {
                    if (casillero.getOcupante() instanceof Monstruo) {
                        color = Color.PURPLE;
                    } else if (casillero.getOcupante() instanceof Personaje) {
                        color = Color.WHITE;
                    }
                } else if (casillero.isEsEntrada()) {
                    color = Color.WHITE;
                } else if (casillero.isEsSalida()) {
                    color = Color.GREEN;
                }

                for (Iterador<Casillero> it = areaDeAtaque.iterador(); it.haySiguiente(); it.siguiente()) {
                    if (it.dato() == casillero && casillero.getTerreno() != TipoTerreno.PARED) {
                        color = color.interpolate(Color.RED, 0.5);
                    }
                }

                if (casillero.getOcupante() instanceof Personaje && juego.getJugador().getArmaEquipada() != null) {
                    ImageView imageView = new ImageView(
                            SpriteManager.obtenerSprite(
                                    juego.getJugador().getArmaEquipada().getTipoArma(),
                                    mostrarSpriteAtaque
                            )
                    );
                    imageView.setFitWidth(TAMANIO_CASILLERO);
                    imageView.setFitHeight(TAMANIO_CASILLERO);

                    StackPane baldosa = new StackPane();
                    baldosa.setMinSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    baldosa.setMaxSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    baldosa.setPrefSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    baldosa.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
                    baldosa.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
                    baldosa.getChildren().add(imageView);
                    panel.add(baldosa, j, i);
                } else {
                    Label etiquetaCasillero = new Label(casillero.toString());
                    etiquetaCasillero.setMinSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    etiquetaCasillero.setMaxSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    etiquetaCasillero.setPrefSize(TAMANIO_CASILLERO, TAMANIO_CASILLERO);
                    etiquetaCasillero.setAlignment(Pos.CENTER);
                    etiquetaCasillero.setFont(new Font("Arial", TAMANIO_CASILLERO / 1.5));
                    etiquetaCasillero.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
                    etiquetaCasillero.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
                    etiquetaCasillero.setTextFill(Color.BLACK);
                    panel.add(etiquetaCasillero, j, i);
                }
            }
        }

        if (!juego.getJugador().estaVivo()) {
            mostrarOverlayMuerte();
        }
    }


    /**
     * Actualiza el panel derecho con los elementos del inventario del jugador
     */
    private void actualizarPanelInventarioDerecho() {
        panelInventarioDerecho.getChildren().clear();
        Personaje jugador = juego.getJugador();

        Label lblEquipados = new Label("Equipados");
        lblEquipados.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblEquipados.setTextFill(Color.WHITE);

        Label lblMochila = new Label("Inventario");
        lblMochila.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblMochila.setTextFill(Color.WHITE);

        panelInventarioDerecho.getChildren().addAll(
                lblEquipados,
                buildSilueta(jugador),
                lblMochila,
                buildGrid(jugador.getInventario())
        );
    }


    /**
     * Limpia la selección actual del inventario del jugador
     */
    private void clearSelection() {
        itemSeleccionado = null;
        slotOrigen = null;
    }

    /**
     * Interacción de un click con un item del inventario, selecciona el item y su origen.
     *
     * @param item item del inventario que se ha hecho click
     */
    private void onItemClick(Item item) {
        if (itemSeleccionado == item) {
            clearSelection();
        } else {
            clearSelection();
            itemSeleccionado = item;
        }
        actualizarVista();
    }

    /**
     * Interacción de un click con un slot del personaje, selecciona el item y su origen.
     *
     * @param slot slot del personaje que se ha hecho click
     * @param item item del slot del personaje que se ha hecho click
     */
    private void onSlotClick(Personaje.Slot slot, Item item) {
        if (itemSeleccionado == item) {
            clearSelection();
        } else {
            clearSelection();
            itemSeleccionado = item;
            slotOrigen = slot;
        }
        actualizarVista();
    }

    /**
     * Interacción del doble click en un slot del personaje, mueve el item equipado al inventario si hay espacio
     *
     * @param slot slot del personaje que se ha hecho doble click
     */
    private void onSlotDobleClick(Personaje.Slot slot) {
        ResultadoOperacion resultado = juego.moverDesdeEquipados(true, slot);
        if (resultado == ResultadoOperacion.OPERACION_EXITOSA) clearSelection();
        actualizarVista();
    }

    /**
     * Interacción de un click con un slot vacío del personaje, mueve el item seleccionado desde su origen al slot vacío
     *
     * @param slot slot del personaje que se ha hecho click
     */
    private void onSlotVacioClick(Personaje.Slot slot) {
        if (itemSeleccionado == null || slotOrigen != null) return;
        ResultadoOperacion resultado = juego.moverDesdeInvAEquipados(true, slot, itemSeleccionado);
        if (resultado == ResultadoOperacion.OPERACION_EXITOSA) clearSelection();
        actualizarVista();
    }
    /**
     * Interacción de un click con una celda vacía del inventario, mueve el item seleccionado a la posición {x, y} de ser posible
     */
    private void onCeldaVaciaClick(int x, int y) {
        if (itemSeleccionado == null) return;

        ResultadoOperacion resultado;
        if (slotOrigen != null) {
            resultado = juego.moverDesdeEquipados(true, slotOrigen);
        } else {
            try {
                juego.getJugador().getInventario().moverItem(itemSeleccionado.getId(), x, y);
                resultado = ResultadoOperacion.OPERACION_EXITOSA;
            } catch (Exception e) {
                resultado = ResultadoOperacion.ERROR_NO_ESCONDITE;
            }
        }
        if (resultado == ResultadoOperacion.OPERACION_EXITOSA) clearSelection();
        actualizarVista();
    }

    /**
     * Construye la silueta del personaje con sus slots ocupados
     */
    private GridPane buildSilueta(Personaje jugador) {
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP);
        grid.setAlignment(Pos.CENTER);

        for (int i = 0; i < 5; i++) grid.getColumnConstraints().add(new ColumnConstraints(CELL_SIZE));
        for (int i = 0; i < 8; i++) grid.getRowConstraints().add(new RowConstraints(CELL_SIZE));

        agregarSlot(grid, "Casco",      Personaje.Slot.CASCO,      jugador.getCasco(),        1, 0, 2, 1);
        agregarSlot(grid, "Arma",       Personaje.Slot.ARMA,       jugador.getArmaEquipada(), 0, 1, 1, 2);
        agregarSlot(grid, "Peto",       Personaje.Slot.PETO,       jugador.getPeto(),         1, 1, 2, 2);
        agregarSlot(grid, "Guantes",    Personaje.Slot.GUANTES,    jugador.getGuantes(),      3, 1, 2, 1);
        agregarSlot(grid, "Pantalones", Personaje.Slot.PANTALONES, jugador.getPantalones(),   1, 3, 2, 4);
        agregarSlot(grid, "Botas",      Personaje.Slot.BOTAS,      jugador.getBotas(),        1, 7, 2, 1);

        return grid;
    }

    /**
     * Agrega un slot al gridPane con el nombre, slot, item, posición y dimensiones especificadas
     */
    private void agregarSlot(GridPane grid, String nombre, Personaje.Slot slot, Item item, int col, int row, int colSpan, int rowSpan) {
        boolean seleccionado = item != null && item == itemSeleccionado;
        Color color = seleccionado ? COLOR_SELECCIONADO : item != null ? colorPorRareza(item.getRareza()) : COLOR_VACIO;
        String texto = item != null ? nombreItem(item) : nombre;
        Color txtColor = item != null ? Color.WHITE : Color.rgb(120, 120, 120);

        Label box = new Label(texto);
        if (item != null) box.setTooltip(crearTooltip(item));
        box.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        box.setAlignment(Pos.CENTER);
        box.setFont(new Font("Arial", 9));
        box.setWrapText(true);
        box.setBackground(new Background(new BackgroundFill(color, new CornerRadii(3), Insets.EMPTY)));
        box.setBorder(new Border(new BorderStroke(Color.rgb(100, 100, 100), BorderStrokeStyle.SOLID, new CornerRadii(3), BorderWidths.DEFAULT)));
        box.setTextFill(txtColor);

        if (item != null) {
            final Item itemRef = item;
            box.setOnMouseClicked(e -> {
                if (e.getClickCount() >= 2) onSlotDobleClick(slot);
                else                        onSlotClick(slot, itemRef);
            });
        } else {
            box.setOnMouseClicked(e -> onSlotVacioClick(slot));
        }

        GridPane.setColumnSpan(box, colSpan);
        GridPane.setRowSpan(box, rowSpan);
        grid.add(box, col, row);
    }

    /**
     *  Crea el inventario visual con sus items.
     * @param inventario inventario que se quiere mostrar
     * @return gridPane con el inventario visualizado
     */
    private GridPane buildGrid(Inventario inventario) {
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP);
        grid.setAlignment(Pos.CENTER);

        int ancho = inventario.getAncho();
        int alto = inventario.getAlto();

        for (int i = 0; i < ancho; i++) grid.getColumnConstraints().add(new ColumnConstraints(CELL_SIZE));
        for (int i = 0; i < alto; i++)  grid.getRowConstraints().add(new RowConstraints(CELL_SIZE));

        boolean[][] renderizado = new boolean[ancho][alto];

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                final int cellX = x, cellY = y;
                Item item = inventario.obtenerItem(x, y);

                if (item == null) {
                    Label cell = createCell(COLOR_VACIO, "");
                    cell.setOnMouseClicked(e -> onCeldaVaciaClick(cellX, cellY));
                    grid.add(cell, x, y);
                } else if (!renderizado[x][y]) {
                    final Item itemRef = item;
                    boolean seleccionado = item == itemSeleccionado;
                    Color color = seleccionado ? COLOR_SELECCIONADO : colorPorRareza(item.getRareza());

                    Label cell = createCell(color, nombreItem(item));
                    cell.setTooltip(crearTooltip(item));
                    cell.setOnMouseClicked(e -> onItemClick(itemRef));

                    GridPane.setColumnSpan(cell, item.getAncho());
                    GridPane.setRowSpan(cell, item.getAlto());
                    grid.add(cell, x, y);

                    for (int dx = 0; dx < item.getAncho(); dx++) {
                        for (int dy = 0; dy < item.getAlto(); dy++) {
                            renderizado[x + dx][y + dy] = true;
                        }
                    }
                }
            }
        }
        return grid;
    }

    /**
     *  Diseño de una celda del inventario
     *
     *  @param color color de la celda
     *  @param text texto que se muestra en la celda
     *  @return celda con el diseño especificado
     */
    private Label createCell(Color color, String text) {
        Label cell = new Label(text);
        cell.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        cell.setAlignment(Pos.CENTER);
        cell.setFont(new Font("Arial", 10));
        cell.setBackground(new Background(new BackgroundFill(color, new CornerRadii(2), Insets.EMPTY)));
        cell.setBorder(new Border(new BorderStroke(Color.rgb(60, 60, 60), BorderStrokeStyle.SOLID, new CornerRadii(2), BorderWidths.DEFAULT)));
        cell.setTextFill(Color.WHITE);
        return cell;
    }

    /**
     * Devuelve el nombre del item pasado por parámetros
     *
     * @param item item del que se quiere obtener el nombre
     * @return nombre del item
     */
    private String nombreItem(Item item) {
        if (item instanceof Arma arma) {
            return switch (arma.getTipoArma()) {
                case ESPADA_LARGA -> "Espada";
                case MAZA         -> "Maza";
                case ARCO         -> "Arco";
                case VARITA       -> "Varita";
            };
        } else if (item instanceof Armadura armadura) {
            return switch (armadura.getTipoArmadura()) {
                case CASCO      -> "Casco";
                case PETO       -> "Peto";
                case GUANTES    -> "Guantes";
                case PANTALONES -> "Pant.";
                case BOTAS      -> "Botas";
            };
        }
        return "Item";
    }

    /**
     *  Devuelve el nombre de la rareza
     *
     *  @param rareza rareza del item
     *  @return nombre de la rareza
     */
    private String nombreRareza(int rareza) {
        return switch (rareza) {
            case 0  -> "Normal";
            case 1  -> "Mágico";
            case 2  -> "Raro";
            case 3  -> "Único";
            default -> "?";
        };
    }

    /**
     * Devuelve el color de la rareza
     * @param rareza rareza del item
     * @return color de la rareza
     */
    private Color colorPorRareza(int rareza) {
        return switch (rareza) {
            case 0  -> COLOR_NORMAL;
            case 1  -> COLOR_MAGICO;
            case 2  -> COLOR_RARO;
            case 3  -> COLOR_UNICO;
            default -> COLOR_NORMAL;
        };
    }
    /**
     * Crea el tooltip del item pasado por parámetros
     * @param item item del que se quiere obtener el tooltip
     * @return tooltip del item
     */
    private Tooltip crearTooltip(Item item) {
        StringBuilder sb = new StringBuilder();
        sb.append(nombreItem(item)).append("\n");
        if (item instanceof Arma arma) {
            sb.append("Daño: ").append(arma.getDanio()).append("\n");
        } else if (item instanceof Armadura armadura) {
            sb.append("Protección: ").append(armadura.getDefensa()).append("\n");
        }
        sb.append("Rareza: ").append(nombreRareza(item.getRareza()));

        Tooltip tooltip = new Tooltip(sb.toString());
        tooltip.setFont(new Font("Arial", 12));
        return tooltip;
    }


}
