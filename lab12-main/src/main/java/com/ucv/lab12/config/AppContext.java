package com.ucv.lab12.config;

import com.ucv.lab12.controller.MainController;
import com.ucv.lab12.controller.DistribuidorController;
import com.ucv.lab12.controller.DistribuidorFormController;
import com.ucv.lab12.controller.VideojuegoController;
import com.ucv.lab12.controller.VideojuegoFormController;
import com.ucv.lab12.repository.DistribuidorRepository;
import com.ucv.lab12.repository.IDistribuidorRepository;
import com.ucv.lab12.repository.VideojuegoRepository;
import com.ucv.lab12.repository.IVideojuegoRepository;
import com.ucv.lab12.service.DistribuidorService;
import com.ucv.lab12.service.IDistribuidorService;
import com.ucv.lab12.service.VideojuegoService;
import com.ucv.lab12.service.IVideojuegoService;


/**
 * Contenedor de Inyección de Dependencias (DI).
 * Instancia y conecta todas las capas: config → repository → service → controller.
 */
public class AppContext {

    private static AppContext instance;

    private final DatabaseConfig dbConfig;
    private final IDistribuidorRepository distribuidorRepository;
    private final IDistribuidorService distribuidorService;
    private final IVideojuegoRepository videojuegoRepository;
    private final IVideojuegoService videojuegoService;

    private AppContext() {
        this.dbConfig               = new DatabaseConfig();
        this.distribuidorRepository = new DistribuidorRepository(dbConfig);
        this.distribuidorService    = new DistribuidorService(distribuidorRepository);
        this.videojuegoRepository = new VideojuegoRepository(dbConfig);
        this.videojuegoService    = new VideojuegoService(videojuegoRepository);
    }

    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    /**
     * Factory de controladores para FXMLLoader.setControllerFactory().
     * Inyecta el servicio en cada controlador.
     */
    public Object getController(Class<?> type) {
        // --- Mapeo CRUD 1 (Distribuidor) ---
        if (type == DistribuidorController.class) {
            return new DistribuidorController(distribuidorService);
        }
        if (type == DistribuidorFormController.class) {
            return new DistribuidorFormController(distribuidorService);
        }

        // --- Mapeo CRUD 2 (Videojuego) ---
        if (type == VideojuegoController.class) {
            return new VideojuegoController(videojuegoService, distribuidorService);
        }
        if (type == VideojuegoFormController.class) {
            return new VideojuegoFormController(videojuegoService);
        }
        if (type == MainController.class) {
            return new MainController();
        }
        // El error saltó aquí abajo porque no entró en el "if" de DistribuidorController
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el controlador: " + type.getName(), e);
        }
    }

    public IDistribuidorService getDistribuidorService() {
        return distribuidorService;
    }
    public IVideojuegoService getVideojuegoService() {
        return videojuegoService;
    }

    public void destroy() {
        dbConfig.close();
    }
}
