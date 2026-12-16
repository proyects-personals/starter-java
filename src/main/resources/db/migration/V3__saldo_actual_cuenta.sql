-- V3: saldo actual persistido en la tabla cuenta (para bases de datos ya
-- creadas con el esquema V1 anterior). En bases nuevas la columna ya existe
-- desde V1; IF NOT EXISTS evita el error y el UPDATE la rellena con el
-- saldo calculado (saldo_inicial + SUM(movimiento.valor)).

ALTER TABLE cuenta
    ADD COLUMN IF NOT EXISTS saldo_actual NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (saldo_actual >= 0);

UPDATE cuenta c
SET saldo_actual = COALESCE(c.saldo_inicial, 0)
                 + COALESCE((SELECT SUM(m.valor) FROM movimiento m WHERE m.numero_cuenta = c.numero_cuenta), 0);
