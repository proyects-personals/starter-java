---
name: verificacion
description: Procedimiento obligatorio de verificacion de cambios (compilar, tests, smoke test con curl, detener backend y liberar puerto 8080). Usar antes de dar cualquier tarea por terminada.
---

# Verificacion de cambios — procedimiento obligatorio

## 1. Compilar y validar estilo

```powershell
cd d:\reto-tecnico\banking-backend-v2
.\gradlew.bat compileJava compileTestJava
.\gradlew.bat checkstyleMain checkstyleTest   # el "ESLint de Java" (reporte: build/reports/checkstyle/)
```

## 2. Tests

```powershell
# Por defecto: unitarios + web + arquitectura (integracion excluida automaticamente)
.\gradlew.bat test --console=plain

# Con Docker disponible: incluir integracion (Testcontainers)
.\gradlew.bat test -PincludeIntegration=true --console=plain
```

Los tests de `com.banking.architecture.*` (ArchUnit) validan el flujo de capas y las prohibiciones; si fallan, el codigo rompio la arquitectura y debe corregirse antes de continuar.

Con Docker disponible, correr la suite completa (`.\gradlew.bat test`) que incluye Testcontainers.

## 3. Smoke test contra la API real

Arrancar en segundo plano con `DB_PASSWORD=postgres`, esperar `/actuator/health` = UP, y verificar:

1. `GET /api/v1/clientes` — 3 clientes sembrados (Jose Lema, Marianela Montalvo, Juan Osorio).
2. `GET /api/v1/cuentas` — 5 cuentas; `478758` con saldo disponible `1425.00` (2000 − 575).
3. `POST /api/v1/clientes` — 201 con `Location`; la respuesta NO incluye contrasena ni rol.
4. `POST /api/v1/cuentas` — 201 con numero de 10 digitos.
5. `POST /api/v1/movimientos` DEPOSITO — valor positivo, saldo incrementado.
6. `POST /api/v1/movimientos` RETIRO — valor negativo, saldo disminuido.
7. `POST /api/v1/movimientos` RETIRO excesivo — **409** con `message: "Saldo no disponible"` exacto.
8. `GET /api/v1/cuentas/{n}` — saldo recalculado.
9. `GET /api/v1/movimientos/reportes/cliente/{id}` — formato del caso de uso 5 (fecha, cliente, numeroCuenta, tipo, saldoInicial, estado, movimiento, saldoDisponible).
10. `GET /api/v1/reportes?clienteId=` — JSON; `/reportes/pdf` — PDF; `/reportes/pdf-base64` — base64.
11. `PUT /api/v1/movimientos/{id}` — editar recalcula saldo; `DELETE` — elimina y revierte.
12. `DELETE /api/v1/clientes/{id}` — eliminacion logica (`estado=false`, no borra).

## 4. Detener el backend (OBLIGATORIO al terminar)

```powershell
$p = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($p) { Stop-Process -Id $p.OwningProcess -Force }
# Confirmar que quedo libre:
$p2 = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($p2) { "PUERTO 8080 AUN OCUPADO" } else { "Puerto 8080 libre" }
```

El usuario levanta la app manualmente con `./gradlew bootRun`; nunca dejar el backend corriendo en segundo plano al finalizar una tarea.

## 5. Base de datos

- Si se edito una migracion Flyway YA aplicada: avisar que hay que recrear (`.\db-drop.ps1; .\db-create.ps1`) por el cambio de checksum.
- Las migraciones nunca se eliminan ni renombran; solo se agregan versiones nuevas (V3, V4...).
