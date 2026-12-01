package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.AreaTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AreaTrabajadorRepository extends JpaRepository<AreaTrabajador, Integer> {
    List<AreaTrabajador> findByActivoTrueOrderByNombreAsc();
    Optional<AreaTrabajador> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
}
