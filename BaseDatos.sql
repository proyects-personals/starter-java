-- ============================================================
-- BaseDatos.sql - Sistema de Gestion Bancaria (Reto Tecnico)
-- Esquema completo + datos sembrados de los casos de uso.
-- PostgreSQL 16. Ejecutar con un usuario con permisos (p. ej. postgres):
--   psql -h localhost -U postgres -f BaseDatos.sql
-- ============================================================

-- ===== Usuario y base de datos =====
-- Ejecutar cada sentencia por separado si se usa psql interactivo:
--   CREATE USER banking WITH PASSWORD 'postgres';
--   CREATE DATABASE banking OWNER banking;
--   GRANT ALL PRIVILEGES ON DATABASE banking TO banking;
--   \c banking
--   GRANT ALL ON SCHEMA public TO banking;

DROP TABLE IF EXISTS movimiento CASCADE;
DROP TABLE IF EXISTS cuenta CASCADE;
DROP TABLE IF EXISTS cliente CASCADE;
DROP TABLE IF EXISTS persona CASCADE;
DROP TABLE IF EXISTS flyway_schema_history CASCADE;

-- ===== Esquema =====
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

-- ===== Datos: clientes (caso de uso 1) =====
-- Contrasenas cifradas con BCrypt: 1234, 5678, 1245.
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono) VALUES
  ('Jose Lema', 'MASCULINO', 30, 'LEMA-001', 'Otavalo sn y principal', '098254785'),
  ('Marianela Montalvo', 'FEMENINO', 28, 'MONT-001', 'Amazonas y NNUU', '097548965'),
  ('Juan Osorio', 'MASCULINO', 32, 'OSOR-001', '13 junio y Equinoccial', '098874587');

INSERT INTO cliente (cliente_id, contrasena, estado) VALUES
  (1, '$2a$10$41LGz27.OzDQCaWu0K5eqOlzFzKy4rYOGU7ePpn4/DYEONMjwZoQS', TRUE),
  (2, '$2a$10$o1VP1qlSKZ1qGKskjIPaLenip1ICIvOEC1gaG1X.ZwWyarU8J64ha', TRUE),
  (3, '$2a$10$.ITPD3pcFKwNzlRyWoPG..69DBQJYEMiouQSrYChnZLYDeyMHLGU2', TRUE);

SELECT setval('persona_persona_id_seq', 3, true);

-- ===== Datos: cuentas (casos de uso 2 y 3) =====
-- saldo_actual arranca igual al saldo_inicial y se actualiza con cada
-- movimiento; aqui ya refleja el efecto de los movimientos del caso 4.
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id) VALUES
  ('478758', 'AHORROS',   2000.00, 1425.00, TRUE, 1),
  ('225487', 'CORRIENTE',  100.00,  700.00, TRUE, 2),
  ('495878', 'AHORROS',      0.00,  150.00, TRUE, 3),
  ('496825', 'AHORROS',    540.00,    0.00, TRUE, 2),
  ('585545', 'CORRIENTE', 1000.00, 1000.00, TRUE, 1);

-- ===== Datos: movimientos (caso de uso 4) =====
-- Credito (deposito) positivo, debito (retiro) negativo.
INSERT INTO movimiento (numero_cuenta, fecha, tipo_movimiento, valor, saldo) VALUES
  ('478758', NOW() - INTERVAL '5 hours', 'RETIRO',   -575.00, 1425.00),
  ('225487', NOW() - INTERVAL '4 hours', 'DEPOSITO',  600.00,  700.00),
  ('495878', NOW() - INTERVAL '3 hours', 'DEPOSITO',  150.00,  150.00),
  ('496825', NOW() - INTERVAL '2 hours', 'RETIRO',   -540.00,    0.00);
