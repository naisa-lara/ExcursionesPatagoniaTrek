package org.example.excursionespatagoniatrek.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import org.example.excursionespatagoniatrek.exception.AccesoDatosException;
import org.example.excursionespatagoniatrek.exception.ReglaNegocioException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.excursionespatagoniatrek.model.Estado;
import org.example.excursionespatagoniatrek.model.Excursion;
import org.example.excursionespatagoniatrek.model.RequiereEquipamiento;
import repositorio.ExcursionRepositorio;
import util.FormatoMoneda;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Controlador de la vista principal
 * Cada campo con @FXML está conectado por su fx:id con un componente del archivo FXML.
 * Solo habla con el Repository (nunca con el DAO ni con MySQL).
 */
public class InicioController {

    // ---------- Componentes de la pantalla (vienen del FXML) ----------
    @FXML private TextField txtBuscar;
    @FXML private TableView<Excursion> tablaExcursiones;
    @FXML private TableColumn<Excursion, String> colId;
    @FXML private TableColumn<Excursion, String> colTipo;
    @FXML private TableColumn<Excursion, LocalDate> colFechaSalida;
    @FXML private TableColumn<Excursion, String> colResponsable;
    @FXML private TableColumn<Excursion, String> colDocumento;
    @FXML private TableColumn<Excursion, String> colPais;
    @FXML private TableColumn<Excursion, Estado> colEstado;
    @FXML private TableColumn<Excursion, Integer> colPrecio;
    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblEquipo;
    @FXML private Label lblMensaje;

    // ---------- Datos ----------
    private ExcursionRepositorio repositorio;

    // visibles = lo que se muestra en la tabla (después de buscar).
    // ObservableList: lista que "avisa" a la TableView cuando cambia, para que se redibuje sola.
    private final ObservableList<Excursion> visibles = FXCollections.observableArrayList();

