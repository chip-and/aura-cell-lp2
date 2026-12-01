package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {
    List<DetalleVenta> findByIdcomprobante(Integer idcomprobante);
}