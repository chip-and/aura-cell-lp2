package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    Optional<Cliente> findByPersona_Documentos(String numeroDocumento);

    Optional<Cliente> findByPersona_Email(String email);

    List<Cliente> findByActivoTrue();

    Page<Cliente> findByActivoTrue(Pageable pageable);

    @Query("SELECT c FROM Cliente c JOIN c.persona p WHERE c.activo = true AND (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR LOWER(p.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) OR p.documentos LIKE CONCAT('%', :termino, '%'))")
    List<Cliente> buscarPorTermino(@Param("termino") String termino);

    @Query("SELECT c FROM Cliente c JOIN c.persona p WHERE c.activo = true AND (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR LOWER(p.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) OR p.documentos LIKE CONCAT('%', :termino, '%'))")
    Page<Cliente> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT c.idCliente AS idCliente, CONCAT(p.nombre, ' ', p.apellido) AS nombre, p.telefono AS telefono "
            + "FROM Cliente c JOIN c.persona p WHERE c.activo = true AND "
            + "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) "
            + "OR LOWER(p.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) "
            + "OR LOWER(CONCAT(p.nombre, ' ', p.apellido)) LIKE LOWER(CONCAT('%', :termino, '%')) "
            + "OR p.documentos LIKE CONCAT('%', :termino, '%') "
            + "OR p.telefono LIKE CONCAT('%', :termino, '%')) "
            + "ORDER BY p.apellido, p.nombre")
    List<ClienteReparacionOpcion> buscarOpcionesParaReparacion(@Param("termino") String termino, Pageable pageable);

    interface ClienteReparacionOpcion {
        Integer getIdCliente();
        String getNombre();
        String getTelefono();
    }

    boolean existsByPersona_Documentos(String numeroDocumento);

    boolean existsByPersona_Email(String email);

    boolean existsByPersona_DocumentosAndIdClienteNot(String numeroDocumento, Integer id);

    boolean existsByPersona_EmailAndIdClienteNot(String email, Integer id);

    boolean existsByPersona_IdPersona(Integer idPersona);

    boolean existsByPersona_IdPersonaAndIdClienteNot(Integer idPersona, Integer idCliente);
}
