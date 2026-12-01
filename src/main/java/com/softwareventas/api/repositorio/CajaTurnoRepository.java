package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.CajaTurno;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CajaTurnoRepository extends JpaRepository<CajaTurno, Integer> {
    Optional<CajaTurno> findFirstByEstadoOrderByFechaAperturaDesc(CajaTurno.Estado estado);
    List<CajaTurno> findTop30ByOrderByFechaAperturaDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CajaTurno c where c.estado = :estado")
    Optional<CajaTurno> buscarPorEstadoBloqueado(@Param("estado") CajaTurno.Estado estado);
}
