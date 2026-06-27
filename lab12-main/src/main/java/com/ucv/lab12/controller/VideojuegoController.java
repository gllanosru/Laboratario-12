package com.ucv.lab12.controller;

import com.ucv.lab12.config.AppContext;
import com.ucv.lab12.model.Videojuego;
import com.ucv.lab12.service.IDistribuidorService;
import com.ucv.lab12.service.IVideojuegoService;
import com.ucv.lab12.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class VideojuegoController implements Initializable {

    // --- Filtros de Búsqueda ---
    @FXML private TextField txtNombreFiltro;
    @FXML private TextField txtConsolaFiltro;
    @FXML private Button    btnBuscar;

    // --- Acciones de Cabecera ---
    @FXML private Button btnCrear;
    @FXML private Button btnEliminarSeleccionados;
    @FXML private Label  lblTotal;

    // --- Tabla de Datos ---
    @FXML private TableView<Videojuego>              tableView;
    @FXML private TableColumn<Videojuego, Boolean>   colSeleccion;
    @FXML private TableColumn<Videojuego, Integer>   colId;
    @FXML private TableColumn<Videojuego, String>    colNombre;
    @FXML private TableColumn<Videojuego, String>    colConsola;
    @FXML private TableColumn<Videojuego, String>    colGenero;
    @FXML private TableColumn<Videojuego, String>    colClasificacion;
    @FXML private TableColumn<Videojuego, String>    colDescripcion;
    @FXML private TableColumn<Videojuego, Integer>   colIdDesarrollador;
    @FXML private TableColumn<Videojuego, Integer>   colIdDistribuidor;
    @FXML private TableColumn<Videojuego, Void>      colAcciones;

    private final IVideojuegoService videojuegoService;
    private final IDistribuidorService distribuidorService;
    private final ObservableList<Videojuego> data = FXCollections.observableArrayList();

    public VideojuegoController(IVideojuegoService videojuegoService, IDistribuidorService distribuidorService) {
        this.videojuegoService = videojuegoService;
        this.distribuidorService = distribuidorService;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cargarDatos("", "");

        // Búsqueda rápida al presionar Enter en las cajas de texto
        txtNombreFiltro.setOnAction(e -> onBuscar());
        txtConsolaFiltro.setOnAction(e -> onBuscar());
    }

    // -------------------------------------------------------------------------
    // Configuración del Grid y Enlace de Propiedades
    // -------------------------------------------------------------------------

    private void configurarColumnas() {
        tableView.setEditable(true);

        // Configuración del Checkbox de selección por fila
        colSeleccion.setCellValueFactory(cell -> cell.getValue().seleccionadoProperty());
        colSeleccion.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccion));
        colSeleccion.setEditable(true);
        colSeleccion.setSortable(false);

        // Binding directo con las propiedades del Modelo
        colId.setCellValueFactory(new PropertyValueFactory<>("idVideojuego"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colConsola.setCellValueFactory(new PropertyValueFactory<>("consola"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colClasificacion.setCellValueFactory(new PropertyValueFactory<>("clasificacion"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colIdDesarrollador.setCellValueFactory(new PropertyValueFactory<>("idDesarrollador"));
        colIdDistribuidor.setCellValueFactory(new PropertyValueFactory<>("idDistribuidor"));

        // Inicialización de la columna de acciones (Editar / Eliminar)
        colAcciones.setCellFactory(crearCeldaAcciones());
        colAcciones.setSortable(false);

        tableView.setItems(data);
    }

    private Callback<TableColumn<Videojuego, Void>, TableCell<Videojuego, Void>> crearCeldaAcciones() {
        return col -> new TableCell<>() {
            private final Button btnEditar   = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");
            private final HBox   hbox        = new HBox(5, btnEditar, btnEliminar);

            {
                hbox.setAlignment(Pos.CENTER);
                btnEditar.setStyle("-fx-background-color:#1976D2; -fx-text-fill:white; -fx-cursor:hand; -fx-font-size:11px;");
                btnEliminar.setStyle("-fx-background-color:#D32F2F; -fx-text-fill:white; -fx-cursor:hand; -fx-font-size:11px;");

                btnEditar.setOnAction(e -> {
                    Videojuego v = getTableView().getItems().get(getIndex());
                    abrirFormulario(v);
                });
                btnEliminar.setOnAction(e -> {
                    Videojuego v = getTableView().getItems().get(getIndex());
                    confirmarEliminar(v);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        };
    }

    // -------------------------------------------------------------------------
    // Carga e Invocación de Capa de Servicio
    // -------------------------------------------------------------------------

    private void cargarDatos(String nombre, String consola) {
        try {
            List<Videojuego> lista = videojuegoService.buscar(nombre, consola);
            data.setAll(lista);
            lblTotal.setText("Total: " + data.size() + " videojuego(s)");
        } catch (Exception e) {
            AlertUtil.error("Error de conexión", "No se pudieron cargar los videojuegos:\n" + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Acciones FXML
    // -------------------------------------------------------------------------

    @FXML
    private void onBuscar() {
        cargarDatos(txtNombreFiltro.getText(), txtConsolaFiltro.getText());
    }

    @FXML
    private void onCrear() {
        abrirFormulario(null);
    }

    @FXML
    private void onEliminarSeleccionados() {
        List<Integer> ids = data.stream()
                .filter(Videojuego::isSeleccionado)
                .map(Videojuego::getIdVideojuego)
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            AlertUtil.advertencia("Sin selección", "Marque al menos un videojuego para eliminar.");
            return;
        }

        boolean ok = AlertUtil.confirmar("Confirmar eliminación masiva",
                "¿Está seguro de eliminar los " + ids.size() + " videojuegos seleccionados?");
        if (!ok) return;

        try {
            videojuegoService.eliminarSeleccionados(ids);
            cargarDatos(txtNombreFiltro.getText(), txtConsolaFiltro.getText());
            AlertUtil.info("Éxito", "Se eliminaron " + ids.size() + " registro(s) correctamente.");
        } catch (Exception e) {
            AlertUtil.error("Error", "No se pudo completar la eliminación: " + e.getMessage());
        }
    }

    private void confirmarEliminar(Videojuego v) {
        boolean ok = AlertUtil.confirmar("Confirmar eliminación", "¿Eliminar el videojuego: " + v.getNombre() + "?");
        if (!ok) return;

        try {
            videojuegoService.eliminar(v.getIdVideojuego());
            cargarDatos(txtNombreFiltro.getText(), txtConsolaFiltro.getText());
        } catch (Exception e) {
            AlertUtil.error("Error", "No se pudo eliminar el registro: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Despliegue de Ventana Modal (Formulario)
    // -------------------------------------------------------------------------

    private void abrirFormulario(Videojuego videojuego) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ucv/lab12/videojuego-form.fxml"));
            loader.setControllerFactory(AppContext.getInstance()::getController);
            Parent root = loader.load();

            VideojuegoFormController formCtrl = loader.getController();
            formCtrl.setVideojuego(videojuego);
            formCtrl.setOnGuardar(() -> cargarDatos(txtNombreFiltro.getText(), txtConsolaFiltro.getText()));

            Stage modal = new Stage();
            modal.setTitle(videojuego == null ? "Nuevo Videojuego" : "Editar Videojuego");
            modal.setScene(new Scene(root));
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setResizable(false);
            modal.showAndWait();
        } catch (IOException e) {
            AlertUtil.error("Error UI", "No se pudo abrir la ventana del formulario:\n" + e.getMessage());
        }
    }
}