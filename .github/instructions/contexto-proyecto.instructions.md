# Contexto del proyecto: Sistema Bancario (Reto Tecnico)

Monorepo con dos proyectos independientes:

- `banking-backend-v2/` — API REST de gestion bancaria: **Java 21 + Spring Boot 3.3.5 + Gradle Kotlin DSL**, PostgreSQL 16 + Flyway, Testcontainers, Swagger (springdoc), OpenPDF para reportes.
- `starter-scaffolding-angular/` — Frontend **Angular** con arquitectura por features (domain/presentation), Jest, ESLint, commitlint.

## Reglas criticas (NO negociables)

1. **Las APIs son PUBLICAS**: NO agregar autenticacion, login, JWT, tokens ni Spring Security con rutas protegidas. `SecurityConfig` usa `anyRequest().permitAll()`. No reintroducir `JwtAuthenticationFilter`, `AuthController`, `LoginUseCase` ni dependencias `jjwt`.
2. **Contrasenas de clientes**: minimo **4 caracteres** (`@Size(min = 4, max = 72)` en `CreateClientRequest`). No subir el minimo a 8.
3. **Modelo de datos ESTRICTO** (ver `.github/skills/arquitectura-capas/SKILL.md`):
   - **Persona** (entidad base): `personaId` (PK), `nombre`, `genero`, `edad`, `identificacion`, `direccion`, `telefono`.
   - **Cliente** hereda de Persona (JOINED): `clienteId` (PK propia que referencia `persona_id`), `contrasena` (hash BCrypt), `estado`. **SIN rol**.
   - **Cuenta**: `numeroCuenta` (PK), `tipoCuenta`, `saldoInicial`, `estado`, `clienteId` (FK). **SIN saldoActual**: el saldo disponible se calcula `saldo_inicial + SUM(movimiento.valor)`.
   - **Movimiento**: `movimientoId` (PK), `numeroCuenta` (FK), `fecha`, `tipoMovimiento`, `valor` (con signo), `saldo`. SIN `clave_idempotencia` ni `version`.
4. **Movimientos con signo**: credito (deposito) positivo, debito (retiro) negativo. Retiro sin saldo → `409` con mensaje exacto **"Saldo no disponible"** (constante `MensajesNegocio.SALDO_NO_DISPONIBLE`). CRUD completo (POST/GET/PUT/DELETE); editar/eliminar recalcula el saldo disponible.
5. **Flujo obligatorio de ejecucion**: `Controller → Use Case → Repository → Mapper → Infrastructure Service`. Prohibido adapters; los repositories viven en `application/repositories` y los services en `infrastructure/services`. Ver `.github/skills/flujo-datos/SKILL.md`.
6. **Esquema versionado con Flyway** + `ddl-auto=validate`: Hibernate nunca muta el esquema. Migraciones en `src/main/resources/db/migration/` (V1 esquema, V2 seeders idempotentes).
7. **Eliminacion logica**: clientes y cuentas se desactivan (`estado=false`), nunca se borran fisicamente.
8. **Dinero**: BigDecimal escala 2, redondeo HALF_UP, nunca negativo (constantes `ReglasNegocio.DINERO_ESCALA`).
9. **Errores uniformes**: `{timestamp, status, error, message, path}`. 400 validacion, 404 inexistente, 409 negocio (saldo no disponible, duplicado).
10. **Logging**: nunca registrar contrasenas ni datos financieros innecesarios.

## Ubicacion de modelos, enums, DTOs y constantes (DOMAIN)

