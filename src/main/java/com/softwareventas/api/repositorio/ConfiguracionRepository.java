package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Configuracion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConfiguracionRepository extends JpaRepository<Configuracion, Integer> {
    Optional<Configuracion> findByClave(String clave);
    boolean existsByClave(String clave);
    boolean existsByClaveAndIdConfiguracionNot(String clave, Integer id);
}