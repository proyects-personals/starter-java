-- V1: esquema inicial del sistema bancario.
-- Herencia JOINED: persona es la tabla padre, cliente la hija con su propia
-- PK (cliente_id referencia persona_id). No confundir persona_id con
-- identificacion. Sin rol.

CREATE TABLE persona (
    persona_id     BIGSERIAL PRIMARY KEY,
    nombre         VARCHAR(120) NOT NULL,
    genero         VARCHAR(20)  NOT NULL,
    edad           INTEGER      NOT NULL CHECK (edad > 0),
    identificacion VARCHAR(40)  NOT NULL,
    direccion      VARCHAR(200) NOT NULL,
    telefono       VARCHAR(30)  NOT NULL
);

CREATE UNIQUE INDEX uq_persona_identificacion ON persona (identificacion);

CREATE TABLE cliente (
    cliente_id BIGINT PRIMARY KEY,
    contrasena VARCHAR(100) NOT NULL,
    estado     BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_cliente_persona FOREIGN KEY (cliente_id) REFERENCES persona (persona_id) ON DELETE CASCADE
);

CREATE INDEX idx_cliente_estado ON cliente (estado);

CREATE TABLE cuenta (
    numero_cuenta VARCHAR(20) PRIMARY KEY,
    tipo_cuenta   VARCHAR(20)   NOT NULL,
    saldo_inicial NUMERIC(14,2) NOT NULL CHECK (saldo_inicial >= 0),
    saldo_actual  NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (saldo_actual >= 0),
    estado        BOOLEAN       NOT NULL DEFAULT TRUE,
    cliente_id    BIGINT        NOT NULL,
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (cliente_id),
    CONSTRAINT ck_cuenta_tipo CHECK (tipo_cuenta IN ('AHORROS', 'CORRIENTE'))
);

CREATE INDEX idx_cuenta_cliente ON cuenta (cliente_id);
CREATE INDEX idx_cuenta_estado ON cuenta (estado);

CREATE TABLE movimiento (
    movimiento_id   BIGSERIAL PRIMARY KEY,
    numero_cuenta   VARCHAR(20)   NOT NULL,
    fecha           TIMESTAMP     NOT NULL DEFAULT NOW(),
    tipo_movimiento VARCHAR(20)   NOT NULL,
    valor           NUMERIC(14,2) NOT NULL CHECK (valor <> 0),
    saldo           NUMERIC(14,2) NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (numero_cuenta) REFERENCES cuenta (numero_cuenta),
    CONSTRAINT ck_movimiento_tipo CHECK (tipo_movimiento IN ('DEPOSITO', 'RETIRO'))
);

CREATE INDEX idx_movimiento_cuenta ON movimiento (numero_cuenta);
CREATE INDEX idx_movimiento_fecha ON movimiento (fecha);
