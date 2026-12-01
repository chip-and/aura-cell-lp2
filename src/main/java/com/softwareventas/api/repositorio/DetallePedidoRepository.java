package com.softwareventas.api.repositorio;

import com.softwareventas.api.modelo.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByPedido_IdPedido(Integer idPedido);

    List<DetallePedido> findByCelular_IdCelular(Integer idCelular);
}