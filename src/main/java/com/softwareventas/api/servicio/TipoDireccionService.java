package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.TipoDireccion;
import com.softwareventas.api.repositorio.TipoDireccionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoDireccionService {

    @Autowired
    private TipoDireccionRepository repository;

    @Transactional(readOnly = true)
    public List<TipoDireccion> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public TipoDireccion obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tipo de direcci\u00f3n no encontrado con ID: " + id));
    }

    @Transactional
    public TipoDireccion crear(@Valid TipoDireccion tipo) {
        if (repository.existsByNombreIgnoreCase(tipo.getNombre())) {
            throw new IllegalArgumentException("Ya existe un tipo de direcci\u00f3n con ese nombre");
        }
        tipo.setEstado(true);
        return repository.save(tipo);
    }

    @Transactional
    public TipoDireccion actualizar(Integer id, @Valid TipoDireccion datos) {
        TipoDireccion existente = obtenerPorId(id);
        if (repository.existsByNombreIgnoreCaseAndIdTipoDireccionNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otro tipo de direcci\u00f3n con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        TipoDireccion existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }
}