package com.uca.pncparcialfinalrestaurante.services.usuario;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.UsuarioRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse obtenerPorId(Long id);

    UsuarioResponse crear(UsuarioRequest request);

    UsuarioResponse actualizar(Long id, UsuarioRequest request);

    // No se elimina fisicamente: Pedido referencia al usuario como cliente, asi que solo se desactiva.
    UsuarioResponse desactivar(Long id);
}
