package com.ucv.lab12;

import com.ucv.lab12.config.AppContext;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ucv/lab12/deuda-view.fxml"));

        loader.setControllerFactory(AppContext.getInstance()::getController);

        Parent root = loader.load();
        Scene scene = new Scene(root);

        stage.setTitle("Sistema de Control de Deudas Administrativas v1.0 - UGEL Ilo");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}