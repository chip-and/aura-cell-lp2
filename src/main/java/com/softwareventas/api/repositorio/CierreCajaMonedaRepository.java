package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.CierreCajaMoneda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CierreCajaMonedaRepository extends JpaRepository<CierreCajaMoneda, Integer> {
    List<CierreCajaMoneda> findByTurno_IdCajaTurnoOrderByMonedaAsc(Integer idTurno);
}
