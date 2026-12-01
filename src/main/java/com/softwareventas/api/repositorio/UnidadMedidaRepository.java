package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.UnidadMedida;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsBySimboloIgnoreCase(String simbolo);
    boolean existsByNombreIgnoreCaseAndIdUnidadMedidaNot(String nombre, Integer id);
    boolean existsBySimboloIgnoreCaseAndIdUnidadMedidaNot(String simbolo, Integer id);
}