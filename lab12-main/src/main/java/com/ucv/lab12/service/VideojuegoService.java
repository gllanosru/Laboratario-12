package com.ucv.lab12.service;

import com.ucv.lab12.model.Videojuego;
import com.ucv.lab12.repository.IVideojuegoRepository;

import java.util.List;

public class VideojuegoService implements IVideojuegoService {

    private final IVideojuegoRepository repository;

    public VideojuegoService(IVideojuegoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Videojuego> listar() {
        return repository.findAll();
    }

    @Override
    public List<Videojuego> buscar(String nombre, String consola) {
        return repository.findByFilters(nombre, consola);
    }

    @Override
    public void crear(Videojuego videojuego) {
        validar(videojuego);
        repository.save(videojuego);
    }

    @Override
    public void actualizar(Videojuego videojuego) {
        validar(videojuego);
        repository.update(videojuego);
    }

    @Override
    public void eliminar(int id) {
        repository.delete(id);
    }

    @Override
    public void eliminarSeleccionados(List<Integer> ids) {
        repository.deleteAll(ids);
    }

    @Override
    public void validar(Videojuego v) {
        if (v.getNombre() == null || v.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El Nombre del videojuego es obligatorio.");
        }
        if (v.getConsola() == null || v.getConsola().trim().isEmpty()) {
            throw new IllegalArgumentException("La Consola es obligatoria.");
        }

        if (v.getNombre().trim().length() > 45) {
            throw new IllegalArgumentException("El Nombre no puede superar los 45 caracteres.");
        }
        if (v.getConsola().trim().length() > 45) {
            throw new IllegalArgumentException("La Consola no puede superar los 45 caracteres.");
        }
        if (v.getGenero() != null && v.getGenero().trim().length() > 45) {
            throw new IllegalArgumentException("El Género no puede superar los 45 caracteres.");
        }
        if (v.getClasificacion() != null && v.getClasificacion().trim().length() > 45) {
            throw new IllegalArgumentException("La Clasificación no puede superar los 45 caracteres.");
        }
        if (v.getDescripcion() != null && v.getDescripcion().trim().length() > 45) {
            throw new IllegalArgumentException("La Descripción no puede superar los 45 caracteres.");
        }

        if (v.getIdDistribuidor() <= 0) {
            throw new IllegalArgumentException("Debe asignar un Distribuidor válido al videojuego.");
        }
        if (v.getIdDesarrollador() <= 0) {
            throw new IllegalArgumentException("Debe asignar un Desarrollador válido al videojuego.");
        }
    }
}