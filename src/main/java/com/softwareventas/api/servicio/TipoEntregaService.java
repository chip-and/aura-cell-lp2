package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.TipoEntrega;
import com.softwareventas.api.repositorio.TipoEntregaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoEntregaService {

    @Autowired
    private TipoEntregaRepository repository;

    @Transactional(readOnly = true)
    public List<TipoEntrega> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public TipoEntrega obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tipo de entrega no encontrado con ID: " + id));
    }

    @Transactional
    public TipoEntrega crear(@Valid TipoEntrega tipo) {
        if (repository.existsByNombreIgnoreCase(tipo.getNombre())) {
            throw new IllegalArgumentException("Ya existe un tipo de entrega con ese nombre");
        }
        tipo.setEstado(true);
        return repository.save(tipo);
    }

    @Transactional
    public TipoEntrega actualizar(Integer id, @Valid TipoEntrega datos) {
        TipoEntrega existente = obtenerPorId(id);
        if (repository.existsByNombreIgnoreCaseAndIdtipoEntregaNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otro tipo de entrega con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        TipoEntrega existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }
}