- **Entidades JPA**: `domain/entity/` — `PersonaEntity`, `ClienteEntity`, `CuentaEntity`, `MovimientoEntity`.
- **Enums**: `domain/entity/` — `Genero`, `TipoCuenta`, `TipoMovimiento` (tipos de los atributos de las entidades).
- **Models (Request/Response)**: `domain/models/` — `client/`, `account/`, `movements/` (records independientes de las entidades; las conversiones ocurren SOLO en los mappers de application).
- **DTOs HTTP**: `domain/dto/` — `client/`, `account/`, `movements/` (records con `@Schema` de Swagger y Bean Validation; los controllers los transforman a Request Models).
- **Constantes**: `domain/constants/` — `ReglasNegocio` (limites, digitos, escala), `MensajesNegocio` (mensajes de negocio, incluido "Saldo no disponible"), `Formatos` (DateTimeFormatter de reportes).

## Datos sembrados (V2__seeders_iniciales.sql — casos de uso 1-4)

| Cliente (nombre) | Contrasena | Direccion | Telefono |
|---|---|---|---|
| Jose Lema | `1234` | Otavalo sn y principal | 098254785 |
| Marianela Montalvo | `5678` | Amazonas y NNUU | 097548965 |
| Juan Osorio | `1245` | 13 junio y Equinoccial | 098874587 |

Cuentas: `478758` (Lema, AHORROS, 2000), `225487` (Montalvo, CORRIENTE, 100), `495878` (Osorio, AHORROS, 0), `496825` (Montalvo, AHORROS, 540), `585545` (Lema, CORRIENTE, 1000). Movimientos: retiro −575 (478758), deposito +600 (225487), deposito +150 (495878), retiro −540 (496825).

**Entregables en la raiz del backend**: `BaseDatos.sql` (esquema + datos completos) y `Banking-API.postman_collection.json` (coleccion Postman de verificacion).

## Comandos

```powershell
# Backend — tests (integracion excluida automaticamente; con Docker: -PincludeIntegration=true)
cd d:\reto-tecnico\banking-backend-v2
.\gradlew.bat test --console=plain

# Backend — validacion de estilo (el "ESLint de Java")
.\gradlew.bat checkstyleMain checkstyleTest

# Backend — todos los tests (requiere Docker para Testcontainers)
.\gradlew.bat test -PincludeIntegration=true

# Backend — correr
.\gradlew.bat bootRun   # http://localhost:8080, Swagger: /swagger-ui.html

# Recrear BD local (Flyway checksum cambia si se edita una migracion ya aplicada)
.\db-drop.ps1; .\db-create.ps1

# Frontend
cd d:\reto-tecnico\starter-scaffolding-angular
npm install; npm test; npm run lint
```

## Convenciones

- Java: comentarios Javadoc en espanol sin tildes (evita problemas de encoding), autor `Steveen Cues`.
- Al editar una migracion Flyway YA aplicada: avisar que hay que recrear la BD (checksum).
- Tests: unitarios de use cases con Mockito (sin Spring), web tests de controladores con `@WebMvcTest`, integracion con Testcontainers.

## Workflows de GitHub Actions (.github/workflows/)

| Workflow | Disparador | Que hace |
|---|---|---|
| `ci.yml` | push/PR a main, develop | Compila, Checkstyle + tests, artifacts de reportes, empaqueta el JAR |
| `integration.yml` | push a main, PR, manual | Todos los tests con Testcontainers (PostgreSQL 16 real + Flyway) |
| `security.yml` | push/PR, semanal, manual | dependencyUpdates + CodeQL security-extended |
| `pr-labels.yml` | PR | Etiquetas automaticas (java, spring, database, tests...) |
| `pr-summary.yml` | PR | Resumen del PR con checklist de CI |
| `release.yml` | Manual | Release de GitHub con el JAR ejecutable adjunto |

## Flujo de verificacion (obligatorio)

1. **Siempre verificar cambios ejecutando**: compilar + tests + smoke test contra la API real (no basta con que compile).
2. **Al terminar cualquier verificacion con `bootRun`**: DETENER el proceso del backend y confirmar que el puerto 8080 queda libre, porque el usuario levanta la app manualmente con `./gradlew bootRun` en su terminal. Nunca dejar el backend corriendo en segundo plano al finalizar una tarea.
