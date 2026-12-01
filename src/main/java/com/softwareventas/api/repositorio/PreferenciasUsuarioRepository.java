package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.PreferenciasUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenciasUsuarioRepository extends JpaRepository<PreferenciasUsuario, Integer> {
}
