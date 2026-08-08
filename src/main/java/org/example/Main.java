package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.Views.MainLayout;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainLayout root = new MainLayout();
        Scene scene = new Scene(root, 1200, 800);
        
        // Cargar CSS
        java.net.URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Project DataBase - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}