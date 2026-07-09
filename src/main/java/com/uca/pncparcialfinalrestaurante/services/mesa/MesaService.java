package com.uca.pncparcialfinalrestaurante.services.mesa;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.MesaRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.MesaResponse;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;

import java.util.List;

public interface MesaService {

    List<MesaResponse> listarPorSucursal(Long sucursalId);

    MesaResponse obtenerPorId(Long id);

    MesaResponse crear(MesaRequest request);

    MesaResponse actualizar(Long id, MesaRequest request);

    // Reemplaza al "eliminar": una mesa fuera de servicio no se borra (Pedido la referencia),
    // simplemente deja de estar disponible para nuevos pedidos.
    MesaResponse cambiarEstado(Long id, EstadoMesa estado);
}
