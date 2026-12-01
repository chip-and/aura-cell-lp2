package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.HistorialSueldoTrabajador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HistorialSueldoTrabajadorRepository extends JpaRepository<HistorialSueldoTrabajador, Integer> {
    List<HistorialSueldoTrabajador> findByTrabajador_IdTrabajadorOrderByFechaVigenciaDesc(Integer idTrabajador);
    Optional<HistorialSueldoTrabajador> findTopByTrabajador_IdTrabajadorAndFechaVigenciaLessThanEqualOrderByFechaVigenciaDesc(Integer idTrabajador, LocalDate fecha);
    boolean existsByTrabajador_IdTrabajadorAndFechaVigencia(Integer idTrabajador, LocalDate fecha);
    Optional<HistorialSueldoTrabajador> findTopByTrabajador_IdTrabajadorOrderByFechaVigenciaDesc(Integer idTrabajador);
}
