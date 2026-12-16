# Banking Backend — Sistema de Gestión Bancaria

Backend de un sistema de gestión bancaria construido con **Java 21 + Spring Boot 3.x + Gradle Kotlin DSL**, siguiendo **Clean Architecture por capas** (`domain → application ← infrastructure`, expuesta por `api`), PostgreSQL, Flyway, APIs públicas, Docker y Testcontainers.

> Prueba técnica de arquitectura de software. El alcance es exclusivamente el backend: sin frontend.

---

## 1. Objetivo

Administrar **clientes, cuentas bancarias, movimientos financieros (depósitos/retiros)** y **reportes de movimientos** (JSON y PDF), garantizando:

- Integridad financiera (transacciones, saldo disponible calculado con los movimientos).
- APIs públicas sin autenticación ni login.
- Testeabilidad (unitarias, MockMvc, Testcontainers).
- Despliegue reproducible (Docker multi-stage + Compose).

---

## 2. Arquitectura

Flujo obligatorio de ejecucion: **Controller → Use Case → Repository → Mapper → Infrastructure Service**.

```text
┌───────────────────────────────────────────────────────────────┐
│                        api  (HTTP)                            │
│  controllers, dto, routes, handler, Swagger                   │
│  DTO HTTP ⇄ Request Model · solo llama Use Cases              │
└───────────────────────────┬───────────────────────────────────┘
                            ▼
┌───────────────────────────────────────────────────────────────┐
│              application  (casos de uso)                      │
│  use_cases → repositories (abstract + impl) → mappers         │
│  shared/exception                                             │
└───────────────────────────┬───────────────────────────────────┘
                            ▼ (contratos abstractos)
┌───────────────────────────────────────────────────────────────┐
│           infrastructure  (servicios de persistencia)         │
│  services (abstract + concreto: JPA, BCrypt, Specifications)  │
│  persistence (JpaRepositories), report (PDF), config          │
└───────────────────────────┬───────────────────────────────────┘
                            ▼
┌───────────────────────────────────────────────────────────────┐
│                    domain  (nucleo)                           │
│  entity (PersonaEntity, ClienteEntity, CuentaEntity,          │
│          MovimientoEntity + enums Genero/TipoCuenta/          │
│          TipoMovimiento)                                      │
│  models (Request/Response Models por modulo)                  │
│  constants (ReglasNegocio, MensajesNegocio, Formatos)         │
└───────────────────────────────────────────────────────────────┘
```

**Reglas de dependencias**

- `domain` no depende de ninguna capa (solo jakarta.persistence/lombok en las entidades JPA).
- `application` depende de `domain` y de los **servicios abstractos** de `infrastructure/services`.
- `infrastructure` implementa los servicios abstractos y usa los JpaRepositories.
- `api` SOLO conoce los use cases; sin logica de negocio.
- **Prohibido**: adapters, puertos `*Port`, controllers que llamen services, use cases que llamen services directamente.

**Responsabilidades**

| Componente | Responsabilidad |
|---|---|
| Controller (api) | Recibe HTTP, valida protocolo, DTO ⇄ Request Model, ejecuta el use case |
| Use Case (application) | Valida entrada/salida, coordina, invoca el repository (contrato abstracto) |
| Repository (application) | Logica de negocio del modulo, usa mappers y services abstractos |
| Mapper (application) | Request Model ⇄ Entity ⇄ Response Model; sin logica ni BD |
| Infrastructure Service | Persistencia tecnica (JPA, BCrypt, Specifications); sin reglas de negocio |

---

## 3. Estructura de carpetas

