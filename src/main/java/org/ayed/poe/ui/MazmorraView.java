package org.ayed.poe.ui;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.ayed.poe.Juego;
import org.ayed.poe.mazmorra.Casillero;
import org.ayed.poe.mazmorra.Direccion;
import org.ayed.poe.mazmorra.Mazmorra;
import org.ayed.poe.mazmorra.TipoTerreno;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.entidad.Monstruo;
import org.ayed.poe.objetos.TipoArma;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.iterador.Iterador;
import org.ayed.poe.ui.resourceManagers.SpriteManager;

public class MazmorraView {

    private Juego juego;
    private Stage stage;
    private GridPane panel;
    private final int TAMANIO_BALDOSA = 43;
    private boolean mostrarSpriteAtaque = false;
    private Lista<Casillero> areaDeAtaque;
    private BorderPane root;
    private StackPane sceneRoot;
    private HBox barraStatus;
    private final Runnable goToEscondite;
    private final Runnable reiniciarPartida;
    /**
     * Constructor.Inicializa una nueva vista para la Mazmorra.
     * Configura la disposición de los contenedores y diseño del escenario base.
     *
     * @param stage Ventana principal de JavaFX.
     * @param juego Instancia lógica del motor del juego.
     * @param goToEscondite navega al escondite.
     * @param reiniciarPartida Vuelve al inicio del juego.
     */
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

        HBox centerContainer = new HBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setBackground(new Background(new BackgroundFill(Color.DARKSLATEGRAY, CornerRadii.EMPTY, Insets.EMPTY)));
        VBox glossary = crearGlosario();
        centerContainer.getChildren().addAll(glossary, panel);
        root.setCenter(centerContainer);

        this.sceneRoot = new StackPane(root);

