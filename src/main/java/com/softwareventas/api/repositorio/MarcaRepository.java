package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Integer> {

    Optional<Marca> findByNombreIgnoreCase(String nombre);

    List<Marca> findByActivoTrue();

    @Query("SELECT m FROM Marca m WHERE m.activo = true AND LOWER(m.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Marca> buscarPorNombre(@Param("nombre") String nombre);

    boolean existsByNombreIgnoreCase(String nombre);
}