```text
banking-backend-v2/
├── src/main/java/com/banking/
│   ├── domain/                          # NUCLEO: entidades, models, dtos, enums, constantes
│   │   ├── entity/                      # PersonaEntity, ClienteEntity, CuentaEntity,
│   │   │                                # MovimientoEntity, Genero, TipoCuenta, TipoMovimiento
│   │   ├── models/                      # client/, account/, movements/ (Request/Response Models)
│   │   ├── dto/                         # client/, account/, movements/ (DTOs HTTP con @Schema)
│   │   └── constants/                   # ReglasNegocio, MensajesNegocio, Formatos
│   ├── application/
│   │   ├── mappers/                     # client/, account/, movements/ (+ index *Mappers)
│   │   ├── repositories/                # client/, account/, movements/ (abstract + impl + index)
│   │   ├── use_cases/                   # client/, account/, movements/
│   │   └── shared/exception/            # 404/400/409 de aplicacion
│   ├── infrastructure/
│   │   ├── services/                    # client/, account/, movements/ (abstract + concreto + index)
│   │   ├── persistence/                 # ClienteJpaRepository, CuentaJpaRepository, MovimientoJpaRepository
│   │   ├── report/                      # ReportePdfGenerator (OpenPDF)
│   │   └── config/                      # SecurityConfig (permitAll), OpenApiConfig
│   ├── api/
│   │   ├── controller/                  # client/, account/, movements/
│   │   ├── routes/                      # client/, account/, movements/
│   │   └── shared/                      # handler/GlobalExceptionHandler, response/ApiErrorResponse
│   └── BankingApplication.java
├── src/main/resources/
│   ├── db/migration/                    # Flyway (V1 esquema, V2 seeders)
│   └── application.yml + application-{dev,test,prod}.yml
├── src/test/java/com/banking/           # application/, api/, infrastructure/
├── .github/                             # Red de contexto: instructions, skills, prompts, CONTEXT-MAP
├── build.gradle.kts · settings.gradle.kts · gradle/libs.versions.toml
├── Dockerfile · docker-compose.yml · .env.example
├── BaseDatos.sql · Banking-API.postman_collection.json
└── README.md
```

### Red de contexto del repositorio

```text
.github/
├── CONTEXT-MAP.md                       # Mapa de todas las fuentes de contexto
├── instructions/
│   └── contexto-proyecto.instructions.md
├── skills/
│   ├── arquitectura-capas/SKILL.md      # Estructura, entidades, enums, constantes
│   ├── flujo-datos/SKILL.md             # Controller → Use Case → Repository → Mapper → Service
│   ├── convenciones-codigo/SKILL.md     # Javadoc, records, nombres, tests
│   └── verificacion/SKILL.md            # Compilar + tests + smoke + liberar 8080
└── prompts/
    ├── crear-modulo.prompt.md
    ├── agregar-endpoint.prompt.md
    └── diagnosticar-error.prompt.md
```

---

## 4. Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Java 21 LTS (toolchain Gradle) |
| Framework | Spring Boot 3.3.x (Web, Data JPA, Security, Validation, Actuator) |
| Build | **Gradle Kotlin DSL** + version catalog (`libs.versions.toml`) |
| Base de datos | PostgreSQL 16 + Flyway |
| Seguridad | Spring Security con acceso público, BCrypt |
| Docs | Springdoc OpenAPI (Swagger UI) |
| Mapeo | Mappers dedicados por módulo (sin MapStruct) |
| PDF | OpenPDF |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers (PostgreSQL) |
| Despliegue | Docker multi-stage + Docker Compose |

---

## 5. Modelo de datos (ER)

```text
┌─────────────────────┐          ┌─────────────────────┐
│ persona             │          │ cuenta              │
│─────────────────────│          │─────────────────────│
│ persona_id (PK)     │          │ numero_cuenta (PK)  │
│ nombres             │          │ tipo_cuenta         │
│ direccion           │          │ saldo_inicial       │
│ telefono            │          │ estado              │
└──────────┬──────────┘          │ cliente_id (FK) ────┼──► cliente.cliente_id
           │ 1:1 JOINED          └──────────┬──────────┘
           ▼                                │ 1:N
┌─────────────────────┐                     ▼
│ cliente             │          ┌─────────────────────────┐
│─────────────────────│          │ movimiento              │
│ cliente_id (PK/FK)  │          │─────────────────────────│
│ password (BCrypt)   │          │ movimiento_id (PK)      │
│ estado              │          │ numero_cuenta (FK)      │
└─────────────────────┘          │ fecha                   │
                                 │ tipo_movimiento         │
                                 │ valor (con signo)       │
                                 │ saldo (disponible)      │
                                 └─────────────────────────┘

Sin rol en cliente. El saldo disponible de la cuenta se calcula como
saldo_inicial + SUM(movimiento.valor); no se almacena.
```

