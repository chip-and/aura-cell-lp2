/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.DashboardResponse;
import com.softwareventas.api.repositorio.DashboardRepository;
import com.softwareventas.api.repositorio.VentaRepository;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    @Autowired
    private DashboardRepository dashboardRepository;

    @Autowired
    private VentaRepository ventaRepository;

    public DashboardResponse obtenerResumen() {

        long totalClients = dashboardRepository.contarClients();
        long totalProducts = dashboardRepository.contarProducts();
        long totalVentas = dashboardRepository.contarVentas();
        BigDecimal ventasHoy = dashboardRepository.calcularVentasHoy();
        long productosStockBajo = dashboardRepository.contarStockBajo();

        DashboardResponse respuesta = new DashboardResponse(
                totalClients,
                totalProducts,
                totalVentas,
                ventasHoy,
                productosStockBajo
        );
        respuesta.setVentasRecientes(ventaRepository.findVentasRecientes(PageRequest.of(0, 6)));
        return respuesta;
    }
}
