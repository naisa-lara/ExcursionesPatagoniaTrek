package org.example.excursionespatagoniatrek.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.excursionespatagoniatrek.model.Estado;
import org.example.excursionespatagoniatrek.model.Excursion;

public class InicioController {
|
    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Excursion> tablaExcursiones;
    @FXML
    private TableColumn<Excursion, String> colId;
    @FXML
    private TableColumn<Excursion, String> colTipo;
    @FXML
    private TableColumn<Excursion, String> colResponsable;
    @FXML
    private TableColumn<Excursion, Estado> colEstado;
    @FXML
    private TableColumn<Excursion, Integer> colPrecio;
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnAvanzar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Label lblEquipo;
    @FXML
    private Label lblMensaje;


}
