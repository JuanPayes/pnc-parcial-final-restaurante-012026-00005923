package com.uca.pncparcialfinalrestaurante.services.sucursal;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.SucursalRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.SucursalResponse;

import java.util.List;

public interface SucursalService {

    List<SucursalResponse> listar();

    SucursalResponse obtenerPorId(Long id);

    SucursalResponse crear(SucursalRequest request);

    SucursalResponse actualizar(Long id, SucursalRequest request);

    // No se elimina fisicamente: Usuario y Mesa referencian la sucursal, asi que solo se desactiva.
    SucursalResponse desactivar(Long id);
}
