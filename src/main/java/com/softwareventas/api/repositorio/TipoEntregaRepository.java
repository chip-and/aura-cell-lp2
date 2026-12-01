package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.TipoEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoEntregaRepository extends JpaRepository<TipoEntrega, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdtipoEntregaNot(String nombre, Integer id);
}