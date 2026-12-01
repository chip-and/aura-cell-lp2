package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Planilla;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlanillaRepository extends JpaRepository<Planilla, Integer> {
    List<Planilla> findAllByOrderByPeriodoAnioDescPeriodoMesDesc();
    boolean existsByPeriodoAnioAndPeriodoMes(Integer anio, Integer mes);
}
