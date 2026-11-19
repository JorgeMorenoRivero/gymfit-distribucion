module es.jorge.gymfit {
    requires javafx.controls;
    requires javafx.fxml;

    opens es.jorge.gymfit to javafx.fxml;
    exports es.jorge.gymfit;
}
