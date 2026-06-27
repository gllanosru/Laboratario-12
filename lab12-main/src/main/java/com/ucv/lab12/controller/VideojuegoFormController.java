package com.ucv.lab12.controller;

import com.ucv.lab12.model.Videojuego;
import com.ucv.lab12.service.IVideojuegoService;
import com.ucv.lab12.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class VideojuegoFormController implements Initializable {

    @FXML private Label    lblTitulo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtConsola;
    @FXML private TextField txtGenero;
    @FXML private TextField txtClasificacion;
    @FXML private TextArea  txtDescripcion;
    @FXML private TextField txtIdDesarrollador; // Nota: Puedes cambiarlo a ComboBox si tienes tabla Desarrollador
    @FXML private TextField txtIdDistribuidor;  // Nota: Puedes cambiarlo a ComboBox según tus laboratorios

    @FXML private Label     lblNombreError;
    @FXML private Label     lblConsolaError;
    @FXML private Label     lblDesarrolladorError;
    @FXML private Label     lblDistribuidorError;

    @FXML private Button    btnGuardar;
    @FXML private Button    btnCancelar;

    private final IVideojuegoService videojuegoService;
    private Videojuego videojuego;
    private Runnable onGuardar;

    public VideojuegoFormController(IVideojuegoService videojuegoService) {
        this.videojuegoService = videojuegoService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        lblNombreError.setVisible(false);
        lblConsolaError.setVisible(false);
        lblDesarrolladorError.setVisible(false);
        lblDistribuidorError.setVisible(false);

        limitarLongitud(txtNombre,        45);
        limitarLongitud(txtConsola,       45);
        limitarLongitud(txtGenero,        45);
        limitarLongitud(txtClasificacion, 45);
        limitarLongitud(txtDescripcion,   45);

        txtNombre.textProperty().addListener((o, v1, v2) -> lblNombreError.setVisible(false));
        txtConsola.textProperty().addListener((o, v1, v2) -> lblConsolaError.setVisible(false));
        txtIdDesarrollador.textProperty().addListener((o, v1, v2) -> lblDesarrolladorError.setVisible(false));
        txtIdDistribuidor.textProperty().addListener((o, v1, v2) -> lblDistribuidorError.setVisible(false));
    }

    public void setVideojuego(Videojuego v) {
        this.videojuego = v;
        if (v != null) {
            lblTitulo.setText("Editar Videojuego");
            txtNombre.setText(v.getNombre());
            txtConsola.setText(v.getConsola());
            txtGenero.setText(v.getGenero() != null ? v.getGenero() : "");
            txtClasificacion.setText(v.getClasificacion() != null ? v.getClasificacion() : "");
            txtDescripcion.setText(v.getDescripcion() != null ? v.getDescripcion() : "");
            txtIdDesarrollador.setText(String.valueOf(v.getIdDesarrollador()));
            txtIdDistribuidor.setText(String.valueOf(v.getIdDistribuidor()));
        } else {
            lblTitulo.setText("Nuevo Videojuego");
        }
    }

    public void setOnGuardar(Runnable callback) {
        this.onGuardar = callback;
    }


    @FXML
    private void onGuardar() {
        if (!validarFormulario()) return;

        Videojuego v = videojuego != null ? videojuego : new Videojuego();
        v.setNombre(txtNombre.getText().trim());
        v.setConsola(txtConsola.getText().trim());
        v.setGenero(txtGenero.getText().trim());
        v.setClasificacion(txtClasificacion.getText().trim());
        v.setDescripcion(txtDescripcion.getText().trim());
        v.setIdDesarrollador(Integer.parseInt(txtIdDesarrollador.getText().trim()));
        v.setIdDistribuidor(Integer.parseInt(txtIdDistribuidor.getText().trim()));

        try {
            if (videojuego == null) {
                videojuegoService.crear(v);
                AlertUtil.info("Éxito", "Videojuego creado exitosamente.");
            } else {
                videojuegoService.actualizar(v);
                AlertUtil.info("Éxito", "Videojuego actualizado exitosamente.");
            }
            if (onGuardar != null) onGuardar.run();
            cerrar();
        } catch (IllegalArgumentException ex) {
            AlertUtil.advertencia("Validación", ex.getMessage());
        } catch (Exception ex) {
            AlertUtil.error("Error", "No se pudo guardar el videojuego:\n" + ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }


    private boolean validarFormulario() {
        boolean ok = true;

        // 1. Validar Nombre
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()) {
            lblNombreError.setText("El Nombre es obligatorio.");
            lblNombreError.setVisible(true);
            txtNombre.requestFocus();
            ok = false;
        }

        // 2. Validar Consola
        if (txtConsola.getText() == null || txtConsola.getText().trim().isEmpty()) {
            lblConsolaError.setText("La Consola es obligatoria.");
            lblConsolaError.setVisible(true);
            if (ok) txtConsola.requestFocus();
            ok = false;
        }

        // 3. Validar ID Desarrollador (Debe ser numérico entero)
        try {
            int idDes = Integer.parseInt(txtIdDesarrollador.getText().trim());
            if (idDes <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            lblDesarrolladorError.setText("ID Desarrollador debe ser un número entero positivo.");
            lblDesarrolladorError.setVisible(true);
            if (ok) txtIdDesarrollador.requestFocus();
            ok = false;
        }

        // 4. Validar ID Distribuidor (Debe ser numérico entero)
        try {
            int idDist = Integer.parseInt(txtIdDistribuidor.getText().trim());
            if (idDist <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            lblDistribuidorError.setText("ID Distribuidor debe ser un número entero positivo.");
            lblDistribuidorError.setVisible(true);
            if (ok) txtIdDistribuidor.requestFocus();
            ok = false;
        }

        return ok;
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    private void limitarLongitud(TextInputControl control, int max) {
        control.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() > max) {
                control.setText(oldVal);
            }
        });
    }
}