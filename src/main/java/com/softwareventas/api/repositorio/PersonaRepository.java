package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Integer> {
    Optional<Persona> findByDocumentos(String documentos);
    boolean existsByDocumentos(String documentos);
    boolean existsByDocumentosAndIdPersonaNot(String documentos, Integer id);
}
