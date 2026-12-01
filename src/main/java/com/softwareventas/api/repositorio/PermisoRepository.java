package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermisoRepository extends JpaRepository<Permiso, Integer> {
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdPermisoNot(String nombre, Integer id);
}