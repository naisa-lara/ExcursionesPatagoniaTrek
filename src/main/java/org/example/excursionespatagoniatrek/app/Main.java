package org.example.excursionespatagoniatrek.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import static jdk.xml.internal.SecuritySupport.getResource;

public class Main extends Application {

    @Override
    public void start(Stage ventana) throws Exception {
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/principal.fxnl"));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz, 1000,640);
        escena.getStylesheets().add(getResource("/css/estilos.css").toExternalForm());

        ventana.setTitle("Sistema de Gestion - Patagonia Trek");
        ventana.setScene(escena);
        ventana.setMinWidth(860);
        ventana.setMinHeight(520);
        ventana.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