---

## 6. Diagramas de secuencia

### Depósito

```text
Cliente    api             application        infrastructure      PostgreSQL
  │ POST /movimientos        │                   │                  │
  ├─────────►│ RegisterMovementUseCase            │                  │
  │          ├───────────────►│                   │                  │
  │          │                │ valida valor > 0  │                  │
  │          │                │ busca cuenta ─────►│ SELECT          │
  │          │                │◄──────────────────┤                  │
  │          │                │ saldo + valor     │                  │
  │          │                │ INSERT movimiento ─►│ (tx, @Version) │
  │          │                │ UPDATE saldo ─────►│                 │
  │          │◄───────────────┤ 201 Created       │                  │
  │◄─────────┤                │                   │                  │
```

### Retiro

```text
Cliente    api             application        infrastructure      PostgreSQL
  │ POST /movimientos        │                   │                  │
  ├─────────►│ RegisterMovementUseCase            │                  │
  │          ├───────────────►│                   │                  │
  │          │                │ busca cuenta ─────►│ SELECT          │
  │          │                │◄──────────────────┤                  │
  │          │                │ saldo < valor ────► throw SaldoInsuficienteException
  │          │◄───────────────┤ 409 BUSINESS_ERROR (tx revertida)    │
  │◄─────────┤                │                   │                  │
```

---

## 7. Reglas de negocio implementadas

1. Un cliente puede tener múltiples cuentas; una cuenta pertenece a un único cliente.
2. Una cuenta puede tener múltiples movimientos (historial inmutable).
3. Depósitos incrementan el saldo; retiros lo disminuyen.
4. **Retiros > saldo disponible** → `409 SaldoInsuficienteException`.
5. **Operaciones sobre cuentas inactivas** → `400 TransaccionInvalidaException`.
6. **Operaciones para clientes inactivos** → `400` (cuentas).
7. **Valores ≤ 0** → `400` (Bean Validation + dominio).
8. **Fecha automática** (`@PrePersist`) y **saldo resultante** registrado.
9. **Transaccionalidad** (`@Transactional` en casos de uso).
10. **Bloqueo optimista** (`@Version`) contra condiciones de carrera.
11. **Saldo disponible calculado**: `saldo_inicial + SUM(movimiento.valor)`; nunca se almacena una columna de saldo actual en la cuenta.
12. **Consistencia saldo ↔ historial**: el movimiento guarda el saldo resultante y el saldo de la cuenta se actualiza en la misma transacción.
13. **Dinero**: Value Object `Dinero` (BigDecimal, escala 2, HALF_UP). Nunca `double`/`float`.
14. **Eliminaciones lógicas** (`estado=false`): nunca físicas en datos financieros.

---

## 8. Endpoints

Base: `http://localhost:8080/api/v1`

Las APIs son públicas y no requieren autenticación ni autorización.

### Clientes
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/clientes` | Crear cliente (201 + Location) |
| GET | `/clientes?page=&size=&soloActivos=` | Listar paginado |
| GET | `/clientes/{id}` | Obtener por id |
| PUT | `/clientes/{id}` | Actualizar |
| PATCH | `/clientes/{id}/estado` | Activar/desactivar |
| DELETE | `/clientes/{id}` | Eliminación lógica |

> Cliente = Persona (herencia JOINED) + `password` (hash BCrypt) + `estado`. Sin `rol`. La respuesta expone `clienteId`, `nombres`, `direccion`, `telefono` y `estado`.

### Cuentas
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/cuentas` | Crear (número generado, 10 dígitos) |
| GET | `/cuentas` | Listar paginado |
| GET | `/cuentas/{numeroCuenta}` | Obtener por número |
| GET | `/cuentas/cliente/{clienteId}` | Cuentas de un cliente |
| PUT | `/cuentas/{numeroCuenta}` | Actualizar tipo/estado |
| PATCH | `/cuentas/{numeroCuenta}/estado` | Activar/desactivar |
| DELETE | `/cuentas/{numeroCuenta}` | Eliminación lógica |

