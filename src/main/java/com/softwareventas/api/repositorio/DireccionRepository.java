package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.modelo.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DireccionRepository extends JpaRepository<Direccion, Integer>{
    List<Direccion> findByCliente(Cliente cliente);
    List<Direccion> findByClienteIdCliente(Integer idCliente);
    boolean existsByDireccionAndClienteIdClienteAndIdDireccionNot(String direccion, Integer idCliente, Integer idDireccion);
}