    /** JavaFX llama a initialize() automáticamente justo después de cargar el FXML. */
    @FXML
    public void initialize() {
        // Cada columna sabe qué mostrar llamando al getter con ese nombre: "id" -> getId(), etc.
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colFechaSalida.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getFechaSalida()));
        colResponsable.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getResponsable().getNombreCompleto()));
        colDocumento.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getResponsable().getDocumento()));
        colPais.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getResponsable().getPais()));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecio.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().calcularPrecioExcursion()));

        // El precio llega como número (88000) y lo mostramos como "$ 88.000".
        colPrecio.setCellFactory(columna -> new TableCell<Excursion, Integer>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                } else {
                    setText(FormatoMoneda.formatear(valor));
                }
            }
        });

        tablaExcursiones.setItems(visibles);   // la tabla queda respaldada por la ObservableList

        // Cuando cambia la fila seleccionada, actualizamos botones y el detalle de equipamiento.
        tablaExcursiones.getSelectionModel().selectedItemProperty().addListener((observable, anterior, actual) -> alCambiarSeleccion());

        // Búsqueda en tiempo real: cada vez que cambia el texto se vuelve a filtrar (sin botón).
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> filtrar());

        alCambiarSeleccion();
    }

    /**
     * Main nos entrega el Repository ya armado (con los DAO dentro).
     * Apenas lo recibimos, cargamos los datos en la tabla.
     */
    public void setRepositorio(ExcursionRepositorio repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    // ------------------------------------------------------------------
    // Botones
    // ------------------------------------------------------------------

    @FXML
    private void alAgregar() {
        abrirFormulario(null);   // null = formulario vacío (modo "nuevo")
    }

    @FXML
    private void alEditar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una excursión", "Elija una fila de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);   // le pasamos la excursión al formulario
    }

    @FXML
    private void alAvanzarEstado() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una excursión", "Elija una fila de la tabla para avanzar su estado.");
            return;
        }
        try {
            Estado nuevo = repositorio.avanzarEstado(seleccionada.getId());
            filtrar();   // el repositorio ya se recargó; solo repintamos la tabla
            lblMensaje.setText("La excursión " + seleccionada.getId() + " pasó a " + nuevo + ".");
        } catch (ReglaNegocioException e) {
            mostrarError("No se puede avanzar el estado", e.getMessage());
        } catch (AccesoDatosException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void alEliminar() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una excursión", "Elija una fila de la tabla para eliminarla.");
            return;
        }

        // Alert de confirmación: el usuario debe aceptar antes de borrar.
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la excursión " + seleccionada.getId() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        aplicarEstilo(confirmacion);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionada);   // usa la versión de eliminar que recibe el objeto
                filtrar();
                lblMensaje.setText("Excursión " + seleccionada.getId() + " eliminada.");
            } catch (ReglaNegocioException e) {
                mostrarError("No se puede eliminar", e.getMessage());
            } catch (AccesoDatosException e) {
                mostrarError("Error de base de datos", e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------
    // Formulario (segunda vista)
    // ------------------------------------------------------------------

    /** Abre el formulario en una ventana modal. Si excursion es null registra, si no, edita. */
    private void abrirFormulario(Excursion excursion) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/org/example/excursionespatagoniatrek/ventana_formulario.fxml"));
            Parent raiz = cargador.load();

            // Obtenemos el controlador del formulario y le pasamos lo que necesita.
            FormularioController controladorForm = cargador.getController();
            controladorForm.setRepositorio(repositorio);
            if (excursion != null) {
                controladorForm.cargarParaEditar(excursion);
            }

            Stage ventana = new Stage();                       // ventana nueva
            ventana.initModality(Modality.APPLICATION_MODAL);  // bloquea la ventana principal mientras está abierta
            ventana.initOwner(tablaExcursiones.getScene().getWindow());
            ventana.setTitle(excursion == null ? "Nueva excursión" : "Editar excursión");
            Scene escena = new Scene(raiz, 600, 700);
            escena.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            ventana.setScene(escena);
            ventana.showAndWait();                             // el código se detiene aquí hasta que se cierra

            // Cuando se cierra, si se guardó algo, recargamos la tabla.
            if (controladorForm.isGuardado()) {
                filtrar();   // el formulario guardó por el repositorio, que ya se recargó
                lblMensaje.setText(excursion == null ? "Excursión registrada." : "Excursión actualizada.");
            }
        } catch (IOException e) {
            mostrarError("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Datos, búsqueda y estado de los botones
    // ------------------------------------------------------------------

    /** Le pide al repositorio que relea la base de datos y refresca la tabla. */
    private void cargarDatos() {
        try {
            repositorio.recargar();
            filtrar();
        } catch (AccesoDatosException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    /** Muestra en la tabla solo lo que devuelve el repositorio para el texto escrito. */
    private void filtrar() {
        if (repositorio == null) {
            return;   // todavía no nos entregaron el repositorio
        }
        // setAll reemplaza todo el contenido de la ObservableList; la tabla se redibuja sola.
        visibles.setAll(repositorio.buscar(txtBuscar.getText()));
    }

    /** Activa o desactiva botones según la fila elegida (R1: una Evaluada queda bloqueada). */
    private void alCambiarSeleccion() {
        Excursion seleccionada = tablaExcursiones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            btnEditar.setDisable(true);
            btnAvanzar.setDisable(true);
            btnEliminar.setDisable(true);
            lblEquipo.setText("");
            return;
        }

        boolean evaluada = seleccionada.getEstado() == Estado.EVALUADA;
        btnEditar.setDisable(evaluada);
        btnAvanzar.setDisable(evaluada);
        btnEliminar.setDisable(evaluada);

        // C3: si la excursión implementa RequiereEquipamiento, mostramos su lista.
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
    }

    // ------------------------------------------------------------------

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        aplicarEstilo(alerta);
        alerta.showAndWait();
    }

    // Aplica nuestro CSS también a las alertas, para que mantengan el tema.
    private void aplicarEstilo(Alert alerta) {
        alerta.getDialogPane().getStylesheets()
                .add(getClass().getResource("/css/estilos.css").toExternalForm());
    }
}