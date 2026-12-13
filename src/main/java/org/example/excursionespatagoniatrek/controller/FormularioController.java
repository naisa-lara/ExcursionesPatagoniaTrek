package org.example.excursionespatagoniatrek.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.exception.ReglaNegocioException;
import org.example.excursionespatagoniatrek.model.*;
import repositorio.ExcursionRepositorio;

import java.time.LocalDate;
import java.util.List;

public class FormularioController {

    private static final String TREKKING = "Trekking";
    private static final String NAVEGACION = "Navegación";
    private static final String CABALGATA = "Cabalgata";

    @FXML
    private Label lblTitulo;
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
    private ComboBox<Embarcacion> cmbEmbarcacion;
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
    private Label lblError;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;

    private ExcursionRepositorio repositorio;
    private boolean modoEditar = false;
    private boolean modoGuardado = false;

    @FXML
    private void initialize() {
        spnParticipantes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1));
        spnDificultad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 1));
        spnDistancia.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 40, 1));
        spnDuracionNav.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 8, 1));
        spnDuracionCab.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 1));

        cmbTipo.getItems().addAll(TREKKING, NAVEGACION, CABALGATA);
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
        lblError.setText("");
    }

    public void setRepositorio(ExcursionRepositorio repositorio) {
        this.repositorio = repositorio;
        try {
            cmbResponsable.getItems().setAll(repositorio.listarResponsable());
        } catch (AccesoDatosException e) {
            lblError.setText("Error al obtener la lista de responsables");
        }
    }

    public void cargarParaEditar(Excursion e) {
        modoEditar = true;
        lblTitulo.setText("Editar Excursion " + e.getId());

        txtid.setText(e.getId());
        txtid.setDisable(true);

        dpFecha.setValue(e.getFechaSalida());
        spnParticipantes.getValueFactory().setValue(e.getCantidadParticipantes());
        cmbIdioma.setValue(e.getIdiomaGuia());

        if (e instanceof Trekking) {
            Trekking t = (Trekking) e;
            cmbTipo.setValue(TREKKING);
            spnDificultad.getValueFactory().setValue(t.getDificultad());
            spnDistancia.getValueFactory().setValue(t.getDistanciaKm());
        } else if (e instanceof Navegacion) {
            Navegacion n = (Navegacion) e;
            cmbTipo.setValue(NAVEGACION);
            cmbEmbarcacion.setValue(n.getEmbarcacion());
            spnDuracionNav.getValueFactory().setValue(n.getCantidadHoras());
        } else if (e instanceof Cabalgata) {
            Cabalgata c = (Cabalgata) e;
            cmbTipo.setValue(CABALGATA);
            cmbNivel.setValue(c.getNivelJinete());
            spnDuracionCab.getValueFactory().setValue(c.getDuracionHoras());
        }
        cmbTipo.setDisable(true);
        actualizarCamposPorTipo();

        cmbEstado.getItems().clear();
        cmbEstado.getItems().add(e.getEstado());
        Estado siguiente = e.getEstado().siguiente();
        if (siguiente != null) {
            cmbEstado.getItems().add(siguiente);
        }
        cmbEstado.setValue(e.getEstado());
        cmbEstado.setDisable(true);

        List<Responsable> lista = cmbResponsable.getItems();
        for (Responsable r : lista) {
            if (r.getDocumento().equals(e.getResponsable().getDocumento())) {
                cmbResponsable.setValue(r);
            }
        }
    }

    public boolean isGuardado() {
        return modoGuardado;
    }
    @FXML
    private void alCambiarTipo() {
        actualizarCamposPorTipo();
        if(!modoEditar && repositorio != null) {
            String codigo = codigoDelTipo();
            if(codigo != null) {
                try {
                    txtid.setText(repositorio.sugerirId(codigo));
                } catch (AccesoDatosException e) {
                    lblError.setText(e.getMessage());
                }
            }
        }
    }
    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        gridTrekking.setDisable(!TREKKING.equals(tipo));
        gridNavegacion.setDisable(!NAVEGACION.equals(tipo));
        gridCabalgata.setDisable(!CABALGATA.equals(tipo));
    }
    @FXML
    private void alCambiarModoResponsable() {
        boolean nuevo = chkNuevoResponsable.isSelected();
        cmbResponsable.setDisable(nuevo);
        txtDocumento.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtPais.setDisable(!nuevo);
    }
    @FXML
    private void alCancelar() {
        cerrar();
    }


    @FXML
    private void alGuardar() {
        lblError.setText("");
        try {
            Excursion excursion = construirExcursion();
            boolean responsableNuevo = chkNuevoResponsable.isSelected();
            if (modoEditar) {
                repositorio.editar(excursion, responsableNuevo);
            } else {
                repositorio.registrar(excursion, responsableNuevo);
            }
            modoGuardado = true;
            cerrar();
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            lblError.setText(e.getMessage());
        } catch (AccesoDatosException e) {
            lblError.setText("Error de base de datos: " + e.getLocalizedMessage());
        }
    }
    private Excursion construirExcursion() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de Excursion no puede ser nulo");
        }
        String id = txtid.getText().trim().toUpperCase();
        LocalDate fecha = dpFecha.getValue();
        int participante = spnParticipantes.getValue();
        Idioma idioma = cmbIdioma.getValue();
        Responsable responsable = leerResponsable();

        Excursion excursion;
        if(TREKKING.equals(tipo)) {
            excursion = new Trekking(id, fecha, participante, cmbEstado.getValue(), idioma, responsable, spnDificultad.getValue(), spnDistancia.getValue());
        } else if(NAVEGACION.equals(tipo)) {
            excursion = new Navegacion(id, fecha, participante, cmbEstado.getValue(), idioma, responsable, cmbEmbarcacion.getValue(), spnDuracionNav.getValue());
        } else {
            excursion = new Cabalgata(id, fecha, participante, cmbEstado.getValue(), idioma, responsable, cmbNivel.getValue(), spnDuracionCab.getValue());
        }
        return excursion;
    }
    private Responsable leerResponsable() {
        if (chkNuevoResponsable.isSelected()) {
            return new Responsable(txtDocumento.getText(), txtNombre.getText(), txtPais.getText());
        }
        Responsable elegido = cmbResponsable.getValue();
        if (elegido == null) {
            throw new IllegalArgumentException("Elija un responsable de la lista o registre uno nuevo.");
        }
        return elegido;
    }
    private String codigoDelTipo() {
        String tipo = cmbTipo.getValue();
        if (TREKKING.equals(tipo)) {
            return "TRK";
        } else if (NAVEGACION.equals(tipo)) {
            return "NAV";
        } else if (CABALGATA.equals(tipo)) {
            return "CAB";
        }
        return null;
    }
    private void cerrar() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }
}
