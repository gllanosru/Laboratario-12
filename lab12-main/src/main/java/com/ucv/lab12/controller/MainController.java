package com.ucv.lab12.controller;

import com.ucv.lab12.config.AppContext;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        // Carga el CRUD 1 por defecto al arrancar el programa
        onMostrarCrud1();
    }

    @FXML
    private void onMostrarCrud1() {
        cambiarVista("/com/ucv/lab12/distribuidor-view.fxml");
    }

    @FXML
    private void onMostrarCrud2() {
        cambiarVista("/com/ucv/lab12/videojuego-view.fxml");
    }

    private void cambiarVista(String fxmlPath) {
        try {
            contentArea.getChildren().clear(); // Limpia la vista anterior
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(AppContext.getInstance()::getController);
            Parent view = loader.load();
            contentArea.getChildren().add(view); // Inyecta la nueva vista
        } catch (IOException e) {
            System.err.println("Error al cambiar de vista: " + e.getMessage());
        }
    }
}