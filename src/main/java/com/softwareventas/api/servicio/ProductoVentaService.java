/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author JOSE
 */
package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.ProductoVenta;
import com.softwareventas.api.repositorio.ProductoVentaRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductoVentaService {

    @Autowired
    ProductoVentaRepository repository;

    public List<ProductoVenta> listar() {
        return repository.findAll();
    }

}
