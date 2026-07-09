CREATE TABLE sucursales (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    direccion       VARCHAR(255) NOT NULL,
    telefono        VARCHAR(20),
    activa          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE usuarios (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    rol             VARCHAR(30) NOT NULL,
    sucursal_id     BIGINT REFERENCES sucursales (id),
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE mesas (
    id              BIGSERIAL PRIMARY KEY,
    numero          INTEGER NOT NULL,
    capacidad       INTEGER NOT NULL,
    estado          VARCHAR(30) NOT NULL DEFAULT 'DISPONIBLE',
    sucursal_id     BIGINT NOT NULL REFERENCES sucursales (id),
    CONSTRAINT uk_mesa_numero_sucursal UNIQUE (numero, sucursal_id)
);

CREATE TABLE productos (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(150) NOT NULL,
    descripcion     VARCHAR(500),
    precio          NUMERIC(10, 2) NOT NULL,
    disponible      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE pedidos (
    id                  BIGSERIAL PRIMARY KEY,
    cliente_id          BIGINT NOT NULL REFERENCES usuarios (id),
    mesa_id             BIGINT NOT NULL REFERENCES mesas (id),
    estado              VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    total               NUMERIC(10, 2) NOT NULL DEFAULT 0,
    fecha_creacion      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP
);

CREATE TABLE pedido_items (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedidos (id) ON DELETE CASCADE,
    producto_id     BIGINT NOT NULL REFERENCES productos (id),
    cantidad        INTEGER NOT NULL,
    precio_unitario NUMERIC(10, 2) NOT NULL
);

CREATE INDEX idx_usuarios_sucursal ON usuarios (sucursal_id);
CREATE INDEX idx_mesas_sucursal ON mesas (sucursal_id);
CREATE INDEX idx_pedidos_cliente ON pedidos (cliente_id);
CREATE INDEX idx_pedidos_mesa ON pedidos (mesa_id);
CREATE INDEX idx_pedido_items_pedido ON pedido_items (pedido_id);
