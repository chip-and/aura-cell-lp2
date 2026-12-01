package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.UnidadMedida;
import com.softwareventas.api.repositorio.UnidadMedidaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UnidadMedidaService {

    @Autowired
    private UnidadMedidaRepository repository;

    @Transactional(readOnly = true)
    public List<UnidadMedida> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<UnidadMedida> listarActivas() {
        return repository.findAll().stream().filter(u -> u.getEstado() != null && u.getEstado()).toList();
    }

    @Transactional(readOnly = true)
    public UnidadMedida obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Unidad de medida no encontrada con ID: " + id));
    }

    @Transactional
    public UnidadMedida crear(@Valid UnidadMedida unidad) {
        if (repository.existsByNombreIgnoreCase(unidad.getNombre())) {
            throw new IllegalArgumentException("Ya existe una unidad de medida con ese nombre");
        }
        if (repository.existsBySimboloIgnoreCase(unidad.getSimbolo())) {
            throw new IllegalArgumentException("Ya existe una unidad de medida con ese s\u00edmbolo");
        }
        unidad.setEstado(true);
        return repository.save(unidad);
    }

    @Transactional
    public UnidadMedida actualizar(Integer id, @Valid UnidadMedida datos) {
        UnidadMedida existente = obtenerPorId(id);
        if (repository.existsByNombreIgnoreCaseAndIdUnidadMedidaNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otra unidad de medida con ese nombre");
        }
        if (repository.existsBySimboloIgnoreCaseAndIdUnidadMedidaNot(datos.getSimbolo(), id)) {
            throw new IllegalArgumentException("Ya existe otra unidad de medida con ese s\u00edmbolo");
        }
        existente.setNombre(datos.getNombre());
        existente.setSimbolo(datos.getSimbolo());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        UnidadMedida existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }
}