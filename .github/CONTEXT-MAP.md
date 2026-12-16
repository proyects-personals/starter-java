# Red de contexto del proyecto (mapa de conocimiento)

Este archivo conecta todas las fuentes de contexto del repositorio. Leelo primero
en cada sesion para saber donde esta cada cosa.

## Grafo de contexto

```text
                    ┌─────────────────────────────────────────────┐
                    │   .github/instructions/                     │
                    │   contexto-proyecto.instructions.md         │
                    │   (reglas criticas, comandos, semillas)     │
                    └──────────────────┬──────────────────────────┘
                                       │ referencia a
        ┌──────────────┬───────────────┼────────────────┬─────────────────┐
        ▼              ▼               ▼                ▼                 ▼
┌───────────────┐ ┌─────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ skills/       │ │ skills/     │ │ skills/      │ │ skills/      │ │ .github/     │
│ arquitectura- │ │ flujo-datos │ │ convenciones │ │ verificacion │ │ skill/       │
│ capas         │ │             │ │ -codigo      │ │              │ │ proyecto.md  │
│ (estructura,  │ │ (Controller │ │ (Javadoc,    │ │ (tests,      │ │ (enunciado   │
│ entidades,    │ │ →UseCase→   │ │ records,     │ │ smoke test,  │ │ original de  │
│ models,       │ │ Repository→ │ │ nombres)     │ │ puerto 8080) │ │ la prueba)   │
│ enums,        │ │ Mapper→     │ └──────────────┘ └──────────────┘ └──────────────┘
│ constantes)   │ │ Service)    │
└───────┬───────┘ └──────┬──────┘
        │                ▼
        │         ┌─────────────────────────────────────┐   ┌─────────────────────────────────────┐
        │         │ CODIGO (fuente de verdad)           │   │ prompts/                            │
        └────────►│ domain/{entity,models,constants}    │◄──┤ tareas repetibles listas para usar  │
                  │ application/{mappers,repositories,  │   │ (nuevo modulo, nuevo endpoint,      │
                  │   use_cases}                        │   │  diagnostico de errores)            │
                  │ infrastructure/{services,persistence│   └─────────────────────────────────────┘
                  │   ,report,config}                   │
                  │ api/{client,account,movements,      │   ┌─────────────────────────────────────┐
                  │   shared}                           │◄──┤ ENTREGABLES raiz                    │
                  └─────────────────────────────────────┘   │ BaseDatos.sql                       │
                                                            │ Banking-API.postman_collection.json │
                                                            │ README.md                           │
                                                            └─────────────────────────────────────┘
```

## Workflows de CI (.github/workflows/)

- `ci.yml` — build + checkstyle + tests + JAR (push/PR a main, develop).
- `integration.yml` — tests con Testcontainers PostgreSQL 16 (push a main, PR, manual).
- `security.yml` — dependencyUpdates + CodeQL (push/PR, semanal, manual).
- `pr-labels.yml` / `pr-summary.yml` — etiquetas y resumen automatico del PR.
- `release.yml` — release de GitHub con el JAR (manual).

## Cuando usar cada fuente

| Situacion | Leer primero | Despues |
|---|---|---|
| Cualquier tarea en el backend | `instructions/contexto-proyecto.instructions.md` | skill segun la tarea |
| Crear/modificar entidades, enums o constantes | `skills/arquitectura-capas` | `skills/convenciones-codigo` |
| Agregar endpoint o modulo | `skills/flujo-datos` | `skills/arquitectura-capas` |
| Escribir o revisar codigo | `skills/convenciones-codigo` | — |
| Verificar cambios / cerrar tarea | `skills/verificacion` | — |
| Duda del enunciado original | `.github/skill/proyecto.md` | — |
| Tarea repetible (modulo, endpoint, bug) | `prompts/*.prompt.md` | skills relacionadas |

## Reglas de oro (resumen de 10 lineas)

1. Flujo: Controller → Use Case → Repository → Mapper → Infrastructure Service. Sin adapters.
2. Entidades, models, enums y constantes viven en `domain` (`entity/`, `models/` y `constants/`).
3. APIs publicas: sin JWT, sin login, `permitAll()`.
4. Contrasena minima 4 caracteres; se cifra con BCrypt en `ClientService`.
5. Saldo disponible = saldo_inicial + SUM(movimiento.valor); nunca se almacena.
6. Movimientos con signo: deposito +, retiro −; 409 "Saldo no disponible" exacto.
7. Eliminacion logica (estado=false), nunca fisica.
8. Flyway versionado + ddl-auto=validate; no editar migraciones aplicadas sin avisar.
9. Errores uniformes {timestamp, status, error, message, path}.
10. Verificar siempre: compilar + tests + smoke; y liberar el puerto 8080 al terminar.
