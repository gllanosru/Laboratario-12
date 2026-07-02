package com.ucv.lab12.config;

import com.ucv.lab12.repository.DeudaDocenteRepository;
import com.ucv.lab12.service.DeudaDocenteService;
import com.ucv.lab12.controller.DeudaController;
import com.ucv.lab12.controller.DeudaFormController;

public class AppContext {

    private static AppContext instance;

    private final DatabaseConfig dbConfig;
    private final DeudaDocenteRepository repository;
    private final DeudaDocenteService service;

    private AppContext() {
        this.dbConfig = new DatabaseConfig();
        this.repository = new DeudaDocenteRepository(dbConfig);
        this.service = new DeudaDocenteService(repository);
    }

    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public Object getController(Class<?> type) {
        if (type == DeudaController.class) {
            return new DeudaController(service);
        }
        if (type == DeudaFormController.class) {
            return new DeudaFormController(service);
        }

        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Error fatal en el AppContext al instanciar: " + type.getName(), e);
        }
    }

    public void destroy() {
        dbConfig.close();
    }
}