### Movimientos
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/movimientos` | Registrar depósito (crédito `+`) / retiro (débito `−`) |
| GET | `/movimientos?page=&size=` | Listar paginado |
| GET | `/movimientos/{id}` | Obtener por id |
| GET | `/movimientos/cuenta/{numeroCuenta}` | Movimientos de una cuenta |
| GET | `/movimientos/reportes/cliente/{clienteId}?fechaInicio=&fechaFin=` | **Caso de uso 5**: listado por cliente y fechas |
| PUT | `/movimientos/{id}` | Editar tipo/valor (recalcula saldo) |
| DELETE | `/movimientos/{id}` | Eliminar y revertir el saldo |

> El **valor se almacena con signo**: crédito (depósito) positivo, débito (retiro) negativo. El `saldo` es el disponible resultante de cada transacción. Retiro sin saldo → `409` con mensaje **"Saldo no disponible"**.

**Formato del caso de uso 5** (ordenado por fecha):
```json
{
  "fecha": "2026-12-16",
  "cliente": "Marianela Montalvo",
  "numeroCuenta": "225487",
  "tipo": "CORRIENTE",
  "saldoInicial": 100.00,
  "estado": true,
  "movimiento": 600.00,
  "saldoDisponible": 700.00
}
```

### Reportes (Estado de cuenta)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/reportes?clienteId=&fechaInicio=&fechaFin=` | Estado de cuenta JSON: cuentas con saldos, movimientos y totales de créditos/débitos |
| GET | `/reportes/pdf?clienteId=&...` | Estado de cuenta en PDF descargable |
| GET | `/reportes/pdf-base64?clienteId=&...` | Estado de cuenta en PDF codificado **base64** dentro de un JSON |

**Filtros**: `clienteId` (obligatorio), `fechaInicio`, `fechaFin` (ISO, opcionales: por defecto último mes).

---

## 9. Ejemplo de error uniforme

```json
{
  "timestamp": "2026-12-14T10:00:00",
  "status": 409,
  "error": "BUSINESS_ERROR",
  "message": "Saldo insuficiente para realizar el retiro",
  "path": "/api/v1/movimientos"
}
```

| Código | Uso |
|---|---|
| 400 | Validación / transacción inválida |
| 401 | No aplica: las APIs son públicas |
| 403 | No aplica: las APIs son públicas |
| 404 | Recurso inexistente |
| 409 | Saldo no disponible, duplicado |
| 500 | Error interno (mensaje genérico) |

---

## 10. Ejecución

### Requisitos previos
- JDK 21 (Gradle toolchain lo **descarga automáticamente** si no existe, vía foojay-resolver)
- PostgreSQL local (Opción A) **o** Docker (Opción B)

---

### Opción A: Local SIN Docker (PostgreSQL nativo en 5432)

**Paso 1 — Crear la base de datos y el usuario** (una sola vez). Abre `psql` con el usuario `postgres` y ejecuta **cada sentencia por separado** (`CREATE DATABASE` no puede ir en el mismo bloque que otras):

```sql
CREATE USER banking WITH PASSWORD 'postgres';
```

```sql
CREATE DATABASE banking OWNER banking;
```

```sql
GRANT ALL PRIVILEGES ON DATABASE banking TO banking;
```

```sql
-- Conectate a la BD banking antes de este GRANT (\c banking en psql)
GRANT ALL ON SCHEMA public TO banking;
```

O desde PowerShell, comando por comando:

```powershell
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -c "CREATE USER banking WITH PASSWORD 'postgres';"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -c "CREATE DATABASE banking OWNER banking;"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE banking TO banking;"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -d banking -c "GRANT ALL ON SCHEMA public TO banking;"
```

**Paso 2 — Configurar las variables de entorno.** Crea el archivo `.env` en la raíz:

```env
DB_URL=jdbc:postgresql://localhost:5432/banking
DB_USER=banking
DB_PASSWORD=postgres
SPRING_PROFILES_ACTIVE=dev
```

**Paso 3 — Arrancar la aplicación** (Flyway crea las tablas automáticamente):

```bash
# Git Bash / Linux / macOS
DB_PASSWORD=postgres ./gradlew bootRun
```

```powershell
# PowerShell
$env:DB_PASSWORD="postgres"; ./gradlew bootRun
```

