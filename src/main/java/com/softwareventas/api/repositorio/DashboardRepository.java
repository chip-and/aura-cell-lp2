/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.repositorio;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public long contarClients() {
        String sql = "SELECT COUNT(*) FROM clientes WHERE activo = TRUE";
        Number resultado = (Number) entityManager.createNativeQuery(sql).getSingleResult();
        return resultado.longValue();
    }

    public long contarProducts() {
        String sql = "SELECT COUNT(*) FROM producto WHERE activo = TRUE";
        Number resultado = (Number) entityManager.createNativeQuery(sql).getSingleResult();
        return resultado.longValue();
    }

    public long contarVentas() {
        String sql = "SELECT COUNT(*) FROM venta WHERE estado = TRUE";
        Number resultado = (Number) entityManager.createNativeQuery(sql).getSingleResult();
        return resultado.longValue();
    }

    public BigDecimal calcularVentasHoy() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM venta WHERE estado = TRUE AND DATE(fecha) = CURRENT_DATE";
        Object resultado = entityManager.createNativeQuery(sql).getSingleResult();
        if (resultado == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(resultado.toString());
    }

    public long contarStockBajo() {
        String sql = "SELECT COUNT(*) FROM producto WHERE activo = TRUE AND cantidad_total IS NOT NULL "
                + "AND stock_minimo IS NOT NULL AND cantidad_total <= stock_minimo";
        Number resultado = (Number) entityManager.createNativeQuery(sql).getSingleResult();
        return resultado.longValue();
    }
}
