module tp {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    opens org.ayed to javafx.fxml;
    exports org.ayed;
}