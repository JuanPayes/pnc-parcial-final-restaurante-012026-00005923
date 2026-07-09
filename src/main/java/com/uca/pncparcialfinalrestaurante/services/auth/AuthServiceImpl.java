package com.uca.pncparcialfinalrestaurante.services.auth;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.LoginRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RefreshRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RegisterRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.UsuarioRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.AuthResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.RefreshToken;
import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import com.uca.pncparcialfinalrestaurante.exceptions.InvalidRefreshTokenException;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.enums.Rol;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.UsuarioMapper;
import com.uca.pncparcialfinalrestaurante.repository.RefreshTokenRepository;
import com.uca.pncparcialfinalrestaurante.repository.UsuarioRepository;
import com.uca.pncparcialfinalrestaurante.security.JwtProperties;
import com.uca.pncparcialfinalrestaurante.security.JwtService;
import com.uca.pncparcialfinalrestaurante.services.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Override
    public UsuarioResponse register(RegisterRequest request) {
        // Reutiliza toda la validacion (email unico, etc.) y el hash de password que ya tiene
        // UsuarioService; solo se fuerza el rol a CLIENTE y sin sucursal, sin excepcion.
        UsuarioRequest usuarioRequest = new UsuarioRequest(
                request.nombre(), request.email(), request.password(), Rol.CLIENTE, null);
        return usuarioService.crear(usuarioRequest);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> ResourceNotFoundException.of("Usuario", request.email()));

        RefreshToken sesion = crearSesion(usuario);

        String accessToken = jwtService.generateAccessToken(usuario);
        String refreshToken = jwtService.generateRefreshToken(usuario, sesion.getId());

        return new AuthResponse(accessToken, refreshToken, usuarioMapper.toResponse(usuario));
    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();

        if (!jwtService.isValidRefreshToken(token)) {
            throw new InvalidRefreshTokenException("El refresh token es invalido o expiro");
        }

        RefreshToken sesion = refreshTokenRepository.findById(jwtService.extractSessionId(token))
                .orElseThrow(() -> new InvalidRefreshTokenException("La sesion no existe"));

        if (sesion.isRevocado()) {
            throw new InvalidRefreshTokenException("La sesion fue cerrada");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (sesion.getFechaExpiracion().isBefore(ahora)) {
            throw new InvalidRefreshTokenException("La sesion expiro");
        }

        Usuario usuario = sesion.getUsuario();

        // Regla de negocio (Opcion C): al Encargado de turno se le cierra la sesion si estuvo
        // demasiado tiempo sin hacer ninguna peticion (sin necesidad de que el token haya expirado).
        if (usuario.getRol() == Rol.ENCARGADO_TURNO) {
            long minutosInactivo = Duration.between(sesion.getFechaUltimaActividad(), ahora).toMinutes();
            if (minutosInactivo >= jwtProperties.inactivityTimeoutMinutes()) {
                sesion.setRevocado(true);
                refreshTokenRepository.save(sesion);
                throw new InvalidRefreshTokenException("La sesion se cerro por inactividad");
            }
        }

        sesion.setFechaUltimaActividad(ahora);
        refreshTokenRepository.save(sesion);

        String nuevoAccessToken = jwtService.generateAccessToken(usuario);

        return new AuthResponse(nuevoAccessToken, token, usuarioMapper.toResponse(usuario));
    }

    @Override
    public void logout(RefreshRequest request) {
        if (!jwtService.isValidRefreshToken(request.refreshToken())) {
            return;
        }

        refreshTokenRepository.findById(jwtService.extractSessionId(request.refreshToken()))
                .ifPresent(sesion -> {
                    sesion.setRevocado(true);
                    refreshTokenRepository.save(sesion);
                });
    }

    private RefreshToken crearSesion(Usuario usuario) {
        LocalDateTime ahora = LocalDateTime.now();

        RefreshToken sesion = RefreshToken.builder()
                .usuario(usuario)
                .fechaCreacion(ahora)
                .fechaUltimaActividad(ahora)
                .fechaExpiracion(ahora.plus(Duration.ofMillis(jwtProperties.refreshTokenExpirationMs())))
                .revocado(false)
                .build();

        return refreshTokenRepository.save(sesion);
    }
}
