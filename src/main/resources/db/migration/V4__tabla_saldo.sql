-- V4: tabla saldo con PK propia saldo_id y FK numero_cuenta hacia cuenta
-- (relacion 1:1). Es la unica fuente del saldo: concentra saldo_inicial y
-- saldo_actual. cuenta y movimiento la referencian con la FK saldo_id.
--
-- En bases de datos creadas con el esquema V1 actual la tabla ya existe y
-- las FK saldo_id de cuenta y movimiento tambien: no hay nada que hacer.
-- Este script cubre bases creadas con el esquema previo (sin tabla saldo o
-- con la PK compartida numero_cuenta), donde cuenta/movimiento aun no
-- tienen la FK saldo_id.

DO $$
DECLARE
    tiene_pk_propia BOOLEAN;
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'saldo') THEN
        -- Esquema previo sin tabla saldo: se crea completa.
        CREATE TABLE saldo (
            saldo_id       BIGSERIAL     PRIMARY KEY,
            numero_cuenta  VARCHAR(20)   NOT NULL UNIQUE,
            saldo_inicial  NUMERIC(14,2) NOT NULL CHECK (saldo_inicial >= 0),
            saldo_actual   NUMERIC(14,2) NOT NULL CHECK (saldo_actual >= 0),
            total_creditos NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (total_creditos >= 0),
            total_debitos  NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (total_debitos >= 0)
        );

        INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
        SELECT c.numero_cuenta,
               c.saldo_inicial,
               c.saldo_actual,
               COALESCE((SELECT SUM(m.valor) FROM movimiento m
                          WHERE m.numero_cuenta = c.numero_cuenta AND m.valor > 0), 0),
               COALESCE((SELECT SUM(ABS(m.valor)) FROM movimiento m
                          WHERE m.numero_cuenta = c.numero_cuenta AND m.valor < 0), 0)
        FROM cuenta c;

        ALTER TABLE cuenta ADD COLUMN IF NOT EXISTS saldo_id BIGINT;
        UPDATE cuenta c SET saldo_id = s.saldo_id FROM saldo s WHERE s.numero_cuenta = c.numero_cuenta;
        ALTER TABLE cuenta
            ADD CONSTRAINT fk_cuenta_saldo FOREIGN KEY (saldo_id) REFERENCES saldo (saldo_id);
        CREATE UNIQUE INDEX IF NOT EXISTS uq_cuenta_saldo ON cuenta (saldo_id);

        ALTER TABLE movimiento ADD COLUMN IF NOT EXISTS saldo_id BIGINT;
        UPDATE movimiento m SET saldo_id = s.saldo_id FROM saldo s WHERE s.numero_cuenta = m.numero_cuenta;
        ALTER TABLE movimiento
            ADD CONSTRAINT fk_movimiento_saldo FOREIGN KEY (saldo_id) REFERENCES saldo (saldo_id);
        CREATE INDEX IF NOT EXISTS idx_movimiento_saldo ON movimiento (saldo_id);
    ELSE
        -- La tabla existe: verificar si tiene la PK propia saldo_id.
        SELECT EXISTS (
            SELECT 1 FROM pg_attribute a
            JOIN pg_class c ON c.oid = a.attrelid
            WHERE c.relname = 'saldo' AND a.attname = 'saldo_id'
        ) INTO tiene_pk_propia;

        IF NOT tiene_pk_propia THEN
            RAISE EXCEPTION 'La tabla saldo existe con el esquema anterior (PK compartida); recrear la base de datos';
        END IF;
        -- Esquema actual: nada que hacer.
    END IF;
END $$;
