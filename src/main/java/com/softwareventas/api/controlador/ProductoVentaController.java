package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.ProductoVenta;
import com.softwareventas.api.servicio.ProductoVentaService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin("*")
public class ProductoVentaController {

    @Autowired
    ProductoVentaService service;

    @GetMapping("/vw_productos_venta")
    public List<ProductoVenta> listar() {
        return service.listar();
    }

}