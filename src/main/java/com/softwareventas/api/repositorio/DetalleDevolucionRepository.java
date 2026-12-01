package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.DetalleDevolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DetalleDevolucionRepository extends JpaRepository<DetalleDevolucion, Integer> {
    @Query("select coalesce(sum(d.cantidad), 0) from DetalleDevolucion d where d.idDetalleVenta = :id")
    Integer cantidadDevuelta(@Param("id") Integer idDetalleVenta);
    List<DetalleDevolucion> findByIdDevolucion(Integer idDevolucion);
    List<DetalleDevolucion> findByIdDetalleVenta(Integer idDetalleVenta);
}
