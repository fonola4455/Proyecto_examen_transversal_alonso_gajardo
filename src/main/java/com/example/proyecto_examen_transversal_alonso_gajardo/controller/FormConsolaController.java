package com.example.proyecto_examen_transversal_alonso_gajardo.controller;

import com.example.proyecto_examen_transversal_alonso_gajardo.dao.TallerRepository;
import com.example.proyecto_examen_transversal_alonso_gajardo.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormConsolaController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombrePropietario;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoConsola;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtProblema;
    @FXML private ComboBox<EstadoReparacion> cmbEstado;
    @FXML private TextField txtConsumo;
    @FXML private ComboBox<TipoAlmacenamiento> cmbAlmacenamiento;
    @FXML private TextField txtVoltaje;
    @FXML private TextField txtPantalla;

    private TallerRepository repository;
    private Consola consolaEnEdicion;

    @FXML
    public void initialize() {
        cmbTipoConsola.setItems(FXCollections.observableArrayList("Sobremesa", "Portátil", "Híbrida"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoReparacion.values()));
        cmbEstado.setValue(EstadoReparacion.INGRESADA);
        cmbAlmacenamiento.setItems(FXCollections.observableArrayList(TipoAlmacenamiento.values()));

        cmbTipoConsola.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        cmbTipoConsola.setValue("Sobremesa");
    }

    public void inicializarDatos(TallerRepository repository, Consola consolaEditar) {
        this.repository = repository;
        this.consolaEnEdicion = consolaEditar;

        if (consolaEditar != null) {
            lblTituloFormulario.setText("Editar Consola: " + consolaEditar.getCodigo());
            txtCodigo.setText(consolaEditar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipoConsola.setDisable(true);

            txtRut.setText(consolaEditar.getPropietario().getRut());
            txtRut.setDisable(true);
            txtNombrePropietario.setText(consolaEditar.getPropietario().getNombreCompleto());
            txtTelefono.setText(consolaEditar.getPropietario().getTelefono());

            txtMarca.setText(consolaEditar.getMarca());
            txtModelo.setText(consolaEditar.getModelo());
            txtAnio.setText(String.valueOf(consolaEditar.getAnioFabricacion()));
            txtProblema.setText(consolaEditar.getProblemaReportado());
            cmbEstado.setValue(consolaEditar.getEstado());
            cmbTipoConsola.setValue(consolaEditar.getTipoConsola());

            if (consolaEditar instanceof ConsolaSobremesa) {
                ConsolaSobremesa s = (ConsolaSobremesa) consolaEditar;
                txtConsumo.setText(String.valueOf(s.getConsumoEnergetico()));
                cmbAlmacenamiento.setValue(s.getTipoAlmacenamiento());
            } else if (consolaEditar instanceof ConsolaPortatil) {
                ConsolaPortatil p = (ConsolaPortatil) consolaEditar;
                txtVoltaje.setText(String.valueOf(p.getVoltajeBateria()));
                txtPantalla.setText(String.valueOf(p.getTamanoPantallaPulgadas()));
            } else if (consolaEditar instanceof ConsolaHibrida) {
                ConsolaHibrida h = (ConsolaHibrida) consolaEditar;
                txtConsumo.setText(String.valueOf(h.getConsumoEnergetico()));
                txtVoltaje.setText(String.valueOf(h.getVoltajeBateria()));
            }
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        if (tipo == null) return;
        boolean esSobremesa = tipo.equals("Sobremesa");
        boolean esPortatil = tipo.equals("Portátil");
        boolean esHibrida = tipo.equals("Híbrida");

        txtConsumo.setDisable(!(esSobremesa || esHibrida));
        cmbAlmacenamiento.setDisable(!esSobremesa);
        txtVoltaje.setDisable(!(esPortatil || esHibrida));
        txtPantalla.setDisable(!esPortatil);

        if (txtConsumo.isDisabled()) txtConsumo.clear();
        if (cmbAlmacenamiento.isDisabled()) cmbAlmacenamiento.setValue(null);
        if (txtVoltaje.isDisabled()) txtVoltaje.clear();
        if (txtPantalla.isDisabled()) txtPantalla.clear();
    }

    @FXML
    private void onGuardar() {
        try {
            Propietario propietario = new Propietario(
                    txtRut.getText(),
                    txtNombrePropietario.getText(),
                    txtTelefono.getText()
            );

            String codigo = txtCodigo.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            String problema = txtProblema.getText();
            EstadoReparacion estado = cmbEstado.getValue();
            String tipo = cmbTipoConsola.getValue();

            Consola consola;
            switch (tipo) {
                case "Sobremesa":
                    double consumoS = Double.parseDouble(txtConsumo.getText().trim());
                    TipoAlmacenamiento alm = cmbAlmacenamiento.getValue();
                    consola = new ConsolaSobremesa(codigo, marca, modelo, anio, problema, estado, propietario, consumoS, alm);
                    break;
                case "Portátil":
                    double voltajeP = Double.parseDouble(txtVoltaje.getText().trim());
                    double pantalla = Double.parseDouble(txtPantalla.getText().trim());
                    consola = new ConsolaPortatil(codigo, marca, modelo, anio, problema, estado, propietario, voltajeP, pantalla);
                    break;
                case "Híbrida":
                    double consumoH = Double.parseDouble(txtConsumo.getText().trim());
                    double voltajeH = Double.parseDouble(txtVoltaje.getText().trim());
                    consola = new ConsolaHibrida(codigo, marca, modelo, anio, problema, estado, propietario, consumoH, voltajeH);
                    break;
                default:
                    throw new ValidacionException("Debe seleccionar un tipo de consola válido.");
            }

            if (consolaEnEdicion == null) {
                repository.registrarConsola(consola);
            } else {
                repository.actualizarConsola(consola);
            }

            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Formato numérico inválido", "Verifica que el año, consumo, voltaje o pantalla sean números válidos.");
        } catch (ValidacionException e) {
            mostrarError("Error de validación", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de Base de Datos", "No se pudo guardar en MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
