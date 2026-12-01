package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Persona;
import com.softwareventas.api.repositorio.PersonaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonaService {

    @Autowired
    private PersonaRepository repository;

    @Transactional(readOnly = true)
    public List<Persona> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Persona> listarActivos() {
        return repository.findAll().stream().filter(p -> p.getEstado() != null && p.getEstado()).toList();
    }

    @Transactional(readOnly = true)
    public Persona obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada con ID: " + id));
    }

    @Transactional
    public Persona crear(@Valid Persona persona) {
        persona.setDocumentos(persona.getDocumentos().trim());
        persona.setEmail(normalizarEmail(persona.getEmail()));
        if (repository.existsByDocumentos(persona.getDocumentos())) {
            throw new IllegalArgumentException("Ya existe una persona con ese n\u00famero de documento");
        }
        persona.setEstado(true);
        return repository.save(persona);
    }

    @Transactional
    public Persona actualizar(Integer id, @Valid Persona datos) {
        Persona existente = obtenerPorId(id);
        datos.setDocumentos(datos.getDocumentos().trim());
        datos.setEmail(normalizarEmail(datos.getEmail()));
        if (repository.existsByDocumentosAndIdPersonaNot(datos.getDocumentos(), id)) {
            throw new IllegalArgumentException("Ya existe otra persona con ese n\u00famero de documento");
        }
        existente.setNombre(datos.getNombre());
        existente.setApellido(datos.getApellido());
        existente.setDocumentos(datos.getDocumentos());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        existente.setIdtipoDocumento(datos.getIdtipoDocumento());
        existente.setIdtipoPersona(datos.getIdtipoPersona());
        existente.setEstado(datos.getEstado());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Persona existente = obtenerPorId(id);
        existente.setEstado(false);
        repository.save(existente);
    }

    private String normalizarEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim();
    }
}
