package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Compra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

public interface CompraRepository extends JpaRepository<Compra, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compra c where c.idCompra = :id")
    Optional<Compra> findLockedById(@Param("id") Integer id);
    List<Compra> findAllByOrderByFechaCompraDesc();
    List<Compra> findByFechaCompraBetweenOrderByFechaCompraDesc(LocalDateTime inicio, LocalDateTime fin);
    boolean existsByNumeroCompra(String numeroCompra);
}
