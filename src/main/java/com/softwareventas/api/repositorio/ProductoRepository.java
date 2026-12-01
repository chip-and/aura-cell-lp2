package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.idproducto = :id")
    Optional<Producto> findLockedById(@Param("id") Integer id);

    List<Producto> findByActivoTrue();

    List<Producto> findByIdmarcaAndActivoTrue(Integer idmarca);

    List<Producto> findByIdcategoriaAndActivoTrue(Integer idcategoria);

    List<Producto> findByIdmarcaAndIdcategoriaAndActivoTrue(Integer idmarca, Integer idcategoria);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Producto> buscarPorTermino(@Param("termino") String termino);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.cantidadTotal <= p.stockMinimo")
    List<Producto> findProductosStockBajo();

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.cantidadTotal = 0")
    List<Producto> findProductosAgotados();

    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdproductoNot(String codigo, Integer id);
}
