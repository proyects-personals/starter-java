---
name: arquitectura-capas
description: Estructura de capas del backend bancario (domain, application, infrastructure, api), ubicacion de entidades, enums, constantes y reglas de dependencias. Usar al crear o modificar clases en cualquier capa.
---

# Arquitectura por capas — banking-backend-v2

## Estructura de paquetes (fuente de verdad)

```text
src/main/java/com/banking/
├── domain/                          # NUCLEO: entidades, models, dtos, enums, constantes
│   ├── entity/
│   │   ├── PersonaEntity.java       # Entidad raiz (JOINED)
│   │   ├── ClienteEntity.java       # Hereda de PersonaEntity
│   │   ├── CuentaEntity.java
│   │   ├── MovimientoEntity.java
│   │   ├── Genero.java              # Enum (atributo de PersonaEntity)
│   │   ├── TipoCuenta.java          # Enum (atributo de CuentaEntity)
│   │   └── TipoMovimiento.java      # Enum (atributo de MovimientoEntity)
│   ├── models/                      # Request/Response Models (records independientes)
│   │   ├── client/                  # ClientRequestModel, ClientUpdateRequestModel, ClientResponseModel
│   │   ├── account/                 # AccountRequestModel, AccountUpdateRequestModel, AccountResponseModel
│   │   └── movements/               # MovementRequestModel, MovementUpdateRequestModel, MovementResponseModel, MovementListItemModel, MovementReportModel
│   ├── dto/                         # DTOs HTTP (records con @Schema y Bean Validation)
│   │   ├── client/                  # CreateClientRequest, UpdateClientRequest, ChangeStatusRequest, ClientResponse
│   │   ├── account/                 # CreateAccountRequest, UpdateAccountRequest, AccountResponse
│   │   └── movements/               # CreateMovementRequest, UpdateMovementRequest, MovementResponse
│   └── constants/
│       ├── ReglasNegocio.java       # Limites, digitos, escala del dinero
│       ├── MensajesNegocio.java     # Mensajes de negocio (contrato del enunciado)
│       └── Formatos.java            # DateTimeFormatter de reportes
│
├── application/                     # CASOS DE USO + ORQUESTACION
│   ├── mappers/                     # Conversion Request Model <-> Entity <-> Response Model
│   │   ├── client/                  # ClientMapper + ClientMappers (index)
│   │   ├── account/                 # AccountMapper + AccountMappers (index)
│   │   └── movements/               # MovementsMapper + MovementsMappers (index)
│   ├── repositories/                # Logica de negocio de operaciones del modulo
│   │   ├── client/                  # ClientRepositoryAbstract (contrato) + ClientRepository (impl) + ClientRepositories (index)
│   │   ├── account/                 # AccountRepositoryAbstract + AccountRepository + AccountRepositories
│   │   └── movements/               # MovementsRepositoryAbstract + MovementsRepository + MovementsRepositories
│   ├── use_cases/                   # Casos de uso (uno por modulo)
│   │   ├── client/                  # ClientUseCase
│   │   ├── account/                 # AccountUseCase
│   │   └── movements/               # MovementsUseCase
│   └── shared/exception/            # Excepciones de aplicacion (404/400/409)
│
├── infrastructure/                  # DETALLES TECNICOS
│   ├── services/                    # Servicios de persistencia (SIN adapters)
│   │   ├── client/                  # ClientServiceAbstract (contrato) + ClientService (JPA + BCrypt) + ClientServices
│   │   ├── account/                 # AccountServiceAbstract + AccountService + AccountServices
│   │   └── movements/               # MovementsServiceAbstract + MovementsService (Specifications) + MovementsServices
│   ├── persistence/                 # JpaRepositories (ClienteJpaRepository, CuentaJpaRepository, MovimientoJpaRepository)
│   ├── report/                      # ReportePdfGenerator (OpenPDF)
│   └── config/                      # SecurityConfig (permitAll), OpenApiConfig
│
└── api/                             # HTTP (solo controllers, routes y shared; los DTOs viven en domain/dto)
    ├── controller/                  # client/ + account/ + movements/ (ClientController, AccountController, MovementsController, ReportController)
    ├── routes/                      # client/ + account/ + movements/ (registro de rutas por modulo)
    └── shared/                      # handler/GlobalExceptionHandler, response/ApiErrorResponse
```

## Reglas de dependencias (direccion unica)

```text
api ──► application (use_cases) ──► application (repositories abstract) ──► application (mappers)
                                              │                             │
                                              │                             ▼
                                              │                    domain (models)
                                              ▼
                                   infrastructure (services abstract)
                                              │
                                              ▼
                                   infrastructure (services concretos) ──► persistence (JPA) ──► domain (entities)
```

- `domain` NO depende de nada (solo jakarta.persistence y lombok para las entidades JPA).
- `application` depende de `domain` y de los contratos abstractos de `infrastructure/services`.
- `infrastructure` implementa los servicios abstractos y depende de `domain/entity`.
- `api` SOLO conoce los use cases de `application/use_cases`.
- **PROHIBIDO**: adapters, puertos (`*Port`), controllers que llamen services, use cases que llamen services directamente.

## Modelo de datos

| Tabla | PK | Columnas | Notas |
|---|---|---|---|
| persona | persona_id (BIGSERIAL) | nombre, genero, edad, identificacion (UNIQUE), direccion, telefono | Entidad raiz JOINED |
| cliente | cliente_id (FK → persona_id) | contrasena (BCrypt), estado | Sin rol |
| cuenta | numero_cuenta (VARCHAR 20) | tipo_cuenta, saldo_inicial, estado, cliente_id (FK) | Sin saldo_actual |
| movimiento | movimiento_id (BIGSERIAL) | numero_cuenta (FK), fecha, tipo_movimiento, valor (con signo), saldo | CHECK valor <> 0 |

**Saldo disponible** = `saldo_inicial + SUM(movimiento.valor)` — calculado en `CuentaJpaRepository.calcularSaldoDisponible`, nunca almacenado en cuenta.

## Constantes de dominio (usar SIEMPRE, no hardcodear)

- `ReglasNegocio.CONTRASENA_MIN` (4), `CONTRASENA_MAX` (72), `NUMERO_CUENTA_DIGITOS` (10), `DINERO_ESCALA` (2), `REPORTE_MESES_DEFECTO` (1).
- `MensajesNegocio.SALDO_NO_DISPONIBLE` ("Saldo no disponible" — EXACTO, contrato del enunciado), `VALOR_MAYOR_A_CERO`, `CUENTA_INACTIVA`, `CLIENTE_INEXISTENTE_O_INACTIVO`, etc.
- `Formatos.FECHA_HORA_REPORTE` para el PDF.
