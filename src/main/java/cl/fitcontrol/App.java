package cl.fitcontrol;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label titulo = new Label("FitControl");

        Scene escena = new Scene(titulo, 500, 300);

        stage.setTitle("Sistema de Gestion de Gimnasio");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
