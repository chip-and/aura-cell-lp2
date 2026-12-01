package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Permiso;
import com.softwareventas.api.repositorio.PermisoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PermisoService {

    @Autowired
    private PermisoRepository permisoRepository;

    @Transactional(readOnly = true)
    public List<Permiso> listar() {
        return permisoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Permiso> listarActivos() {
        return permisoRepository.findAll().stream().filter(p -> p.getEstado() != null && p.getEstado()).toList();
    }

    @Transactional(readOnly = true)
    public Permiso obtenerPorId(Integer id) {
        return permisoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Permiso no encontrado con ID: " + id));
    }

    @Transactional
    public Permiso crear(Permiso permiso) {
        if (permisoRepository.existsByNombre(permiso.getNombre())) {
            throw new IllegalArgumentException("Ya existe un permiso con ese nombre");
        }
        permiso.setEstado(true);
        return permisoRepository.save(permiso);
    }

    @Transactional
    public Permiso actualizar(Integer id, Permiso datos) {
        Permiso existente = obtenerPorId(id);
        if (permisoRepository.existsByNombreAndIdPermisoNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otro permiso con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setRecurso(datos.getRecurso());
        existente.setAccion(datos.getAccion());
        existente.setEstado(datos.getEstado());
        return permisoRepository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Permiso existente = obtenerPorId(id);
        existente.setEstado(false);
        permisoRepository.save(existente);
    }
}