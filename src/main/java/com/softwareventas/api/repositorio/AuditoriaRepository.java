package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {}
