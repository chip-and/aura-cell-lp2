package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdRolNot(String nombre, Integer id);
}