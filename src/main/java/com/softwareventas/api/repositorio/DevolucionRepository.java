package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DevolucionRepository extends JpaRepository<Devolucion, Integer> {
    List<Devolucion> findByIdVentaOrderByFechaDesc(Integer idVenta);
}
