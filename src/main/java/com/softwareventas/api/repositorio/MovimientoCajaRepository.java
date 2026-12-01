package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {
    List<MovimientoCaja> findTop100ByTurno_IdCajaTurnoOrderByFechaRegistroDesc(Integer idTurno);
    boolean existsByIdVenta(Integer idVenta);
    Optional<MovimientoCaja> findByIdVenta(Integer idVenta);
    boolean existsByIdDevolucion(Integer idDevolucion);
    boolean existsByIdMovimientoReversado(Long idMovimientoReversado);

    @Query(value = """
        SELECT moneda AS moneda,
               COALESCE(SUM(CASE WHEN tipo = 'INGRESO' THEN monto ELSE 0 END), 0) AS ingresos,
               COALESCE(SUM(CASE WHEN tipo = 'EGRESO' THEN monto ELSE 0 END), 0) AS egresos,
               COALESCE(SUM(CASE WHEN tipo = 'INGRESO' AND metodo_pago = 'EFECTIVO' THEN monto
                                 WHEN tipo = 'EGRESO' AND metodo_pago = 'EFECTIVO' THEN -monto ELSE 0 END), 0) AS efectivoEsperado
        FROM movimiento_caja WHERE id_caja_turno = :idTurno GROUP BY moneda
        """, nativeQuery = true)
    List<ResumenCaja> resumir(@Param("idTurno") Integer idTurno);

    interface ResumenCaja {
        String getMoneda();
        BigDecimal getIngresos();
        BigDecimal getEgresos();
        BigDecimal getEfectivoEsperado();
    }
}
