package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Notificacion;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {
    List<Notificacion> findTop30ByIdUsuarioOrderByFechaCreacionDescIdNotificacionDesc(Integer idUsuario);
    long countByIdUsuarioAndLeidaFalse(Integer idUsuario);
    Optional<Notificacion> findByIdNotificacionAndIdUsuario(Integer idNotificacion, Integer idUsuario);
    @Modifying
    @Query("update Notificacion n set n.leida = true where n.idUsuario = :idUsuario and n.leida = false")
    int marcarTodasLeidas(@Param("idUsuario") Integer idUsuario);
}
