package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.DetallePlanilla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DetallePlanillaRepository extends JpaRepository<DetallePlanilla, Integer> {
    List<DetallePlanilla> findByPlanilla_IdPlanillaOrderByNombreTrabajadorAsc(Integer idPlanilla);
    Optional<DetallePlanilla> findByIdDetallePlanillaAndPlanilla_IdPlanilla(Integer idDetalle, Integer idPlanilla);
}
