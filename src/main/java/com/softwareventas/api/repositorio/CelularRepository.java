package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Celular;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CelularRepository extends JpaRepository<Celular, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Celular c WHERE c.idCelular = :id")
    Optional<Celular> findLockedById(@Param("id") Integer id);

    Optional<Celular> findByCodigo(String codigo);

    List<Celular> findByActivoTrue();

    List<Celular> findAllByOrderByFechaCreacionDescIdCelularDesc();

    List<Celular> findByActivoTrueOrderByFechaCreacionDescIdCelularDesc();

    List<Celular> findByActivoTrueAndDestacadoTrue();

    @Query("SELECT c FROM Celular c LEFT JOIN FETCH c.marca WHERE c.activo = true ORDER BY c.destacado DESC, c.fechaCreacion DESC")
    List<Celular> listarCatalogoPublico();

    List<Celular> findByMarca_IdMarcaAndActivoTrue(Integer idMarca);

    List<Celular> findByCategoria_IdCategoriaAndActivoTrue(Integer idCategoria);

    List<Celular> findByMarca_IdMarcaAndCategoria_IdCategoriaAndActivoTrue(Integer idMarca, Integer idCategoria);

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND LOWER(c.modelo) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Celular> buscarPorModelo(@Param("termino") String termino);

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND (LOWER(c.modelo) LIKE LOWER(CONCAT('%', :termino, '%')) OR LOWER(c.descripcion) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Celular> buscarPorModeloOrDescripcion(@Param("termino") String termino);

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND c.precioVenta BETWEEN :precioMin AND :precioMax")
    List<Celular> buscarPorRangoPrecio(@Param("precioMin") BigDecimal precioMin, @Param("precioMax") BigDecimal precioMax);

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND c.stock <= c.stockMinimo")
    List<Celular> findProductosStockBajo();

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND c.stock = 0")
    List<Celular> findProductosAgotados();

    Page<Celular> findByActivoTrue(Pageable pageable);

    @Query("SELECT c FROM Celular c WHERE c.activo = true AND LOWER(c.modelo) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<Celular> buscarPorModelo(@Param("termino") String termino, Pageable pageable);

    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdCelularNot(String codigo, Integer idCelular);
}
