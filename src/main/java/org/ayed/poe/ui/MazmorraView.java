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
    private final int TILE_SIZE = 43;
    private boolean mostrarSpriteAtaque = false;
    private Lista<Casillero> areaDeAtaque;
    private BorderPane root;
    private StackPane sceneRoot;
    private HBox statusBar;
    private final Runnable goToEscondite;
    private final Runnable reiniciarPartida;

    public MazmorraView(Stage stage, Juego juego, Runnable goToEscondite, Runnable reiniciarPartida) {
        this.goToEscondite = goToEscondite;
        this.reiniciarPartida = reiniciarPartida;
        this.stage = stage;
        this.juego = juego;
        this.panel = new GridPane();
        this.panel.setAlignment(Pos.CENTER);
        this.areaDeAtaque = new Lista<>();
        this.root = new BorderPane();
        this.statusBar = createStatusBar();
        root.setTop(statusBar);

        HBox centerContainer = new HBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setBackground(new Background(new BackgroundFill(Color.DARKSLATEGRAY, CornerRadii.EMPTY, Insets.EMPTY)));
        VBox glossary = createGlossary();
        centerContainer.getChildren().addAll(glossary, panel);
        root.setCenter(centerContainer);

        this.sceneRoot = new StackPane(root);

        actualizarAreaDeAtaque();
        actualizarVista();
    }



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
        HBox statusBar = new HBox(20);
        statusBar.setPadding(new Insets(10));
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setBackground(new Background(new BackgroundFill(Color.rgb(20, 20, 20), CornerRadii.EMPTY, Insets.EMPTY)));
        return statusBar;
    }

    private void actualizarStatusBar() {
        statusBar.getChildren().clear();
        Personaje jugador = juego.getJugador();

        // Level
        Label levelLabel = new Label("Nivel: " + jugador.getNivel());
        levelLabel.setFont(new Font("Arial", 18));
        levelLabel.setTextFill(Color.WHITE);

        // Health Bar
        VBox healthBox = createStatBar("Vida", jugador.getVidaActual(), jugador.getVidaMaxima(), Color.RED);

        // Mana Bar
        VBox manaBox = createStatBar("Maná", jugador.getManaActual(), jugador.getManaMaximo(), Color.BLUE);

        Button btnEscondite = new Button("Ir al escondite");
        btnEscondite.setOnAction(e -> goToEscondite.run());

        Button btnSalir = new Button("Salir del juego");
        btnSalir.setOnAction(e -> System.exit(0));

        statusBar.getChildren().addAll(levelLabel, healthBox, manaBox, btnEscondite, btnSalir);
    }

    private VBox createStatBar(String name, int currentValue, int maxValue, Color color) {
        VBox statBox = new VBox(5);
        statBox.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(name + ": " + currentValue + " / " + maxValue);
        label.setFont(new Font("Arial", 16));
        label.setTextFill(Color.WHITE);

        ProgressBar progressBar = new ProgressBar((double) currentValue / maxValue);
        progressBar.setStyle("-fx-accent: " + toHex(color) + ";");
        progressBar.setPrefWidth(200);

        statBox.getChildren().addAll(label, progressBar);
        return statBox;
    }

    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    private VBox createGlossary() {
        VBox glossary = new VBox(10);
        glossary.setAlignment(Pos.CENTER_LEFT);
        glossary.setPadding(new Insets(20));

        glossary.getChildren().add(createGlossaryEntry("M", "Monstruo", Color.PURPLE));
        glossary.getChildren().add(createGlossaryEntry(" ", "Pared", Color.BLACK));
        glossary.getChildren().add(createGlossaryEntry("C", "Congelado", Color.LIGHTBLUE));
        glossary.getChildren().add(createGlossaryEntry("E", "Eléctrico", Color.YELLOW));
        glossary.getChildren().add(createGlossaryEntry("I", "Incendiado", Color.ORANGE));
        glossary.getChildren().add(createGlossaryEntry("P", "Entrada", Color.WHITE));
        glossary.getChildren().add(createGlossaryEntry("S", "Salida", Color.GREEN));
        glossary.getChildren().add(createGlossaryEntry(" ", "Ataque", Color.RED.interpolate(Color.GRAY, 0.5)));


        return glossary;
    }

    private HBox createGlossaryEntry(String symbol, String description, Color color) {
        HBox entry = new HBox(10);
        entry.setAlignment(Pos.CENTER_LEFT);

        Label symbolLabel = new Label(symbol);
        symbolLabel.setPrefSize(TILE_SIZE, TILE_SIZE);
        symbolLabel.setAlignment(Pos.CENTER);
        symbolLabel.setFont(new Font("Arial", TILE_SIZE / 1.5));
        symbolLabel.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
        symbolLabel.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
        symbolLabel.setTextFill(Color.BLACK);

        Label descriptionLabel = new Label(description);
        descriptionLabel.setFont(new Font("Arial", 16));
        descriptionLabel.setTextFill(Color.WHITE);

        entry.getChildren().addAll(symbolLabel, descriptionLabel);
        return entry;
    }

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

                    imageView.setFitWidth(TILE_SIZE);
                    imageView.setFitHeight(TILE_SIZE);
                    

                    StackPane tile = new StackPane();
                    tile.setMinSize(TILE_SIZE, TILE_SIZE);
                    tile.setMaxSize(TILE_SIZE, TILE_SIZE);
                    tile.setPrefSize(TILE_SIZE, TILE_SIZE);

                    tile.setBackground(new Background(
                            new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));

                    tile.setBorder(new Border(
                            new BorderStroke(Color.BLACK,
                                    BorderStrokeStyle.SOLID,
                                    CornerRadii.EMPTY,
                                    BorderWidths.DEFAULT)));

                    tile.getChildren().add(imageView);

                    panel.add(tile, j, i);

                } else {

                    Label tileLabel = new Label(casillero.toString());
                    tileLabel.setMinSize(TILE_SIZE, TILE_SIZE);
                    tileLabel.setMaxSize(TILE_SIZE, TILE_SIZE);
                    tileLabel.setPrefSize(TILE_SIZE, TILE_SIZE);
                    tileLabel.setAlignment(Pos.CENTER);
                    tileLabel.setFont(new Font("Arial", TILE_SIZE / 1.5));
                    tileLabel.setBackground(new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY)));
                    tileLabel.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
                    tileLabel.setTextFill(Color.BLACK);

                    panel.add(tileLabel, j, i);
                }
            }
        }

        if (!juego.getJugador().estaVivo()) {
            mostrarOverlayMuerte();
        }
    }
}
