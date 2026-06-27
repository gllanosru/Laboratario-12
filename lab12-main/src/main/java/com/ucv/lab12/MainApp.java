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

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/ucv/lab12/main-view.fxml"));

        loader.setControllerFactory(AppContext.getInstance()::getController);

        Parent root = loader.load();
        Scene scene = new Scene(root);

        stage.setTitle("Sistema de Gestión Integral (Distribución y Videojuegos) - UCV");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    @Override
    public void stop() {
        AppContext.getInstance().destroy();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