```cmd
:: CMD
set DB_PASSWORD=postgres && gradlew.bat bootRun
```

**Paso 4 — Verificar que levantó:**

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

Swagger: <http://localhost:8080/swagger-ui.html>

**Detener:** `Ctrl + C` en la terminal donde corre `bootRun`.

> **Nota:** `bootRun` no lee el archivo `.env`; las variables deben estar en la sesión de la terminal (paso 3). El resto de variables (`DB_URL`, `DB_USER`, `SPRING_PROFILES_ACTIVE`) tienen valores por defecto funcionales en el perfil `dev`.

**Seeders incluidos** (migración `V2__seeders_iniciales.sql`, idempotente):

| Cliente (nombres) | Datos |
|---|---|
| Jose Lema | Cuentas `478758` (AHORROS, 2000) y `585545` (CORRIENTE, 1000) |
| Marianela Montalvo | Cuentas `225487` (CORRIENTE, 100) y `496825` (AHORROS, 540) |
| Juan Osorio | Cuenta `495878` (AHORROS, 0) |

Movimientos del caso de uso 4: retiro −575 (478758), depósito +600 (225487), depósito +150 (495878), retiro −540 (496825). El saldo disponible se calcula: `saldo_inicial + SUM(valor)`.

---

### 🗑️ Script: BORRAR todo (solo limpieza)

⚠️ **Elimina la base de datos con TODOS sus datos.** No la recrea: después de ejecutarlo, la app no arrancará hasta que corras el script de creación.

Guarda como `db-drop.ps1` en la raíz del proyecto (o copia y pega en PowerShell):

```powershell
# ===== BORRAR BASE DE DATOS COMPLETA =====
# Detener la aplicacion si esta corriendo
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue |
  ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }

$psql = "C:\Program Files\PostgreSQL\16\bin\psql.exe"
if (-not (Test-Path $psql)) {
  Write-Error "psql no encontrado en $psql. Ajusta la ruta en este script."
  exit 1
}

Write-Output "=== Eliminando base de datos 'banking' ==="
$env:PGPASSWORD = "postgres"
& $psql -h localhost -U postgres -c "DROP DATABASE IF EXISTS banking;"
Write-Output "Base de datos 'banking' eliminada."
```

```bash
# Git Bash equivalente (ajusta la ruta de psql si difiere)
PGPASSWORD=postgres "/c/Program Files/PostgreSQL/16/bin/psql.exe" -h localhost -U postgres -c "DROP DATABASE IF EXISTS banking;"
```

> **Error "la base de datos está siendo utilizada por otros usuarios":** pgAdmin u otra sesión tiene la BD abierta. Cierra pgAdmin o ejecuta antes:
> ```sql
> SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='banking' AND pid <> pg_backend_pid();
> ```

> **Error "la autenticación password falló para el usuario postgres":** la contraseña de tu PostgreSQL nativo no es `postgres`. Ajusta `$env:PGPASSWORD` con la tuya. Para averiguarla no hay forma desde psql; pruébala en pgAdmin (donde ya iniciaste sesión funciona).

---

### 🌱 Script: CREAR todo (base limpia + estructura lista)

Crea usuario, base de datos y permisos. **Las tablas las crea Flyway solas** al arrancar la app (con los seeders incluidos).

Guarda como `db-create.ps1` en la raíz del proyecto (o copia y pega en PowerShell):

```powershell
# ===== CREAR USUARIO, BASE DE DATOS Y PERMISOS =====
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -c "CREATE USER banking WITH PASSWORD 'postgres';"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -c "CREATE DATABASE banking OWNER banking;"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U postgres -d banking -c "GRANT ALL ON SCHEMA public TO banking;"
Write-Output "Base de datos 'banking' creada. Arranca la app con: ./gradlew bootRun"
```

```bash
# Git Bash equivalente
PGPASSWORD=postgres "/c/Program Files/PostgreSQL/16/bin/psql.exe" -h localhost -U postgres -c "CREATE USER banking WITH PASSWORD 'postgres';"
PGPASSWORD=postgres "/c/Program Files/PostgreSQL/16/bin/psql.exe" -h localhost -U postgres -c "CREATE DATABASE banking OWNER banking;"
PGPASSWORD=postgres "/c/Program Files/PostgreSQL/16/bin/psql.exe" -h localhost -U postgres -d banking -c "GRANT ALL ON SCHEMA public TO banking;"
```

