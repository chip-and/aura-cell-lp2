/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Vistaproductos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VistaProductoRepository
        extends JpaRepository<Vistaproductos,Integer>{

}