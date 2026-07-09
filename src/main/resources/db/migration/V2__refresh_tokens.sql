CREATE TABLE refresh_tokens (
    id                     BIGSERIAL PRIMARY KEY,
    usuario_id             BIGINT NOT NULL REFERENCES usuarios (id),
    fecha_creacion         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_ultima_actividad TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion       TIMESTAMP NOT NULL,
    revocado               BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_refresh_tokens_usuario ON refresh_tokens (usuario_id);