        actualizarAreaDeAtaque();
        actualizarVista();
    }

    /**
     * Presenta la escena de la mazmorra junto con el control de eventos de teclado.
     * W, A, S, D:Mueven al personaje y evalúan las condiciones de salida.
     * I, K, J, L: Rotan la dirección de la mirada del jugador (Norte, Sur, Oeste, Este)
     * F:Ejecuta el ataque del personaje e inicia la animación visual.
     * E: Recoge el botín o loot disponible en el suelo si hay espacio disponible en el inventario.
     *
     * @return La escena configurada.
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
                            System.out.println(jugador.getInventario());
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
     * Simula visualmente la acción de ataque.
     */
    private void animarAtaque() {
        Personaje jugador = juego.getJugador();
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

    private HBox createStatusBar() {
        HBox barraStatus = new HBox(20);
        barraStatus.setPadding(new Insets(10));
        barraStatus.setAlignment(Pos.CENTER);
        barraStatus.setBackground(new Background(new BackgroundFill(Color.rgb(20, 20, 20), CornerRadii.EMPTY, Insets.EMPTY)));
        return barraStatus;
    }
    /**
     * Actualiza las barras del estado de Vida, Maná, Nivel actual
     * junto a los botones de la navegación de escenas.
     */
    private void actualizarStatusBar() {
        barraStatus.getChildren().clear();
        Personaje jugador = juego.getJugador();

        // Level
        Label etiquetaNivel = new Label("Nivel: " + jugador.getNivel());
        etiquetaNivel.setFont(new Font("Arial", 18));
        etiquetaNivel.setTextFill(Color.WHITE);

        // Health Bar
        VBox healthBox = createStatBar("Vida", jugador.getVidaActual(), jugador.getVidaMaxima(), Color.RED);

        // Mana Bar
        VBox manaBox = createStatBar("Maná", jugador.getManaActual(), jugador.getManaMaximo(), Color.BLUE);

        Button btnEscondite = new Button("Ir al escondite");
        btnEscondite.setOnAction(e -> goToEscondite.run());

        Button btnSalir = new Button("Salir del juego");
        btnSalir.setOnAction(e -> System.exit(0));

        barraStatus.getChildren().addAll(etiquetaNivel, healthBox, manaBox, btnEscondite, btnSalir);
    }
    /**
     * Fabrica una barra de progreso genérico con texto.
     *
     * @param name Nombre de la estadística a mostrar.
     * @param currentValue Valor numérico actual de la entidad.
     * @param maxValue Valor de tope máximo para calcular el porcentaje.
     * @param color Tonalidad que tomará el componente visual.
     * @return Contenedor vertical VBox armado con la barra de progreso.
     */
    private VBox createStatBar(String name, int currentValue, int maxValue, Color color) {
        VBox cajaEstadisticas = new VBox(5);
        cajaEstadisticas.setAlignment(Pos.CENTER_LEFT);

        Label etiqueta = new Label(name + ": " + currentValue + " / " + maxValue);
        etiqueta.setFont(new Font("Arial", 16));
        etiqueta.setTextFill(Color.WHITE);

        ProgressBar progressBar = new ProgressBar((double) currentValue / maxValue);
        progressBar.setStyle("-fx-accent: " + toHex(color) + ";");
        progressBar.setPrefWidth(200);

        cajaEstadisticas.getChildren().addAll(etiqueta, progressBar);
        return cajaEstadisticas;
    }
    /**
     * Convierte un objeto color a su codificación Web Hexadecimal (formato #RRGGBB).
     *
     * @param color El color de entrada.
     * @return String con el código hexadecimal representativo.
     */
    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }
    /**
     * Construye el panel informativo en el lateral izquierdo (Glosario y Guía de Controles).
     * Mapea simbologías cromáticas del mapa y el layout visual de las teclas asignadas.
     *
     * @return El panel estructurado para acoplarse al lateral de la pantalla.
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

        Label MovimientoTitulo = new Label("Movimiento");
        MovimientoTitulo.setFont(new Font("Arial", 12));
        MovimientoTitulo.setTextFill(Color.GRAY);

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
     * Construye una fila identificadora para el glosario gráfico de la mazmorra.
     *
     * @param symbol Carácter identificatorio que se dibuja en la baldosa del glosario.
     * @param description Texto explicativo del significado del casillero.
     * @param color Color de fondo representativo.
     * @return El contenedor horizontal HBox configurado.
     */
    private HBox crearEntradaGlosario(String symbol, String description, Color color) {
        HBox entrada = new HBox(10);
        entrada.setAlignment(Pos.CENTER_LEFT);

        Label etiquetaSimbolo = new Label(symbol);
        etiquetaSimbolo.setPrefSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
        etiquetaSimbolo.setAlignment(Pos.CENTER);
        etiquetaSimbolo.setFont(new Font("Arial", TAMANIO_BALDOSA / 1.5));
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
     * Genera una representación gráfica emulando una tecla de la computadora.
     *
     * @param key La letra o carácter de la tecla (ej. "W").
     * @param desc Breve descripción de la acción asociada (ej. "Arriba").
     * @return El componente visual VBox estructurado.
     */
    private VBox crearCajaTecla(String key, String desc) {
        VBox caja = new VBox(3);
        caja.setAlignment(Pos.CENTER);

        Label etiquetaTecla = new Label(key);
        etiquetaTecla.setPrefSize(35, 35);
        etiquetaTecla.setAlignment(Pos.CENTER);
        etiquetaTecla.setFont(new Font("Arial", 14));
        etiquetaTecla.setTextFill(Color.WHITE);
        etiquetaTecla.setBackground(new Background(
                new BackgroundFill(Color.DARKGRAY, new CornerRadii(5), Insets.EMPTY)
        ));
        etiquetaTecla.setBorder(new Border(new BorderStroke(
                Color.BLACK,
                BorderStrokeStyle.SOLID,
                new CornerRadii(5),
                BorderWidths.DEFAULT
        )));

        Label etiquetaDescripcion = new Label(desc);
        etiquetaDescripcion.setFont(new Font("Arial", 10));
        etiquetaDescripcion.setTextFill(Color.WHITE);

        caja.getChildren().addAll(etiquetaTecla, etiquetaDescripcion);

        return caja;
    }

    /**
     * Actualiza el areaDeAtaque con los casilleros del inventario que se ven influenciados 
     * por la orientación del jugador y su tipo de armamento equipado.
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
     * Presenta el fin del juego cuando los puntos de vida del personaje disminuyen a 0 o menos. 
     * Ofrece las opciones directas de reinicio de partida o salida definitiva.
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
     * Grafica la interfaz de la mazmorra actualizando baldosas y barras.
     * Recorre la matriz bidimensional fija de 20x20 calculando los estados cromáticos de:
     * El terreno base (Paredes vs Suelos), efectos elementales (Incendiado, Electrificado, Congelado),
     * entidades (personaje y monstruos), proyección de alcance del área de peligro para atacar.
     */
    private void actualizarVista() {

        actualizarStatusBar();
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

                if (casillero.getOcupante() instanceof Personaje) {

                    ImageView imageView = new ImageView(
                            SpriteManager.obtenerSprite(
                                    juego.getJugador()
                                            .getArmaEquipada()
                                            .getTipoArma(),
                                    mostrarSpriteAtaque
                            )
                    );

                    imageView.setFitWidth(TAMANIO_BALDOSA);
                    imageView.setFitHeight(TAMANIO_BALDOSA);
                    

                    StackPane baldosa = new StackPane();
                    baldosa.setMinSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
                    baldosa.setMaxSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
                    baldosa.setPrefSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);

                    baldosa.setBackground(new Background(
                            new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));

                    baldosa.setBorder(new Border(
                            new BorderStroke(Color.BLACK,
                                    BorderStrokeStyle.SOLID,
                                    CornerRadii.EMPTY,
                                    BorderWidths.DEFAULT)));

                    baldosa.getChildren().add(imageView);

                    panel.add(baldosa, j, i);

                } else {

                    Label etiquetaBaldosa = new Label(casillero.toString());
                    etiquetaBaldosa.setMinSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
                    etiquetaBaldosa.setMaxSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
                    etiquetaBaldosa.setPrefSize(TAMANIO_BALDOSA, TAMANIO_BALDOSA);
                    etiquetaBaldosa.setAlignment(Pos.CENTER);
                    etiquetaBaldosa.setFont(new Font("Arial", TAMANIO_BALDOSA / 1.5));
                    etiquetaBaldosa.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
                    etiquetaBaldosa.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
                    etiquetaBaldosa.setTextFill(Color.BLACK);

                    panel.add(etiquetaBaldosa, j, i);
                }
            }
        }

        if (!juego.getJugador().estaVivo()) {
            mostrarOverlayMuerte();
        }
    }
}
