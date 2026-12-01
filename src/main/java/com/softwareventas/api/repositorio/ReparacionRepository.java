package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Reparacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReparacionRepository extends JpaRepository<Reparacion, Long> {
    @EntityGraph(attributePaths = {"cliente", "cliente.persona", "tecnico"})
    List<Reparacion> findAllByOrderByFechaIngresoDesc();

    @EntityGraph(attributePaths = {"cliente", "cliente.persona", "tecnico"})
    List<Reparacion> findByTecnico_IdUsuarioOrderByFechaIngresoDesc(Integer idTecnico);

    @EntityGraph(attributePaths = {"cliente", "cliente.persona", "tecnico", "creadoPor"})
    List<Reparacion> findByCreadoPor_IdUsuarioOrderByFechaIngresoDesc(Integer idVendedor);

    @EntityGraph(attributePaths = {"cliente", "cliente.persona", "tecnico"})
    Optional<Reparacion> findByIdReparacion(Long idReparacion);
}
