package dino;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DinoApp extends Application {
    @Override
    public void start(Stage ventana) throws Exception {
        Parent raiz = FXMLLoader.load(getClass().getResource("GameViewer.fxml"));
        ventana.setTitle("Neuroevolución - Dinosaurio (GA y PSO)");
        ventana.setScene(new Scene(raiz));
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
