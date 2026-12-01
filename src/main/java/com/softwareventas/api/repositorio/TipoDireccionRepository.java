package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.TipoDireccion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoDireccionRepository extends JpaRepository<TipoDireccion, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdTipoDireccionNot(String nombre, Integer id);
}