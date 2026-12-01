package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoDocumentoRepository extends JpaRepository<TipoDocumento, Integer> {
    boolean existsByDocumentoIgnoreCase(String documento);
    boolean existsByDocumentoIgnoreCaseAndIdtipoDocumentoNot(String documento, Integer id);
}