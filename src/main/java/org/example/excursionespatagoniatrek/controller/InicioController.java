package org.example.excursionespatagoniatrek.controller;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.exception.ReglaNegocioException;
import org.example.excursionespatagoniatrek.model.Estado;
import org.example.excursionespatagoniatrek.model.Excursion;
import org.example.excursionespatagoniatrek.model.RequiereEquipamiento;
import repositorio.ExcursionRepositorio;

import java.io.IOException;
import java.util.Optional;

public class InicioController {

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

    private ExcursionRepositorio repositorio;

    private final ObservableList<Excursion> visibles = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colResponsable.setCellValueFactory(new PropertyValueFactory<>("nombreResponsable"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioTotal"));

        colPrecio.setCellFactory(column -> new TableCell<Excursion, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                } else {
                    setText(valor.toString());
                }
            }
        });
        tablaExcursiones.setItems(visibles);
        tablaExcursiones.getSelectionModel().selectedItemProperty().addListener((observable, Anterior, actual) -> alCambiarSeleccion());
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> filtrar());
        alCambiarSeleccion();
    }

    public void setRepositorio(ExcursionRepositorio repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    @FXML
    private void alAgregar() {
        abrirFormulario(null);
    }

    @FXML
    private void alEditar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una Excursión. ", " Elija una fila de la tabla para editarla. ");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void alAvanzarEstado() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una Excursión ", " Elija una fila de la tabla para avanzar su estado. ");
            return;
        }
        try {
            Estado nuevo = repositorio.avanzarEstado(seleccionada.getId());
            filtrar();
            lblMensaje.setText("La excursión " + seleccionada.getId() + " paso a " + nuevo + ".");
        } catch (ReglaNegocioException e) {
            mostrarError("No se puede avanzar el estado ", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarError("Error de Base de Datos ", e.getMessage());
        }
    }

    @FXML
    private void alEliminar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una Excursión ", " Elija una fila de la tabla para eliminarla. ");
            return;
        }
    }

    Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
    confirmacion.setTitle("Confirmar Eliminación. ");
    confirmacion.setHeaderText("¿Desea eliminar Excursión: "+seleccionada.getId()+"?");
    confirmacion.setContentText("¿Esta acción no se puede deshacer. ");

    aplicarEstilo(confirmacion);

    Optional<ButtonType> respuesta = confirmacion.showAndWait();

    if(respuesta.isPresent()&&respuesta.get()==ButtonType.OK)
            try

    {
        repositorio.eliminar(seleccionada);
        filtrar();
        lblMensaje.setText("Excursión " + seleccionada.getId() + " eliminada.");
    } catch(
    ReglaNegocioException e)

    {
        mostrarError("No se puede eliminar.", e.getMessage());
    } catch(
    AccesoDatosException e)

    {
        mostrarError("Error de base de Datos. ", e.getMessage());
    }
}

    private void abrirFormulario(Excursion excursion) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/formulario.fxml"));
            Parent raiz = cargador.load();
            FormularioController controladorForm = cargador.getController();
            controladorForm.setRepositorio(repositorio);
            if (excursion != null) {
                controladorForm.cargarParaEditar(excursion);
            }

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaExcursiones.getScene().getWindow());
            ventana.setTitle(excursion == null ? "Nueva excursión" : "Editar excursión");
            Scene escena = new Scene(raiz, 600, 700);
            escena.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();


            if (controladorForm.isModoGuardado()) {
                filtrar();
                lblMensaje.setText(excursion == null ? "Excursión registrada." : "Excursión actualizada.");
            }
        } catch (IOException e) {
            mostrarError("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }

        private void cargarDatos () {
            try {
                repositorio.recargar();
                filtrar();
            } catch (AccesoDatosException e) {
                mostrarError("Error de base de datos", e.getMessage());
            }
        }
        private void filtrar () {
            if (repositorio == null) {
                return;
            }
            visibles.setAll(repositorio.buscar(txtBuscar.getText()));
        }
        private void alCambiarSeleccion () {
            Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                btnEditar.setDisable(true);
                btnAvanzar.setDisable(true);
                btnEliminar.setDisable(true);
                lblEquipo.setText("");
                return;
            }
        }
        boolean evaluada = seleccionada.getEstado() == Estado.EVALUADA;
        btnEditar.setDisable(evaluada);
        btnAvanzar.setDisable(evaluada);
        btnEliminar.setDisable(evaluada);

        if (seleccionada instanceof RequiereEquipamiento) {
            RequiereEquipamiento conEquipo = (RequiereEquipamiento) seleccionada;
            lblEquipo.setText("Equipo obligatorio por participante: "
                    + String.join(", ", conEquipo.equipamientoObligatorio()) + ".");
        } else {
            lblEquipo.setText("Esta excursión no exige equipamiento especial.");
        }
        if (evaluada) {
            lblEquipo.setText(lblEquipo.getText() + "  (Excursión Evaluada: solo lectura)");
        }
        private void mostrarError (String titulo, String mensaje){
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle(titulo);
            alerta.setHeaderText(titulo);
            alerta.setContentText(mensaje);
            aplicarEstilo(alerta);
            alerta.showAndWait();
        }

        private void aplicarEstilo (Alert alerta) {
            alerta.getDialogPane().getStylesheets()
                    .add(getClass().getResource("/css/estilos.css").toExternalForm());
        }
    }


