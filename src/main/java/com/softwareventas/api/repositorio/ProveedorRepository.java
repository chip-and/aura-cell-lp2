package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    boolean existsByDocumento(String documento);
    boolean existsByDocumentoAndIdNot(String documento, Integer id);
}