> **Error "el rol banking ya existe":** el usuario ya estaba creado; omite ese comando y sigue con `CREATE DATABASE`. Para forzar: `DROP USER IF EXISTS banking;` antes (solo si no tiene objetos dependientes).

---

### 🔄 Reinicio completo = BORRAR + CREAR + ARRANCAR

```powershell
# 1. Borrar
.\db-drop.ps1

# 2. Crear
.\db-create.ps1

# 3. Arrancar (Flyway aplica V1 esquema + V2 seeders automaticamente)
$env:DB_PASSWORD="postgres"; ./gradlew bootRun
```

#### Docker (reinicio completo en un comando)

```bash
docker compose down -v      # -v borra también el volumen con los datos
docker compose up --build -d
docker compose logs -f app  # veras: Migrating schema "public" to version 1 y 2
```

Después del reinicio, los datos sembrados vuelven a estar disponibles (clientes: Jose Lema, Marianela Montalvo y Juan Osorio con sus cuentas y movimientos).

---

### Opción B: Con Docker (todo contenedorizado)

**Paso 1 — Configurar `.env`** (copia desde `.env.example`):

```bash
cp .env.example .env
```

**Paso 2 — Levantar todo** (PostgreSQL + aplicación):

```bash
docker compose up --build -d
```

**Paso 3 — Verificar:**

```bash
docker compose ps                # estado de los contenedores
docker compose logs -f app       # logs en vivo de la aplicación
curl http://localhost:8080/actuator/health
```

**Detener / limpiar:**

```bash
docker compose down              # detiene y elimina contenedores
docker compose down -v           # además borra el volumen con los datos
```

> **Puerto 5432 ocupado por un PostgreSQL nativo:** el compose mapea PostgreSQL al **5433** del host; la app interna usa el hostname de Docker `postgres:5432`, así que no necesitas cambiar nada en `.env` para este modo.

---

### Pruebas

```bash
./gradlew clean test       # unitarias + MockMvc (Testcontainers requiere Docker)
./gradlew clean build      # compilación completa + pruebas
```

---

## 11. Decisiones arquitectónicas (defensa técnica)

| Decisión | Justificación |
|---|---|
| Flujo Controller → Use Case → Repository → Mapper → Infrastructure Service | Cada capa tiene una única responsabilidad; el repository concentra la lógica de negocio del módulo y el service solo persiste |
| Repositories con contrato abstracto en application | El use case depende de la abstracción (`ClientRepositoryAbstract`), testeable con Mockito sin Spring |
| Services abstractos en infrastructure | El repository no conoce JPA; el service concreto encapsula BCrypt, Specifications y queries |
| Entidades JPA en domain (`entity/`) | Única fuente de verdad del modelo de datos; los models de application son records independientes |
| Enums y constantes en domain | `Genero/TipoCuenta/TipoMovimiento` junto a sus entidades; `ReglasNegocio/MensajesNegocio/Formatos` centralizan límites y mensajes (ej. "Saldo no disponible") |
| Mappers dedicados por módulo | Toda conversión Request Model ⇄ Entity ⇄ Response Model vive en un solo lugar; sin duplicar transformaciones |
| Herencia JPA JOINED | Persona/Cliente comparten identidad sin columnas nulas; cliente_id es PK propia que referencia persona_id |
| Saldo disponible calculado | `saldo_inicial + SUM(movimiento.valor)` en cada consulta; el saldo siempre es consistente con el historial |
| Movimientos con signo | Crédito (depósito) positivo, débito (retiro) negativo; editar/eliminar recalcula el saldo |
| Flyway + `ddl-auto=validate` | Esquema versionado y auditable; Hibernate solo valida, nunca muta el esquema |
| APIs públicas sin autenticación | Requisito del enunciado; Spring Security solo provee BCrypt |
| Perfiles dev/test/prod | Configuración diferenciada sin tocar código; secretos por variables de entorno |