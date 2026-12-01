/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Vistaproductos;
import com.softwareventas.api.servicio.VistaProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vista_productos")
@CrossOrigin(origins = "*")
public class VistaProductoController {

    @Autowired
    private VistaProductoService vistaProductoService;

    @GetMapping
    public List<Vistaproductos> listar() {
        return vistaProductoService.listar();
    }

}