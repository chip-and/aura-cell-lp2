package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Presentacion;
import com.softwareventas.api.repositorio.PresentacionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PresentacionService {

    @Autowired
    private PresentacionRepository repository;

    @Transactional(readOnly = true)
    public List<Presentacion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Presentacion> listarActivas() {
        return repository.findAll().stream().filter(p -> p.getEstado() != null && p.getEstado()).toList();
    }

    @Transactional(readOnly = true)
    public Presentacion obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Presentaci\u00f3n no encontrada con ID: " + id));
    }

    @Transactional
    public Presentacion crear(@Valid Presentacion presentacion) {
        if (repository.existsByNombreIgnoreCase(presentacion.getNombre())) {
            throw new IllegalArgumentException("Ya existe una presentaci\u00f3n con ese nombre");
        }
        presentacion.setEstado(true);
        return repository.save(presentacion);
    }

    @Transactional
    public Presentacion actualizar(Integer id, @Valid Presentacion datos) {
        Presentacion existente = obtenerPorId(id);
        if (repository.existsByNombreIgnoreCaseAndIdPresentacionNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otra presentaci\u00f3n con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Presentacion existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }
}