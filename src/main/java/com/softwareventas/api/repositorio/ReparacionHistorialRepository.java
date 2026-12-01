package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.ReparacionHistorial;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReparacionHistorialRepository extends JpaRepository<ReparacionHistorial, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<ReparacionHistorial> findByReparacion_IdReparacionOrderByFechaDesc(Long idReparacion);
}
