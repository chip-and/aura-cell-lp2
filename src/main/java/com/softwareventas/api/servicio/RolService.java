package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Rol;
import com.softwareventas.api.modelo.Permiso;
import com.softwareventas.api.repositorio.RolRepository;
import com.softwareventas.api.repositorio.PermisoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RolService {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PermisoRepository permisoRepository;

    @Transactional(readOnly = true)
    public List<Rol> listar() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Rol> listarActivos() {
        return rolRepository.findAll().stream().filter(r -> r.getEstado() != null && r.getEstado()).toList();
    }

    @Transactional(readOnly = true)
    public Rol obtenerPorId(Integer id) {
        return rolRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado con ID: " + id));
    }

    @Transactional
    public Rol crear(Rol rol) {
        if (rolRepository.existsByNombre(rol.getNombre())) {
            throw new IllegalArgumentException("Ya existe un rol con ese nombre");
        }
        rol.setEstado(true);
        return rolRepository.save(rol);
    }

    @Transactional
    public Rol actualizar(Integer id, Rol datos) {
        Rol existente = obtenerPorId(id);
        if (rolRepository.existsByNombreAndIdRolNot(datos.getNombre(), id)) {
            throw new IllegalArgumentException("Ya existe otro rol con ese nombre");
        }
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setEstado(datos.getEstado());
        return rolRepository.save(existente);
    }

    @Transactional
    public void asignarPermisos(Integer idRol, java.util.List<Integer> idsPermisos) {
        Rol rol = obtenerPorId(idRol);
        java.util.Set<Permiso> permisos = new java.util.HashSet<>();
        for (Integer id : idsPermisos) {
            permisoRepository.findById(id).ifPresent(permisos::add);
        }
        rol.setPermisos(permisos);
        rolRepository.save(rol);
    }

    @Transactional
    public void eliminar(Integer id) {
        Rol existente = obtenerPorId(id);
        existente.setEstado(false);
        rolRepository.save(existente);
    }
}