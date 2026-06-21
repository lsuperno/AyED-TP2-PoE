module tp {
	//COMENTAR LAS LINEAS DE JAVAFX CUANDO SE QUIERA USAR EL PAQUETE ORG.AYED.POE.INFORME
	requires javafx.controls;
    requires javafx.fxml;
    opens org.ayed to javafx.fxml;
    exports org.ayed;
    exports org.ayed.poe.informe;
}