package com.uca.pncparcialfinalrestaurante.repository;

import com.uca.pncparcialfinalrestaurante.entities.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Un Cliente solo ve sus propios pedidos.
    List<Pedido> findByClienteId(Long clienteId);

    // Un Encargado de turno solo ve pedidos de su propia sucursal (mesa -> sucursal).
    List<Pedido> findByMesa_Sucursal_Id(Long sucursalId);
}
