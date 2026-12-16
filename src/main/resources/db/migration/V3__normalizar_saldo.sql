-- V3: normalizacion del saldo. La tabla saldo (PK saldo_id, FK
-- numero_cuenta) es la unica fuente del saldo: concentra saldo_inicial y
-- saldo_actual. Las columnas duplicadas se eliminan:
-- - cuenta: saldo_inicial y saldo_actual (viven en saldo via FK saldo_id)
-- - movimiento: saldo (el saldo resultante se deriva de la fila de saldo
--   referenciada y de los valores de los movimientos)
--
-- En bases de datos creadas con el esquema V1 actual las columnas ya no
-- existen y los bloques no hacen nada (IF EXISTS).

ALTER TABLE cuenta DROP COLUMN IF EXISTS saldo_inicial;
ALTER TABLE cuenta DROP COLUMN IF EXISTS saldo_actual;
ALTER TABLE movimiento DROP COLUMN IF EXISTS saldo;
