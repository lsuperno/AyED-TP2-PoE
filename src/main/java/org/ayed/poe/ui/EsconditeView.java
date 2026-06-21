package org.ayed.poe.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import org.ayed.poe.objetos.Armadura;
import org.ayed.poe.objetos.Arma;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.ayed.poe.Inventario;
import org.ayed.poe.Item;
import org.ayed.poe.Juego;
import org.ayed.poe.entidad.Personaje;
import org.ayed.poe.ui.resourceManagers.AudioManager;

public class EsconditeView {

    private static final int CELL_SIZE = 32;
    private static final int GAP       = 2;
    private static final Color COLOR_VACIO       = Color.rgb(40, 40, 40);
    private static final Color COLOR_NORMAL      = Color.rgb(180, 180, 180);
    private static final Color COLOR_MAGICO      = Color.rgb(80, 130, 200);
    private static final Color COLOR_RARO        = Color.rgb(200, 180, 60);
    private static final Color COLOR_UNICO       = Color.rgb(200, 100, 30);
    private static final Color COLOR_SELECCIONADO = Color.rgb(0, 210, 210);

    private final Stage stage;
    private final Juego juego;
    private final Runnable backAction;
    private AudioManager audioManager;

    // Estado de la interacción
    // Invariante: cuando itemSeleccionado != null, exactamente uno de los dos es no-null
    private Item itemSeleccionado  = null;
    private Inventario inventarioOrigen = null;   // origen = inventario/alijo
    private Personaje.Slot slotOrigen   = null;   // origen = slot equipado

    private void clearSelection() {
        itemSeleccionado  = null;
        inventarioOrigen  = null;
        slotOrigen        = null;
    }

    // Root persistente para actualizarVista()
    private BorderPane root;

    public EsconditeView(Stage stage, Juego juego, Runnable backAction) {
        this.stage = stage;
        this.juego = juego;
        this.backAction = backAction;
        this.audioManager = new AudioManager();
    }

    public Scene createScene() {
        root = new BorderPane();
        root.setBackground(new Background(new BackgroundFill(Color.rgb(20, 20, 20), CornerRadii.EMPTY, Insets.EMPTY)));
        root.setTop(crearBarraSuperior());
        root.setBottom(crearBarraInferior());
        actualizarVista();
        return new Scene(root);
    }

    // Reconstruye el centro de la pantalla (se llama tras cada interacción)
    private void actualizarVista() {
        HBox centro = new HBox(40);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(20));

