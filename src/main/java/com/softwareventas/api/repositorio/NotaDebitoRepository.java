package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.NotaDebito;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotaDebitoRepository extends JpaRepository<NotaDebito, Integer> {
    List<NotaDebito> findByIdComprobanteOrigenOrderByFechaEmisionDesc(Integer idComprobanteOrigen);
    boolean existsBySerieAndNumero(String serie, String numero);
}
