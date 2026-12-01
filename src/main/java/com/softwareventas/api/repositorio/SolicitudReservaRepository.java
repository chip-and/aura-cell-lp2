package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.SolicitudReserva;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SolicitudReservaRepository extends JpaRepository<SolicitudReserva, Integer> {
    List<SolicitudReserva> findTop200ByOrderByFechaSolicitudDesc();
    long countByTelefonoAndFechaSolicitudAfter(String telefono, LocalDateTime desde);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SolicitudReserva s WHERE s.codigoSolicitud = :codigo")
    Optional<SolicitudReserva> findLockedByCodigoSolicitud(@Param("codigo") String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SolicitudReserva s WHERE s.idSolicitud = :id")
    Optional<SolicitudReserva> findLockedById(@Param("id") Integer id);

    @Query("SELECT COALESCE(SUM(s.cantidad), 0) FROM SolicitudReserva s "
            + "WHERE s.celular.idCelular = :idCelular AND "
            + "(s.estado = :estadoReportado OR "
            + "(s.estado IN :estadosActivos AND s.fechaExpiracion > :ahora))")
    Long cantidadReservadaActiva(@Param("idCelular") Integer idCelular,
                                 @Param("estadosActivos") Collection<SolicitudReserva.Estado> estadosActivos,
                                 @Param("estadoReportado") SolicitudReserva.Estado estadoReportado,
                                 @Param("ahora") LocalDateTime ahora);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SolicitudReserva s WHERE s.estado IN :estados AND s.fechaExpiracion <= :ahora")
    List<SolicitudReserva> findVencidasParaActualizar(@Param("estados") Collection<SolicitudReserva.Estado> estados,
                                                      @Param("ahora") LocalDateTime ahora);
}
