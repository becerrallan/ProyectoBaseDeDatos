package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.Views.MainLayout;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainLayout root = new MainLayout();

        // Tamano de la ventana cuando se restaura desde maximizada. Se calcula a partir
        // del area util de la pantalla para que quepa tambien en resoluciones de 1366x768,
        // donde una altura fija de 800 px dejaba la barra de titulo fuera del borde.
        javafx.geometry.Rectangle2D pantalla = javafx.stage.Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1280, pantalla.getWidth()  * 0.95);
        double alto  = Math.min(760,  pantalla.getHeight() * 0.95);

        Scene scene = new Scene(root, ancho, alto);
        
        // Cargar CSS
        java.net.URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Project DataBase - JavaFX");
        primaryStage.setScene(scene);

        // Minimos por debajo de los cuales la interfaz deja de ser usable, pensados para
        // que la ventana quepa tambien en pantallas de portatil.
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        // Se abre maximizada: el contenido del panel principal necesita mas ancho del que
        // deja la ventana por defecto, y asi la barra de titulo queda siempre visible.
        primaryStage.setMaximized(true);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}