module tp {
	//COMENTAR LAS LINEAS DE JAVAFX CUANDO SE QUIERA USAR EL PAQUETE ORG.AYED.POE.INFORME
	requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires javafx.media;
    opens org.ayed to javafx.fxml;
    opens org.ayed.poe to com.google.gson;
    opens org.ayed.poe.entidad to com.google.gson;
    opens org.ayed.poe.objetos to com.google.gson;
    opens org.ayed.poe.escondite to com.google.gson;
    exports org.ayed.poe;
    opens org.ayed.poe.gestorPartida to com.google.gson;
    exports org.ayed;
    exports org.ayed.poe.informe;
    exports org.ayed.poe.arbolHabilidades;
    opens org.ayed.poe.arbolHabilidades to com.google.gson;
    exports org.ayed.poe.juego;
    opens org.ayed.poe.juego to com.google.gson;
}