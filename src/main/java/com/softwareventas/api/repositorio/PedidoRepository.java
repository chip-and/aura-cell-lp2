package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    Optional<Pedido> findByNumeroPedido(String numeroPedido);

    List<Pedido> findByCliente_IdCliente(Integer idCliente);

    List<Pedido> findByEstado(Pedido.EstadoPedido estado);

    List<Pedido> findByCliente_IdClienteAndEstado(Integer idCliente, Pedido.EstadoPedido estado);

    @Query("SELECT p FROM Pedido p WHERE p.fechaPedido BETWEEN :fechaInicio AND :fechaFin ORDER BY p.fechaPedido DESC")
    List<Pedido> findByFechaPedidoBetween(@Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin);

    @Query("SELECT p FROM Pedido p WHERE p.fechaPedido BETWEEN :fechaInicio AND :fechaFin ORDER BY p.fechaPedido DESC")
    Page<Pedido> findByFechaPedidoBetween(@Param("fechaInicio") LocalDateTime fechaInicio, @Param("fechaFin") LocalDateTime fechaFin, Pageable pageable);

    @Query("SELECT p FROM Pedido p ORDER BY p.fechaPedido DESC")
    Page<Pedido> findAllOrderByFechaPedidoDesc(Pageable pageable);

    @Query("SELECT p FROM Pedido p WHERE p.cliente.idCliente = :idCliente ORDER BY p.fechaPedido DESC")
    Page<Pedido> findByClienteOrderByFechaPedidoDesc(@Param("idCliente") Integer idCliente, Pageable pageable);

    boolean existsByNumeroPedido(String numeroPedido);
}