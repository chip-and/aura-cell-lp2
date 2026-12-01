/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Vistaproductos;
import com.softwareventas.api.repositorio.VistaProductoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class VistaProductoService {

    @Autowired
    private VistaProductoRepository repository;

    public List<Vistaproductos> listar(){
        return repository.findAll();
    }

}