package org.example.excursionespatagoniatrek.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.excursionespatagoniatrek.model.*;

public class FormularioController {

    private static final String TREKKING = "Trekking";
    private static final String NAVEGACION = "Navegación";
    private static final String CABALGATA = "Cabalgata";

    @FXML
    private Label IblTitulo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtid;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private Spinner<Integer> spnParticipantes;
    @FXML
    private ComboBox<Idioma> cmbIdioma;
    @FXML
    private ComboBox<Estado> cmbEstado;

    @FXML
    private GridPane gridTrekking;
    @FXML
    private Spinner<Integer> spnDificultad;
    @FXML
    private Spinner<Integer> spnDistancia;

    @FXML
    private GridPane gridCabalgata;
    @FXML
    private ComboBox<NivelJinete> cmbNivel;
    @FXML
    private Spinner<Integer> spnDuracionCab;

    @FXML
    private CheckBox chkNuevoResponsable;
    @FXML
    private ComboBox<Responsable> cmbResponsable;
    @FXML
    private TextField txtDocumento;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPais;

    @FXML
    private Label IblError;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

}
