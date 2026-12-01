package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.ConceptoDetallePlanilla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConceptoDetallePlanillaRepository extends JpaRepository<ConceptoDetallePlanilla, Integer> {
    List<ConceptoDetallePlanilla> findByDetalle_IdDetallePlanillaOrderByIdConceptoDetallePlanillaAsc(Integer idDetallePlanilla);
    void deleteByDetalle_IdDetallePlanilla(Integer idDetallePlanilla);
}
