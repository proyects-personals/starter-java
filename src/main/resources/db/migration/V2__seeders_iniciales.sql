-- V2: seeders de datos iniciales (idempotentes).
-- Casos de uso 1-4 del enunciado. El saldo disponible de cada cuenta se
-- deriva de saldo_inicial mas los movimientos (no hay columna saldo_actual).
-- Genero/edad/identificacion se asignan por defecto (no vienen en el
-- enunciado); la identificacion es unica y generada.

-- ===== Caso 1: clientes =====
-- Contrasenas cifradas con BCrypt: 1234, 5678, 1245.
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
SELECT 'Jose Lema', 'MASCULINO', 30, 'LEMA-001', 'Otavalo sn y principal', '098254785'
WHERE NOT EXISTS (SELECT 1 FROM persona WHERE identificacion = 'LEMA-001');

INSERT INTO cliente (cliente_id, contrasena, estado)
SELECT p.persona_id, '$2a$10$41LGz27.OzDQCaWu0K5eqOlzFzKy4rYOGU7ePpn4/DYEONMjwZoQS', TRUE
FROM persona p WHERE p.identificacion = 'LEMA-001'
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
SELECT 'Marianela Montalvo', 'FEMENINO', 28, 'MONT-001', 'Amazonas y NNUU', '097548965'
WHERE NOT EXISTS (SELECT 1 FROM persona WHERE identificacion = 'MONT-001');

INSERT INTO cliente (cliente_id, contrasena, estado)
SELECT p.persona_id, '$2a$10$o1VP1qlSKZ1qGKskjIPaLenip1ICIvOEC1gaG1X.ZwWyarU8J64ha', TRUE
FROM persona p WHERE p.identificacion = 'MONT-001'
ON CONFLICT (cliente_id) DO NOTHING;

INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
SELECT 'Juan Osorio', 'MASCULINO', 32, 'OSOR-001', '13 junio y Equinoccial', '098874587'
WHERE NOT EXISTS (SELECT 1 FROM persona WHERE identificacion = 'OSOR-001');

INSERT INTO cliente (cliente_id, contrasena, estado)
SELECT p.persona_id, '$2a$10$.ITPD3pcFKwNzlRyWoPG..69DBQJYEMiouQSrYChnZLYDeyMHLGU2', TRUE
FROM persona p WHERE p.identificacion = 'OSOR-001'
ON CONFLICT (cliente_id) DO NOTHING;

-- ===== Caso 2: cuentas =====
-- saldo_actual arranca igual al saldo_inicial; los movimientos del caso 4
-- lo dejan en el valor final indicado (se actualiza con cada movimiento).
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
SELECT '478758', 'AHORROS', 2000.00, 2000.00, TRUE, c.cliente_id
FROM cliente c JOIN persona p ON p.persona_id = c.cliente_id WHERE p.identificacion = 'LEMA-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
SELECT '225487', 'CORRIENTE', 100.00, 100.00, TRUE, c.cliente_id
FROM cliente c JOIN persona p ON p.persona_id = c.cliente_id WHERE p.identificacion = 'MONT-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
SELECT '495878', 'AHORROS', 0.00, 0.00, TRUE, c.cliente_id
FROM cliente c JOIN persona p ON p.persona_id = c.cliente_id WHERE p.identificacion = 'OSOR-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
SELECT '496825', 'AHORROS', 540.00, 540.00, TRUE, c.cliente_id
FROM cliente c JOIN persona p ON p.persona_id = c.cliente_id WHERE p.identificacion = 'MONT-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

-- ===== Caso 3: cuenta corriente adicional para Jose Lema =====
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, estado, cliente_id)
SELECT '585545', 'CORRIENTE', 1000.00, 1000.00, TRUE, c.cliente_id
FROM cliente c JOIN persona p ON p.persona_id = c.cliente_id WHERE p.identificacion = 'LEMA-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

-- ===== Caso 4: movimientos (credito positivo, debito negativo) =====
-- Cada movimiento actualiza tambien el saldo_actual de su cuenta.
INSERT INTO movimiento (numero_cuenta, fecha, tipo_movimiento, valor, saldo)
SELECT '478758', NOW() - INTERVAL '5 hours', 'RETIRO', -575.00, 1425.00
FROM cuenta WHERE numero_cuenta = '478758'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '478758');

UPDATE cuenta SET saldo_actual = 1425.00 WHERE numero_cuenta = '478758' AND saldo_actual = 2000.00;

INSERT INTO movimiento (numero_cuenta, fecha, tipo_movimiento, valor, saldo)
SELECT '225487', NOW() - INTERVAL '4 hours', 'DEPOSITO', 600.00, 700.00
FROM cuenta WHERE numero_cuenta = '225487'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '225487');

UPDATE cuenta SET saldo_actual = 700.00 WHERE numero_cuenta = '225487' AND saldo_actual = 100.00;

INSERT INTO movimiento (numero_cuenta, fecha, tipo_movimiento, valor, saldo)
SELECT '495878', NOW() - INTERVAL '3 hours', 'DEPOSITO', 150.00, 150.00
FROM cuenta WHERE numero_cuenta = '495878'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '495878');

UPDATE cuenta SET saldo_actual = 150.00 WHERE numero_cuenta = '495878' AND saldo_actual = 0.00;

INSERT INTO movimiento (numero_cuenta, fecha, tipo_movimiento, valor, saldo)
SELECT '496825', NOW() - INTERVAL '2 hours', 'RETIRO', -540.00, 0.00
FROM cuenta WHERE numero_cuenta = '496825'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '496825');

UPDATE cuenta SET saldo_actual = 0.00 WHERE numero_cuenta = '496825' AND saldo_actual = 540.00;
