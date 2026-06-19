package org.ayed;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.ayed.poe.Juego;
import org.ayed.poe.ui.MazmorraView;
import org.ayed.poe.ui.ArbolView;
import org.ayed.poe.ArbolDeHabilidades;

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

        Button btnEmpezar = new Button("Empezar partida de cero");
        btnEmpezar.setOnAction(e -> {
            // Cuando se aprieta "Empezar", se crea una nueva instancia del juego
            // y se pasa a la siguiente escena.
            this.juego = new Juego();
            primaryStage.setScene(createMainMenuScene());
        });

        Button btnCargar = new Button("Cargar partida Guardada");
        btnCargar.setOnAction(e -> {
            System.out.println("Función 'Cargar partida' en desarrollo.");
        });

        layout.getChildren().addAll(btnEmpezar, btnCargar);
        return new Scene(layout);
    }

    /**
     * Crea la escena del menú principal del juego.
     * @return La escena con las opciones principales del juego.
     */
    private Scene createMainMenuScene() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        Button btnIrAMazmorra = new Button("Ir a mazmorra");
        btnIrAMazmorra.setOnAction(e -> {
            primaryStage.setFullScreen(true);
            MazmorraView mazmorraView = new MazmorraView(primaryStage, juego);
            primaryStage.setScene(mazmorraView.createScene());
        });

        Button btnIrAlEscondite = new Button("Ir al escondite");
        btnIrAlEscondite.setOnAction(e -> {
            //implementar
            System.out.println("Función 'Ir al escondite' en desarrollo.");
        });

        Button btnIrAlArbol = new Button("Ir al arbol de habilidades");
        btnIrAlArbol.setOnAction(e -> {
        	ArbolDeHabilidades arbolJugador = juego.getJugador().getArbolDeHabilidades();
            Scene menuScene = btnIrAlArbol.getScene(); 
            ArbolView arbolView = new ArbolView(primaryStage, menuScene, arbolJugador);
            Scene escenaArbol = new Scene(arbolView, 1150, 650);
            primaryStage.setScene(escenaArbol);
        });

        layout.getChildren().addAll(btnIrAMazmorra, btnIrAlEscondite, btnIrAlArbol);
        return new Scene(layout);
    }
}
