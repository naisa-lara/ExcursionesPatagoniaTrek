package org.example.excursionespatagoniatrek.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.excursionespatagoniatrek.controller.InicioController;
import org.example.excursionespatagoniatrek.dao.ExcursionDAO;
import org.example.excursionespatagoniatrek.dao.ExcursionDAOImpl;
import org.example.excursionespatagoniatrek.dao.ResponsableDAO;
import org.example.excursionespatagoniatrek.dao.ResponsableDAOImpl;
import repositorio.ExcursionRepositorio;

public class Main extends Application {

    @Override
    public void start(Stage ventana) throws Exception {
        FXMLLoader cargador = new FXMLLoader(
                getClass().getResource("/org/example/excursionespatagoniatrek/pagina_inicio.fxml"));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz, 1000, 640);
        escena.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());

        ventana.setTitle("Sistema de Gestion - Patagonia Trek");
        ventana.setScene(escena);
        ventana.setMinWidth(860);
        ventana.setMinHeight(520);
        ventana.show();

        ExcursionDAO excursionDAO = new ExcursionDAOImpl();
        ResponsableDAO responsableDAO = new ResponsableDAOImpl();
        ExcursionRepositorio repositorio = new ExcursionRepositorio(excursionDAO, responsableDAO);

        InicioController controlador = cargador.getController();
        controlador.setRepositorio(repositorio);


    }
    public static void main(String[] args) {
        launch(args);
    }
}

