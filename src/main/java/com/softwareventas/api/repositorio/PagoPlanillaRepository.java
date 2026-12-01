package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.PagoPlanilla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PagoPlanillaRepository extends JpaRepository<PagoPlanilla, Integer> {
    List<PagoPlanilla> findByDetalle_IdDetallePlanillaOrderByFechaPagoDesc(Integer idDetallePlanilla);
}
