package com.uca.pncparcialfinalrestaurante.security;

import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import com.uca.pncparcialfinalrestaurante.repository.MesaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Bean invocable desde @PreAuthorize (ej. "@mesaSecurity.esDeSuSucursal(#id, principal)") para la
// autorizacion por atributo: un Encargado de turno solo puede operar mesas de su propia sucursal,
// y eso no se puede resolver mirando solo la URL/rol, hay que cargar la mesa y comparar sucursales.
@Component("mesaSecurity")
@RequiredArgsConstructor
public class MesaSecurity {

    private final MesaRepository mesaRepository;

    public boolean esDeSuSucursal(Long mesaId, UsuarioPrincipal principal) {
        Usuario usuario = principal.getUsuario();
        if (usuario.getSucursal() == null) {
            return false;
        }
        return mesaRepository.findById(mesaId)
                .map(mesa -> mesa.getSucursal().getId().equals(usuario.getSucursal().getId()))
                .orElse(false);
    }
}