        centro.getChildren().addAll(
            crearPanelAlijo(),
            createPanelPersonaje(juego.getJugador())
        );
        root.setCenter(centro);
    }
    private void reproducirSonido(String ruta) {
        AudioManager.reproducir(ruta);
    }

    // ─── Handlers de interacción ──────────────────────────────────────────────

    private void onItemClick(Inventario inventario, Item item) {
        if (itemSeleccionado == item) {
            clearSelection();
        } else {
            clearSelection();
            itemSeleccionado = item;
            inventarioOrigen = inventario;
        }
        actualizarVista();
    }

    private void onItemDobleClick(Inventario inventario, Item item) {
        boolean esAlijo = inventario == juego.getEscondite().getPestaniaActual();
        int resultado = esAlijo
            ? juego.moverDesdeAlijoAInvRapido(true, item)
            : juego.moverDesdeInvAAlijoRapido(true, item);

        if (resultado == 0) clearSelection();
        actualizarVista();
    }

    private void onSlotClick(Personaje.Slot slot, Item item) {
        if (itemSeleccionado == item) {
            clearSelection();
        } else {
            clearSelection();
            itemSeleccionado = item;
            slotOrigen       = slot;
        }
        actualizarVista();
    }

    private void onSlotDobleClick(Personaje.Slot slot) {
        int resultado = juego.moverDesdeEquipados(true, slot);
        if (resultado == 0) clearSelection();
        actualizarVista();
    }

    // Click en slot vacío: equipa el ítem seleccionado (desde inventario o alijo)
    private void onSlotVacioClick(Personaje.Slot slot) {
        if (itemSeleccionado == null || inventarioOrigen == null) return;

        boolean esAlijo = inventarioOrigen == juego.getEscondite().getPestaniaActual();
        int resultado = esAlijo
            ? juego.moverDesdeAlijoAEquipados(true, slot, itemSeleccionado)
            : juego.moverDesdeInvAEquipados(true, slot, itemSeleccionado);

        if (resultado == 0) clearSelection();
        actualizarVista();
    }

    private void onCeldaVaciaClick(Inventario destino, int x, int y) {
        if (itemSeleccionado == null) return;

        int resultado;

        if (slotOrigen != null) {
            // Desequipa desde slot (auto-coloca en inventario/alijo)
            resultado = juego.moverDesdeEquipados(true, slotOrigen);
        } else {
            boolean origenEsAlijo  = inventarioOrigen == juego.getEscondite().getPestaniaActual();
            boolean destinoEsAlijo = destino          == juego.getEscondite().getPestaniaActual();

            if (!origenEsAlijo && destinoEsAlijo) {
                resultado = juego.moverDesdeInvAAlijoCoord(true, itemSeleccionado, x, y);
            } else if (origenEsAlijo && !destinoEsAlijo) {
                resultado = juego.moverDesdeAlijoAInvCoord(true, itemSeleccionado, x, y);
            } else {
                try {
                    inventarioOrigen.moverItem(itemSeleccionado.getId(), x, y);
                    resultado = 0;
                } catch (Exception e) {
                    resultado = -1;
                }
            }
        }

        if (resultado == 0) clearSelection();
        actualizarVista();
    }

    // ─── Construcción de paneles ──────────────────────────────────────────────

    private HBox crearBarraInferior() {
        HBox barraInferior = new HBox(20);
        barraInferior.setPadding(new Insets(10, 20, 10, 20));
        barraInferior.setAlignment(Pos.CENTER);
        barraInferior.setBackground(new Background(new BackgroundFill(Color.rgb(10, 10, 10), CornerRadii.EMPTY, Insets.EMPTY)));

        Button btnReproducir = new Button("Reproducir música");
        btnReproducir.setOnAction(e -> reproducirSonido("/musica/mazmorra of ayed.mp3"));

        Button btnPausar = new Button("Pausar Música");
        btnPausar.setOnAction(e -> AudioManager.pausar());

        Button btnReanudar = new Button("Reanudar Música");
        btnReanudar.setOnAction(e -> AudioManager.continuar());

        Button btnGuardar = new Button("Guardar partida");
        btnGuardar.setOnAction(e -> juego.guardarJuego("src/main/resources/partida/partida.json", true));

        barraInferior.getChildren().add(btnGuardar);
        barraInferior.getChildren().add(btnReproducir);
        barraInferior.getChildren().add(btnPausar);
        barraInferior.getChildren().add(btnReanudar);
        return barraInferior;
    }

    private HBox crearBarraSuperior() {
        HBox barraSuperior = new HBox(20);
        barraSuperior.setPadding(new Insets(10, 20, 10, 20));
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        barraSuperior.setBackground(new Background(new BackgroundFill(Color.rgb(10, 10, 10), CornerRadii.EMPTY, Insets.EMPTY)));

        Button btnVolver = new Button("Bajar a las mazmorras");
        btnVolver.setOnAction(e -> backAction.run());

        Button btnArbol = new Button("Árbol de Habilidades");
        btnArbol.setOnAction(e -> abrirArbol());

        Label titulo = new Label("Escondite");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titulo.setTextFill(Color.WHITE);

        barraSuperior.getChildren().addAll(btnVolver, btnArbol, titulo);
        return barraSuperior;
    }

    private void abrirArbol() {
        Stage arbolStage = new Stage();
        arbolStage.setTitle("Árbol de Habilidades");
        Personaje jugador = juego.getJugador();
        ArbolView arbolView = new ArbolView(arbolStage, jugador.getArbolDeHabilidades(), jugador);
        Scene arbolScene = new Scene(arbolView, 900, 620);
        arbolStage.setScene(arbolScene);
        arbolStage.show();
    }

    // Panel del alijo con fila de pestañas arriba
    private VBox crearPanelAlijo() {
        VBox panel = new VBox(6);
        panel.setAlignment(Pos.TOP_CENTER);

        Label label = new Label("Alijo");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);

        panel.getChildren().addAll(label, createFilaPestanias(), buildGrid(juego.getEscondite().getPestaniaActual()));
        return panel;
    }

    // Fila de botones: [1] [2] … [N]  [+]
    private HBox createFilaPestanias() {
        HBox fila = new HBox(4);
        fila.setAlignment(Pos.CENTER_LEFT);

        int compradas = juego.getEscondite().getPestaniasCompradas();
        int actual    = juego.getEscondite().getPestaniaActualIndice();

        for (int i = 0; i < compradas; i++) {
            final int idx = i;
            Button btn = new Button(String.valueOf(i + 1));
            btn.setPrefWidth(36);
            if (i == actual) {
                btn.setStyle("-fx-background-color: #c8a040; -fx-text-fill: black; -fx-font-weight: bold;");
            } else {
                btn.setStyle("-fx-background-color: #555; -fx-text-fill: white;");
            }
            btn.setOnAction(e -> {
                juego.cambiarPestania(true, idx);
                actualizarVista();
            });
            fila.getChildren().add(btn);
        }

        // Botón "+" solo si no se alcanzó el máximo
        if (compradas < 10) {
            Button btnMas = new Button("+");
            btnMas.setStyle("-fx-background-color: #2a6030; -fx-text-fill: white;");
            btnMas.setOnAction(e -> {
                juego.comprarPestaniaNueva(true);
                actualizarVista();
            });
            fila.getChildren().add(btnMas);
        }

        return fila;
    }

    private VBox createInventarioPanel(String titulo, Inventario inventario) {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.TOP_CENTER);

        Label label = new Label(titulo);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);

        panel.getChildren().addAll(label, buildGrid(inventario));
        return panel;
    }

    private VBox createPanelPersonaje(Personaje jugador) {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.TOP_CENTER);

        Label label = new Label("Personaje");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);

        HBox contenido = new HBox(16);
        contenido.setAlignment(Pos.TOP_LEFT);

        VBox invBox = new VBox(6);
        invBox.setAlignment(Pos.TOP_CENTER);
        Label invLabel = new Label("Inventario");
        invLabel.setFont(new Font("Arial", 12));
        invLabel.setTextFill(Color.LIGHTGRAY);
        invBox.getChildren().addAll(invLabel, buildGrid(jugador.getInventario()));

        VBox equipsBox = new VBox(6);
        equipsBox.setAlignment(Pos.TOP_CENTER);
        Label equipsLabel = new Label("Equipados");
        equipsLabel.setFont(new Font("Arial", 12));
        equipsLabel.setTextFill(Color.LIGHTGRAY);
        equipsBox.getChildren().addAll(equipsLabel, buildSilueta(jugador), createStatsPanel(jugador));

        contenido.getChildren().addAll(invBox, equipsBox);
        panel.getChildren().addAll(label, contenido);
        return panel;
    }

    private VBox createStatsPanel(Personaje jugador) {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10, 6, 6, 6));

        panel.getChildren().addAll(
            createBarra("Vida", jugador.getVidaActual(), jugador.getVidaMaxima(),              Color.rgb(180, 40, 40)),
            createBarra("Maná", jugador.getManaActual(), jugador.getManaMaximo(),               Color.rgb(50, 90, 190)),
            createBarra("Exp",  jugador.getExperienciaActual(), jugador.getExperienciaProximoNivel(), Color.rgb(180, 150, 30)),
            createStat("Protección", jugador.getProteccion()),
            createStat("Daño",       jugador.getArmaEquipada() != null ? jugador.getArmaEquipada().getDanio() : 0),
            createStat("Oro",        jugador.getOro())
        );
        return panel;
    }

    private VBox createBarra(String nombre, int actual, int maximo, Color color) {
        VBox box = new VBox(3);

        Label lbl = new Label(nombre + ": " + actual + " / " + maximo);
        lbl.setFont(new Font("Arial", 11));
        lbl.setTextFill(Color.WHITE);

        ProgressBar bar = new ProgressBar(maximo > 0 ? (double) actual / maximo : 0);
        bar.setPrefWidth(5 * CELL_SIZE + 4 * GAP);
        bar.setStyle("-fx-accent: " + toHex(color) + ";");

        box.getChildren().addAll(lbl, bar);
        return box;
    }

    private HBox createStat(String nombre, int valor) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLbl = new Label(nombre + ":");
        nameLbl.setFont(new Font("Arial", 11));
        nameLbl.setTextFill(Color.LIGHTGRAY);

        Label valLbl = new Label(String.valueOf(valor));
        valLbl.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        valLbl.setTextFill(Color.WHITE);

        row.getChildren().addAll(nameLbl, valLbl);
        return row;
    }

    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed()   * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue()  * 255));
    }

    // ─── Grillas ─────────────────────────────────────────────────────────────

    /*
     * GridPane de 5 columnas × 8 filas que reproduce la silueta de un personaje:
     */
    private GridPane buildSilueta(Personaje jugador) {
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP);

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

    private void agregarSlot(GridPane grid, String nombre, Personaje.Slot slot, Item item, int col, int row, int colSpan, int rowSpan) {
        boolean seleccionado = item != null && item == itemSeleccionado;
        Color color    = seleccionado ? COLOR_SELECCIONADO
                       : item != null ? colorPorRareza(item.getRareza())
                       : COLOR_VACIO;
        String texto   = item != null ? nombreItem(item) : nombre;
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

    private GridPane buildGrid(Inventario inventario) {
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP);

        int ancho = inventario.getAncho();
        int alto  = inventario.getAlto();

        for (int i = 0; i < ancho; i++) grid.getColumnConstraints().add(new ColumnConstraints(CELL_SIZE));
        for (int i = 0; i < alto; i++)  grid.getRowConstraints().add(new RowConstraints(CELL_SIZE));

        boolean[][] renderizado = new boolean[ancho][alto];

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                final int cellX = x, cellY = y;
                Item item = inventario.obtenerItem(x, y);

                if (item == null) {
                    Label cell = createCell(COLOR_VACIO, "");
                    cell.setOnMouseClicked(e -> onCeldaVaciaClick(inventario, cellX, cellY));
                    grid.add(cell, x, y);
                } else if (!renderizado[x][y]) {
                    final Item itemRef = item;
                    boolean seleccionado = item == itemSeleccionado;
                    Color color = seleccionado ? COLOR_SELECCIONADO : colorPorRareza(item.getRareza());

                    Label cell = createCell(color, nombreItem(item));
                    cell.setTooltip(crearTooltip(item));
                    cell.setOnMouseClicked(e -> {
                        if (e.getClickCount() >= 2) {
                            onItemDobleClick(inventario, itemRef);
                        } else {
                            onItemClick(inventario, itemRef);
                        }
                    });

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

    private String nombreRareza(int rareza) {
        return switch (rareza) {
            case 0  -> "Normal";
            case 1  -> "Mágico";
            case 2  -> "Raro";
            case 3  -> "Único";
            default -> "?";
        };
    }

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

    private Color colorPorRareza(int rareza) {
        return switch (rareza) {
            case 0  -> COLOR_NORMAL;
            case 1  -> COLOR_MAGICO;
            case 2  -> COLOR_RARO;
            case 3  -> COLOR_UNICO;
            default -> COLOR_NORMAL;
        };
    }
}
