package com.uca.pncparcialfinalrestaurante.helpers.mappers;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.UsuarioRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    // El password se asigna aparte en la capa de servicio (hasheado con BCrypt), nunca en el mapper.
    public Usuario toEntity(UsuarioRequest request, Sucursal sucursal) {
        return Usuario.builder()
                .nombre(request.nombre())
                .email(request.email())
                .rol(request.rol())
                .sucursal(sucursal)
                .build();
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        Sucursal sucursal = usuario.getSucursal();
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol(),
                sucursal != null ? sucursal.getId() : null,
                sucursal != null ? sucursal.getNombre() : null,
                usuario.isActivo(),
                usuario.getFechaCreacion()
        );
    }
}
