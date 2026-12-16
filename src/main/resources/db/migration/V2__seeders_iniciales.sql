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

-- ===== Caso 2: saldos y cuentas =====
-- Cada cuenta tiene su fila en la tabla saldo (FK saldo_id): concentra
-- saldo_inicial (historico) y saldo_actual (vigente). Los movimientos del
-- caso 4 actualizan saldo_actual y quedan ligados a su fila de saldo.

INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '478758', 2000.00, 2000.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '478758');

INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '225487', 100.00, 100.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '225487');

INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '495878', 0.00, 0.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '495878');

INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '496825', 540.00, 540.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '496825');

INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '585545', 1000.00, 1000.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '585545');

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, saldo_id, estado, cliente_id)
SELECT '478758', 'AHORROS', 2000.00, 2000.00, s.saldo_id, TRUE, c.cliente_id
FROM cliente c
JOIN persona p ON p.persona_id = c.cliente_id
JOIN saldo s ON s.numero_cuenta = '478758'
WHERE p.identificacion = 'LEMA-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, saldo_id, estado, cliente_id)
SELECT '225487', 'CORRIENTE', 100.00, 100.00, s.saldo_id, TRUE, c.cliente_id
FROM cliente c
JOIN persona p ON p.persona_id = c.cliente_id
JOIN saldo s ON s.numero_cuenta = '225487'
WHERE p.identificacion = 'MONT-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, saldo_id, estado, cliente_id)
SELECT '495878', 'AHORROS', 0.00, 0.00, s.saldo_id, TRUE, c.cliente_id
FROM cliente c
JOIN persona p ON p.persona_id = c.cliente_id
JOIN saldo s ON s.numero_cuenta = '495878'
WHERE p.identificacion = 'OSOR-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, saldo_id, estado, cliente_id)
SELECT '496825', 'AHORROS', 540.00, 540.00, s.saldo_id, TRUE, c.cliente_id
FROM cliente c
JOIN persona p ON p.persona_id = c.cliente_id
JOIN saldo s ON s.numero_cuenta = '496825'
WHERE p.identificacion = 'MONT-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

-- ===== Caso 3: cuenta corriente adicional para Jose Lema =====
INSERT INTO saldo (numero_cuenta, saldo_inicial, saldo_actual, total_creditos, total_debitos)
SELECT '585545', 1000.00, 1000.00, 0.00, 0.00
WHERE NOT EXISTS (SELECT 1 FROM saldo WHERE numero_cuenta = '585545');

INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_actual, saldo_id, estado, cliente_id)
SELECT '585545', 'CORRIENTE', 1000.00, 1000.00, s.saldo_id, TRUE, c.cliente_id
FROM cliente c
JOIN persona p ON p.persona_id = c.cliente_id
JOIN saldo s ON s.numero_cuenta = '585545'
WHERE p.identificacion = 'LEMA-001'
ON CONFLICT (numero_cuenta) DO NOTHING;

-- ===== Caso 4: movimientos (credito positivo, debito negativo) =====
-- Cada movimiento queda ligado a su cuenta y a su fila de saldo; el
-- saldo_actual de la tabla saldo refleja el efecto de cada operacion.
INSERT INTO movimiento (numero_cuenta, saldo_id, fecha, tipo_movimiento, valor, saldo)
SELECT '478758', s.saldo_id, NOW() - INTERVAL '5 hours', 'RETIRO', -575.00, 1425.00
FROM saldo s WHERE s.numero_cuenta = '478758'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '478758');

UPDATE saldo SET saldo_actual = 1425.00, total_debitos = 575.00
WHERE numero_cuenta = '478758' AND saldo_actual = 2000.00;

INSERT INTO movimiento (numero_cuenta, saldo_id, fecha, tipo_movimiento, valor, saldo)
SELECT '225487', s.saldo_id, NOW() - INTERVAL '4 hours', 'DEPOSITO', 600.00, 700.00
FROM saldo s WHERE s.numero_cuenta = '225487'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '225487');

UPDATE saldo SET saldo_actual = 700.00, total_creditos = 600.00
WHERE numero_cuenta = '225487' AND saldo_actual = 100.00;

INSERT INTO movimiento (numero_cuenta, saldo_id, fecha, tipo_movimiento, valor, saldo)
SELECT '495878', s.saldo_id, NOW() - INTERVAL '3 hours', 'DEPOSITO', 150.00, 150.00
FROM saldo s WHERE s.numero_cuenta = '495878'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '495878');

UPDATE saldo SET saldo_actual = 150.00, total_creditos = 150.00
WHERE numero_cuenta = '495878' AND saldo_actual = 0.00;

INSERT INTO movimiento (numero_cuenta, saldo_id, fecha, tipo_movimiento, valor, saldo)
SELECT '496825', s.saldo_id, NOW() - INTERVAL '2 hours', 'RETIRO', -540.00, 0.00
FROM saldo s WHERE s.numero_cuenta = '496825'
AND NOT EXISTS (SELECT 1 FROM movimiento WHERE numero_cuenta = '496825');

UPDATE saldo SET saldo_actual = 0.00, total_debitos = 540.00
WHERE numero_cuenta = '496825' AND saldo_actual = 540.00;

-- El saldo_actual de cuenta se mantiene sincronizado con la tabla saldo.
UPDATE cuenta c SET saldo_actual = s.saldo_actual FROM saldo s WHERE s.numero_cuenta = c.numero_cuenta;
