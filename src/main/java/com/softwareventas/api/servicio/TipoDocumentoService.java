package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.TipoDocumento;
import com.softwareventas.api.repositorio.TipoDocumentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoDocumentoService {

    @Autowired
    private TipoDocumentoRepository repository;

    @Transactional(readOnly = true)
    public List<TipoDocumento> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public TipoDocumento obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Tipo de documento no encontrado con ID: " + id));
    }

    @Transactional
    public TipoDocumento crear(@Valid TipoDocumento tipo) {
        if (repository.existsByDocumentoIgnoreCase(tipo.getDocumento())) {
            throw new IllegalArgumentException("Ya existe un tipo de documento con ese nombre");
        }
        tipo.setEstado(true);
        return repository.save(tipo);
    }

    @Transactional
    public TipoDocumento actualizar(Integer id, @Valid TipoDocumento datos) {
        TipoDocumento existente = obtenerPorId(id);
        if (repository.existsByDocumentoIgnoreCaseAndIdtipoDocumentoNot(datos.getDocumento(), id)) {
            throw new IllegalArgumentException("Ya existe otro tipo de documento con ese nombre");
        }
        existente.setDocumento(datos.getDocumento());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        TipoDocumento existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }
}