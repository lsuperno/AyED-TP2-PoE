module tp {
    requires javafx.controls;
    requires javafx.fxml;
    opens org.ayed to javafx.fxml;
    exports org.ayed;
}