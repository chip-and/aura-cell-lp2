package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByRolAndActivoTrue(Usuario.Rol rol);
    boolean existsByUsernameAndIdUsuarioNot(String username, Integer id);
    boolean existsByEmailAndIdUsuarioNot(String email, Integer id);
    boolean existsByPersona_IdPersona(Integer idPersona);
    boolean existsByPersona_IdPersonaAndActivoTrue(Integer idPersona);
    boolean existsByPersona_IdPersonaAndIdUsuarioNot(Integer idPersona, Integer idUsuario);
    List<Usuario> findByRolAndActivoTrue(Usuario.Rol rol);
}
