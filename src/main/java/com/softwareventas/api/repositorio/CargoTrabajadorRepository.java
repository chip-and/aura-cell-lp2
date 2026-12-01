package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.CargoTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CargoTrabajadorRepository extends JpaRepository<CargoTrabajador, Integer> {
    List<CargoTrabajador> findByActivoTrueOrderByNombreAsc();
    Optional<CargoTrabajador> findByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
}
