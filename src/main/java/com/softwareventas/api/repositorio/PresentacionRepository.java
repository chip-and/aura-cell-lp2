package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Presentacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresentacionRepository extends JpaRepository<Presentacion, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdPresentacionNot(String nombre, Integer id);
}