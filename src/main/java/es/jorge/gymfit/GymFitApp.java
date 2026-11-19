package es.jorge.gymfit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class GymFitApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(GymFitApp.class.getResource("alta-socio.fxml"));

        // 1280 x 800 como máximo, pero sin salirse de la pantalla (portátiles de 1366 x 768)
        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1280, pantalla.getWidth());
        double alto = Math.min(800, pantalla.getHeight() - 40); // 40 px para la barra de título

        Scene scene = new Scene(loader.load(), ancho, alto);
        stage.setTitle("GymFit Manager · Alta de socio");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.show();

        // Colocar la ventana centrada en horizontal y pegada arriba, para que se vea la barra de título
        stage.setX(pantalla.getMinX() + (pantalla.getWidth() - stage.getWidth()) / 2);
        stage.setY(pantalla.getMinY());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
