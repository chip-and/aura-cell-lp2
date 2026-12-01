package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.MovimientoInventario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {

    List<MovimientoInventario> findByIdProducto(Integer idProducto);

    List<MovimientoInventario> findByIdCelular(Integer idCelular);

    List<MovimientoInventario> findByTipoMovimiento(MovimientoInventario.TipoMovimiento tipo);

    List<MovimientoInventario> findByOrigen(MovimientoInventario.OrigenMovimiento origen);

    List<MovimientoInventario> findByFechaMovimientoBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.fechaMovimiento BETWEEN :inicio AND :fin ORDER BY m.fechaMovimiento DESC")
    Page<MovimientoInventario> findByFechaMovimientoBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.idProducto = :idProducto ORDER BY m.fechaMovimiento DESC")
    Page<MovimientoInventario> findByIdProductoOrderByFechaDesc(Integer idProducto, Pageable pageable);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.idProducto = :idProducto AND m.fechaMovimiento BETWEEN :inicio AND :fin ORDER BY m.fechaMovimiento DESC")
    List<MovimientoInventario> findByIdProductoAndFechaMovimientoBetween(Integer idProducto, LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.idCelular = :idCelular AND m.fechaMovimiento BETWEEN :inicio AND :fin ORDER BY m.fechaMovimiento DESC")
    List<MovimientoInventario> findByIdCelularAndFechaMovimientoBetween(Integer idCelular, LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT SUM(m.cantidad) FROM MovimientoInventario m WHERE m.idProducto = :idProducto AND m.tipoMovimiento = 'ENTRADA'")
    Integer getTotalEntradasByProducto(Integer idProducto);

    @Query("SELECT SUM(m.cantidad) FROM MovimientoInventario m WHERE m.idProducto = :idProducto AND m.tipoMovimiento = 'SALIDA'")
    Integer getTotalSalidasByProducto(Integer idProducto);

    @Query("SELECT m FROM MovimientoInventario m WHERE m.fechaMovimiento BETWEEN :inicio AND :fin AND m.tipoMovimiento = :tipo ORDER BY m.fechaMovimiento DESC")
    List<MovimientoInventario> findByFechaAndTipo(LocalDateTime inicio, LocalDateTime fin, MovimientoInventario.TipoMovimiento tipo);
}