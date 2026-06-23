package org.ayed;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.ayed.poe.Juego;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import org.ayed.poe.ui.EsconditeView;
import org.ayed.poe.ui.MazmorraView;

/**
 * Clase principal para la interfaz gráfica con JavaFX.
 * Gestiona las escenas y la navegación inicial del menú.
 */
public class Main extends Application {

    private Stage primaryStage;
    private Juego juego;


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Path of AYED");

        // Configurar para que se ejecute en un tamaño medio
        primaryStage.setWidth(800);
        primaryStage.setHeight(600);

        // Mostrar la escena inicial
        primaryStage.setScene(createStartScene());
        primaryStage.show();
    }

    /**
     * Crea la escena del menú de inicio.
     * @return La escena inicial con los botones "Empezar" y "Cargar".
     */
    private Scene createStartScene() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        Image image = new Image(getClass().getResourceAsStream("/images/logo/logo.png"));
        ImageView logo = new ImageView(image);
        logo.setFitWidth(300);
        logo.setPreserveRatio(true);

        Button btnEmpezar = new Button("Empezar partida de cero");
        btnEmpezar.setOnAction(e -> {
            // Cuando se aprieta "Empezar", se crea una nueva instancia del juego
            // y se pasa a la siguiente escena.
            this.juego = new Juego();
            primaryStage.setScene(createMainMenuScene());
        });

        Button btnCargar = new Button("Cargar partida Guardada");
        btnCargar.setOnAction(e -> {
            juego = new Juego();
            juego.cargarJuego("src/main/resources/partida/partida.json");
            primaryStage.setScene(createMainMenuScene());
        });

        layout.getChildren().addAll(logo ,btnEmpezar, btnCargar);
        return new Scene(layout);
    }

    /**
     * Crea la escena del menú principal del juego.
     * El jugador empieza siempre desde el escondite.
     */
    private Scene createMainMenuScene() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        Button btnEmpezar = new Button("EMPEZAR EL JUEGO");
        btnEmpezar.setOnAction(e -> irAEscondite());

        layout.getChildren().add(btnEmpezar);
        return new Scene(layout);
    }
    /**
     * Reinicia la mazmorra actualizandola en cada partida y 
     * presenta las opciones de IrAEscondite o reiniciarPartida.
     */
    private void irAMazmorra() {
        juego.reiniciarMazmorra();
        primaryStage.setFullScreen(true);
        MazmorraView mazmorraView = new MazmorraView(primaryStage, juego, this::irAEscondite, this::reiniciarPartida);
        primaryStage.setScene(mazmorraView.createScene());
    }
    /**
     * Reinicia la partida mostrando la escena inicial.
     */
    private void reiniciarPartida() {
        this.juego = null;
        primaryStage.setFullScreen(false);
        primaryStage.setScene(createStartScene());
    }
    /**
     * Muestra el escondite y muestra la opción de ir a la mazmorra.
     */
    private void irAEscondite() {
        primaryStage.setFullScreen(true);
        EsconditeView esconditeView = new EsconditeView(primaryStage, juego, this::irAMazmorra);
        primaryStage.setScene(esconditeView.createScene());
    }
}
