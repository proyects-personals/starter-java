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

CREATE TABLE saldo (
    saldo_id       BIGSERIAL     PRIMARY KEY,
    numero_cuenta  VARCHAR(20)   NOT NULL UNIQUE,
    saldo_inicial  NUMERIC(14,2) NOT NULL CHECK (saldo_inicial >= 0),
    saldo_actual   NUMERIC(14,2) NOT NULL CHECK (saldo_actual >= 0),
    total_creditos NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (total_creditos >= 0),
    total_debitos  NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (total_debitos >= 0)
);

CREATE INDEX idx_saldo_cuenta ON saldo (numero_cuenta);

CREATE TABLE cuenta (
    numero_cuenta VARCHAR(20) PRIMARY KEY,
    tipo_cuenta   VARCHAR(20)   NOT NULL,
    saldo_inicial NUMERIC(14,2) NOT NULL CHECK (saldo_inicial >= 0),
    saldo_actual  NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (saldo_actual >= 0),
    saldo_id      BIGINT,
    estado        BOOLEAN       NOT NULL DEFAULT TRUE,
    cliente_id    BIGINT        NOT NULL,
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (cliente_id),
    CONSTRAINT fk_cuenta_saldo FOREIGN KEY (saldo_id) REFERENCES saldo (saldo_id),
    CONSTRAINT ck_cuenta_tipo CHECK (tipo_cuenta IN ('AHORROS', 'CORRIENTE'))
);

CREATE INDEX idx_cuenta_cliente ON cuenta (cliente_id);
CREATE INDEX idx_cuenta_estado ON cuenta (estado);

CREATE TABLE movimiento (
    movimiento_id   BIGSERIAL PRIMARY KEY,
    numero_cuenta   VARCHAR(20)   NOT NULL,
    saldo_id        BIGINT        NOT NULL,
    fecha           TIMESTAMP     NOT NULL DEFAULT NOW(),
    tipo_movimiento VARCHAR(20)   NOT NULL,
    valor           NUMERIC(14,2) NOT NULL CHECK (valor <> 0),
    saldo           NUMERIC(14,2) NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (numero_cuenta) REFERENCES cuenta (numero_cuenta),
    CONSTRAINT fk_movimiento_saldo FOREIGN KEY (saldo_id) REFERENCES saldo (saldo_id),
    CONSTRAINT ck_movimiento_tipo CHECK (tipo_movimiento IN ('DEPOSITO', 'RETIRO'))
);

CREATE INDEX idx_movimiento_cuenta ON movimiento (numero_cuenta);
CREATE INDEX idx_movimiento_saldo ON movimiento (saldo_id);
CREATE INDEX idx_movimiento_fecha ON movimiento (fecha);
