package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Integer> {
    List<Trabajador> findByActivoTrue();
    java.util.Optional<Trabajador> findByPersona_IdPersonaAndActivoTrue(Integer idPersona);
    boolean existsByPersona_IdPersona(Integer idPersona);
    boolean existsByPersona_IdPersonaAndIdTrabajadorNot(Integer idPersona, Integer idTrabajador);
}
