package com.example.proyecto_examen_transversal_alonso_gajardo.controller;

import com.example.proyecto_examen_transversal_alonso_gajardo.HelloApplication;
import com.example.proyecto_examen_transversal_alonso_gajardo.dao.TallerRepository;
import com.example.proyecto_examen_transversal_alonso_gajardo.model.Consola;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Consola> tablaConsolas;
    @FXML private TableColumn<Consola, String> colCodigo;
    @FXML private TableColumn<Consola, String> colTipo;
    @FXML private TableColumn<Consola, String> colEquipo;
    @FXML private TableColumn<Consola, String> colPropietario;
    @FXML private TableColumn<Consola, String> colEstado;
    @FXML private TableColumn<Consola, String> colGarantia;
    @FXML private TableColumn<Consola, String> colCosto;
    @FXML private Label lblTotalConsolas;
    @FXML private Label lblTotalPresupuesto;

    private final TallerRepository repository = new TallerRepository();
    private final ObservableList<Consola> listaMaster = FXCollections.observableArrayList();
    private FilteredList<Consola> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todas", "Sobremesa", "Portátil", "Híbrida"));
        cmbFiltroTipo.setValue("Todas");

        configurarColumnas();
        listaFiltrada = new FilteredList<>(listaMaster, p -> true);
        tablaConsolas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoConsola()));
        colEquipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo() + " (" + data.getValue().getAnioFabricacion() + ")"));
        colPropietario.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPropietario().toString()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().toString()));
        colGarantia.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().calcularDiasGarantia() + " días"));
        colCosto.setCellValueFactory(data -> {
            double valor = repository.calcularValorFinalConDescuento(data.getValue(), listaMaster);
            return new SimpleStringProperty(formatoMoneda.format(valor));
        });
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMaster.setAll(repository.obtenerTodasLasConsolas());
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las consolas desde MySQL:\n" + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(c -> {
            boolean coincideTipo = tipoSeleccionado == null || tipoSeleccionado.equals("Todas")
                    || c.getTipoConsola().equalsIgnoreCase(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                    || c.getCodigo().toLowerCase().contains(texto)
                    || c.getMarca().toLowerCase().contains(texto)
                    || c.getModelo().toLowerCase().contains(texto)
                    || c.getPropietario().getRut().toLowerCase().contains(texto)
                    || c.getPropietario().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarResumen();
    }

    private void actualizarResumen() {
        int total = listaFiltrada.size();
        double suma = 0;
        for (Consola c : listaFiltrada) {
            suma += repository.calcularValorFinalConDescuento(c, listaMaster);
        }
        lblTotalConsolas.setText("Total consolas mostradas: " + total);
        lblTotalPresupuesto.setText("Presupuesto acumulado: " + formatoMoneda.format(suma));
    }

    @FXML
    private void onNuevaConsola() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarConsola() {
        Consola seleccionada = tablaConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una consola de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarConsola() {
        Consola seleccionada = tablaConsolas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una consola de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la consola " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarConsola(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Consola consolaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("form-consola-view.fxml"));
            Scene scene = new Scene(loader.load());
            FormConsolaController controller = loader.getController();
            controller.inicializarDatos(repository, consolaEditar);

            Stage stage = new Stage();
            stage.setTitle(consolaEditar == null ? "Registrar Nueva Consola" : "Editar Consola " + consolaEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
