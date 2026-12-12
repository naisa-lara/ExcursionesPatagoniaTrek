package org.example.excursionespatagoniatrek.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.model.*;
import repositorio.ExcursionRepositorio;

import java.time.LocalDate;
import java.util.List;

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
    private GridPane gridNavegacion;
    @FXML
    private ComboBox<Embarcacion>  cmbEmbarcacion;
    @FXML
    private Spinner<Integer> spnDuracionNav;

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

    private ExcursionRepositorio repositorio;
    private boolean modoEditar =  false;
    private boolean modoGuardado = false;

    @FXML
    private void initialize() {
        spnParticipantes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 12, 1));
        spnDificultad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 1));
        spnDistancia.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 40, 1));
        spnDuracionNav.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 8, 1));
        spnDuracionCab.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 1));

        cmbTipo.getItems().addAll(TREKKING, NAVEGACION,  CABALGATA);
        cmbIdioma.getItems().addAll(Idioma.values());
        cmbEmbarcacion.getItems().addAll(Embarcacion.values());
        cmbNivel.getItems().addAll(NivelJinete.values());

        cmbEstado.getItems().add(Estado.RESERVADA);
        cmbEstado.setValue(Estado.RESERVADA);
        cmbEstado.setDisable(true);

        dpFecha.setValue(LocalDate.now());
        cmbIdioma.setValue(Idioma.ESPANOL);
        cmbEmbarcacion.setValue(Embarcacion.LANCHA);
        cmbNivel.setValue(NivelJinete.PRINCIPIANTE);

        gridTrekking.setDisable(true);
        gridNavegacion.setDisable(true);
        gridCabalgata.setDisable(true);

        alCambiarModoResponsable();
        IblError.setText("");
    }
    public void setRepositorio(ExcursionRepositorio repositorio) {
        this.repositorio = repositorio;
        try {
            cmbResponsable.getItems().setAll(repositorio.listarResponsable());
        } catch (AccesoDatosException e) {
            IblError.setText("Error al obtener la lista de responsables");
        }
    }
    public void cargarParaEditar(Excursion e) {
        modoEditar = true;
        IblTitulo.setText("Editar Excursion" + e.getId());

        txtid.setText(e.getId());
        txtid.setDisable(true);

        dpFecha.setValue(e.getFechaSalida());
        spnParticipantes.getValueFactory().setValue(e.getCantidadParticipantes());
        cmbIdioma.setValue(e.getIdiomaGuia());

        if(e instanceof Trekking) {
            Trekking t = (Trekking) e;
            cmbTipo.setValue(TREKKING);
            spnDificultad.getValueFactory().setValue(t.getDificultad());
            spnDistancia.getValueFactory().setValue(t.getDistanciaKm());
        } else if(e instanceof Navegacion) {
            Navegacion n = (Navegacion) e;
            cmbTipo.setValue(NAVEGACION);
            cmbEmbarcacion.setValue(n.getEmbarcacion());
            spnDuracionNav.getValueFactory().setValue(n.getDuracionHoras());
        } else if(e instanceof Cabalgata) {
            Cabalgata c = (Cabalgata) e;
            cmbTipo.setValue(CABALGATA);
            cmbNivel.setValue(c.getNivelJinete());
            spnDuracionCab.getValueFactory().setValue(c.getDuracionHoras());
        }
        cmbTipo.setDisable(true);
        atualizarCamposPorTipo();

        cmbEstado.getItems().clear();
        cmbEstado.getItems().add(e.getEstado());
        Estado estado = e.getEstado().siguiente();
        if(siguiente != null) {
            cmbEstado.getItems().add(siguiente);
        }
        cmbEstado.setValue(e.getEstado());
        cmbEstado.setDisable(true);

        List<Responsable> lista = cmbResponsable.getItems();

    }
}
