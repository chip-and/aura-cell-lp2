package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Venta;
import com.softwareventas.api.dto.VentaRecienteDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
    boolean existsByIdcomprobante(Integer idcomprobante);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.idventa = :id")
    Optional<Venta> findLockedById(@Param("id") Integer id);
    List<Venta> findByIdcliente(Integer idcliente);

    List<Venta> findByIdcomprobante(Integer idcomprobante);

    Page<Venta> findByEstadoTrue(Pageable pageable);

    @Query("SELECT new com.softwareventas.api.dto.VentaRecienteDto(v.idcomprobante, v.idcliente, "
            + "CONCAT(p.nombre, ' ', p.apellido), v.total, v.fecha) "
            + "FROM Venta v LEFT JOIN v.cliente c LEFT JOIN c.persona p "
            + "WHERE v.estado = true ORDER BY v.fecha DESC, v.idventa DESC")
    List<VentaRecienteDto> findVentasRecientes(Pageable pageable);

    List<Venta> findByFechaBetween(java.sql.Timestamp inicio, java.sql.Timestamp fin);
}
