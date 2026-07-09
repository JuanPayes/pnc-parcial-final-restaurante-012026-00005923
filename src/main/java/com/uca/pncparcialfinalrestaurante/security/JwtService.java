package com.uca.pncparcialfinalrestaurante.security;

import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_SUCURSAL_ID = "sucursalId";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String CLAIM_SESSION_ID = "sid";
    private static final String TOKEN_TYPE_ACCESS = "ACCESS";
    private static final String TOKEN_TYPE_REFRESH = "REFRESH";

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));
    }

    public String generateAccessToken(Usuario usuario) {
        return buildToken(usuario, jwtProperties.accessTokenExpirationMs(), TOKEN_TYPE_ACCESS, null);
    }

    // sessionId es el id de la fila RefreshToken en BD: es lo unico que permite, a futuro,
    // revocar o expirar por inactividad un JWT que de otra forma seria stateless.
    public String generateRefreshToken(Usuario usuario, Long sessionId) {
        return buildToken(usuario, jwtProperties.refreshTokenExpirationMs(), TOKEN_TYPE_REFRESH, sessionId);
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        return extractClaims(token).get(CLAIM_USER_ID, Long.class);
    }

    public Long extractSessionId(String token) {
        return extractClaims(token).get(CLAIM_SESSION_ID, Long.class);
    }

    // Usado por el filtro: valida firma, expiracion, que el subject coincida con el usuario cargado
    // y que sea especificamente un access token (un refresh token no debe servir para llamar la API).
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Claims claims = extractClaims(token);
            boolean esAccessToken = TOKEN_TYPE_ACCESS.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
            return esAccessToken && claims.getSubject().equals(userDetails.getUsername());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    // Usado por /auth/refresh antes de confiar en el contenido del token: firma valida,
    // no expirado, y que efectivamente sea un refresh token (no un access token reciclado).
    public boolean isValidRefreshToken(String token) {
        try {
            Claims claims = extractClaims(token);
            return TOKEN_TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private String buildToken(Usuario usuario, long expirationMs, String tokenType, Long sessionId) {
        Instant ahora = Instant.now();

        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim(CLAIM_USER_ID, usuario.getId())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .claim(CLAIM_SUCURSAL_ID, usuario.getSucursal() != null ? usuario.getSucursal().getId() : null)
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .claim(CLAIM_SESSION_ID, sessionId)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusMillis(expirationMs)))
                .signWith(signingKey)
                .compact();
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
