package com.uca.pncparcialfinalrestaurante.services.usuario;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.UsuarioRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import com.uca.pncparcialfinalrestaurante.exceptions.BusinessRuleException;
import com.uca.pncparcialfinalrestaurante.exceptions.DuplicateResourceException;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.enums.Rol;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.UsuarioMapper;
import com.uca.pncparcialfinalrestaurante.repository.SucursalRepository;
import com.uca.pncparcialfinalrestaurante.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SucursalRepository sucursalRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioMapper.toResponse(buscarPorId(id));
    }

    @Override
    public UsuarioResponse crear(UsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con el email " + request.email());
        }

        Sucursal sucursal = resolverSucursalParaRol(request.rol(), request.sucursalId());

        Usuario usuario = usuarioMapper.toEntity(request, sucursal);
        usuario.setPassword(passwordEncoder.encode(request.password()));

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscarPorId(id);

        if (!usuario.getEmail().equals(request.email()) && usuarioRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Ya existe un usuario registrado con el email " + request.email());
        }

        Sucursal sucursal = resolverSucursalParaRol(request.rol(), request.sucursalId());

        usuario.setNombre(request.nombre());
        usuario.setEmail(request.email());
        usuario.setRol(request.rol());
        usuario.setSucursal(sucursal);
        usuario.setPassword(passwordEncoder.encode(request.password()));

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    public UsuarioResponse desactivar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.setActivo(false);
        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    // ENCARGADO_TURNO necesita una sucursal fija; ADMINISTRADOR y CLIENTE no deben tener una
    // (un admin no esta atado a una sucursal y un cliente puede pedir en cualquiera).
    private Sucursal resolverSucursalParaRol(Rol rol, Long sucursalId) {
        if (rol == Rol.ENCARGADO_TURNO) {
            if (sucursalId == null) {
                throw new BusinessRuleException("El encargado de turno debe tener una sucursal asignada");
            }
            return sucursalRepository.findById(sucursalId)
                    .orElseThrow(() -> ResourceNotFoundException.of("Sucursal", sucursalId));
        }

        if (sucursalId != null) {
            throw new BusinessRuleException("Solo un encargado de turno puede tener una sucursal asignada");
        }

        return null;
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Usuario", id));
    }
}
