---
name: flujo-datos
description: Flujo obligatorio Controller → Use Case → Repository → Mapper → Infrastructure Service con ejemplo completo de creacion de cliente y deposito. Usar al agregar endpoints o modulos nuevos.
---

# Flujo de datos — Controller → Use Case → Repository → Mapper → Infrastructure Service

## Orden obligatorio (sin atajos)

```text
HTTP Request
    │
    ▼
[1] Controller (api)          — valida protocolo HTTP, DTO → Request Model, llama Use Case
    │
    ▼
[2] Use Case (application)    — valida entrada/salida, coordina, llama Repository (contrato abstracto)
    │
    ▼
[3] Repository (application)  — logica de negocio del modulo, llama Mapper y Service abstracto
    │
    ▼
[4] Mapper (application)      — Request Model → Entity, Entity → Response Model (sin logica)
    │
    ▼
[5] Infrastructure Service    — persistencia tecnica (JPA, BCrypt), sin reglas de negocio
    │
    ▼
Respuesta regresa por el mismo camino: Service → Repository (con Mapper) → Use Case → Controller → HTTP
```

## Ejemplo real: crear cliente (paso a paso en el codigo)

1. `ClientController.crear(CreateClientRequest)` — recibe el DTO HTTP (en `api/controller/client/`).
2. Convierte: `new ClientRequestModel(request.nombre(), ...)` — DTO → Request Model.
3. Ejecuta: `clientUseCase.crear(model)`.
4. `ClientUseCase.crear` — valida entrada (`validarEntrada`), llama `clientRepository.guardar(request, contrasena)`, valida salida (`validarSalida`).
5. `ClientRepository.guardar` — llama `clientMapper.toEntity(request)` (Request Model → Entity), luego `clientService.guardar(entity, contrasenaPlana)`.
6. `ClientService.guardar` — cifra la contrasena con BCrypt y ejecuta `jpa.save(entity)`.
7. El Repository recibe la entidad persistida y llama `clientMapper.toResponseModel(guardado)` (Entity → Response Model).
8. El Use Case valida la respuesta y la retorna.
9. El Controller convierte `ClientResponseModel` → `ClientResponse` (DTO HTTP) y responde `201 Created`.

## Ejemplo real: registrar movimiento (logica de negocio en el Repository)

1. `MovementsController.registrar` — DTO → `MovementRequestModel` → `movementsUseCase.registrar(model)`.
2. `MovementsUseCase.registrar` — valida `valor > 0`, llama `movementsRepository.registrar(request)`.
3. `MovementsRepository.registrar`:
   - `cuentaActiva(numeroCuenta)` — regla: la cuenta debe existir y estar activa.
   - `accountService.saldoDisponible(...)` — saldo actual via service abstracto.
   - DEPOSITO: `saldo + valor`; RETIRO: si `saldo < valor` → `throw new SaldoNoDisponibleException()` (409 "Saldo no disponible").
   - Signo: RETIRO → `valor.negate()` (debito negativo), DEPOSITO → positivo (credito).
   - `movementsMapper.toEntity(...)` + `movementsService.guardar(...)`.
4. Respuesta: `MovementResponseModel` → `MovementResponse` (DTO HTTP) con `201`.

## Reglas por componente

| Componente | SI puede | NO puede |
|---|---|---|
| Controller | Validar HTTP, convertir DTO↔Model, llamar Use Case | Logica de negocio, acceder a repositories/services |
| Use Case | Validar entrada/salida, coordinar, llamar Repository (abstracto) | Llamar services de infrastructure, mapear entidades |
| Repository | Logica de negocio del modulo, llamar Mappers y Services abstractos | Conocer HTTP, JPA directo |
| Mapper | Convertir Request Model ↔ Entity ↔ Response Model | Logica de negocio, acceso a BD |
| Infrastructure Service | JPA, BCrypt, Specifications | Reglas de negocio del modulo |

## Agregar un endpoint nuevo (checklist)

1. DTO HTTP en `domain/dto/<modulo>/` (con `@Schema` de Swagger).
2. Metodo en el controller del modulo: convierte DTO → Request Model y llama al use case.
3. Metodo en el use case: valida entrada/salida y delega en el repository abstracto.
4. Metodo en `XxxRepositoryAbstract` (contrato) + implementacion en `XxxRepository` (usa mapper + service abstracto).
5. Si hace falta persistencia nueva: metodo en `XxxServiceAbstract` + implementacion en `XxxService` (JPA).
6. Test unitario del use case (Mockito) y web test del controller (`@WebMvcTest`).
