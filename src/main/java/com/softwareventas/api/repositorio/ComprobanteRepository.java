package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Integer> {

    @Query(value = """
        SELECT s.id_serie
        FROM series s
        JOIN tipo_comprobantes t ON t.nombre = s.tipo_comprobante
        WHERE s.id_serie = ?1 AND s.activo = TRUE
          AND t.idtipo_comprobantes = ?2 AND t.estado = TRUE
        FOR UPDATE
        """, nativeQuery = true)
    Integer bloquearSerieActivaCompatible(Integer idserie, Integer idtipoComprobante);

    @Query(value = """
        SELECT numero
        FROM comprobante
        WHERE idserie = ?1
        ORDER BY idcomprobante DESC
        LIMIT 1
        """, nativeQuery = true)
    String obtenerUltimoNumero(Integer idserie);

    List<Comprobante> findByIdcliente(Integer idcliente);

    List<Comprobante> findByIdserieAndEstadoTrue(Integer idserie);

    boolean existsByIdserieAndNumero(Integer idserie, String numero);
}
