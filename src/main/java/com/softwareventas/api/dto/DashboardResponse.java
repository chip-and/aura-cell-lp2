/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardResponse {

    private long totalClientes;
    private long totalProductos;
    private long totalVentas;
    private BigDecimal ventasHoy;
    private long productosStockBajo;
    private List<VentaRecienteDto> ventasRecientes = List.of();

    public DashboardResponse() {
    }

    public DashboardResponse(
            long totalClientes,
            long totalProductos,
            long totalVentas,
            BigDecimal ventasHoy,
            long productosStockBajo) {

        this.totalClientes = totalClientes;
        this.totalProductos = totalProductos;
        this.totalVentas = totalVentas;
        this.ventasHoy = ventasHoy;
        this.productosStockBajo = productosStockBajo;
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public void setTotalClientes(long totalClientes) {
        this.totalClientes = totalClientes;
    }

    public long getTotalProductos() {
        return totalProductos;
    }

    public void setTotalProductos(long totalProductos) {
        this.totalProductos = totalProductos;
    }

    public long getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(long totalVentas) {
        this.totalVentas = totalVentas;
    }

    public BigDecimal getVentasHoy() {
        return ventasHoy;
    }

    public void setVentasHoy(BigDecimal ventasHoy) {
        this.ventasHoy = ventasHoy;
    }

    public long getProductosStockBajo() {
        return productosStockBajo;
    }

    public void setProductosStockBajo(long productosStockBajo) {
        this.productosStockBajo = productosStockBajo;
    }

    public List<VentaRecienteDto> getVentasRecientes() {
        return ventasRecientes;
    }

    public void setVentasRecientes(List<VentaRecienteDto> ventasRecientes) {
        this.ventasRecientes = ventasRecientes;
    }
}
