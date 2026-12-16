---
name: crear-modulo
description: Crea un modulo nuevo (entidad + models + mapper + repository + service + use case + controller + tests) siguiendo el flujo Controller → Use Case → Repository → Mapper → Infrastructure Service.
---

# Prompt: crear un modulo nuevo

Actua como arquitecto Java del proyecto banking-backend-v2. Antes de escribir codigo lee:

1. `.github/instructions/contexto-proyecto.instructions.md`
2. `.github/skills/arquitectura-capas/SKILL.md`
3. `.github/skills/flujo-datos/SKILL.md`

## Tarea

Crea el modulo `<NOMBRE>` (reemplaza por el nombre real) siguiendo EXACTAMENTE este orden:

1. **domain/entity/**: `<Nombre>Entity` (JPA, con `@Getter @Setter @NoArgsConstructor`, Javadoc en espanol sin tildes, autor Steveen Cues). Si necesita un enum propio, crealo en el mismo paquete `domain/entity`. Si introduce reglas nuevas (limites, mensajes), agregalas a `domain/constants/ReglasNegocio` o `MensajesNegocio` — nunca hardcodear.
2. **infrastructure/persistence/**: `<Nombre>JpaRepository extends JpaRepository`.
3. **infrastructure/services/<nombre>/**: `<Nombre>ServiceAbstract` (contrato) + `<Nombre>Service` (JPA puro, sin reglas de negocio) + `<Nombre>Services` (index).
4. **domain/models/<nombre>/**: `<Nombre>RequestModel`, `<Nombre>UpdateRequestModel`, `<Nombre>ResponseModel` (records con Bean Validation, en el nucleo del dominio).
5. **application/mappers/<nombre>/**: `<Nombre>Mapper` (`@Component`: Request Model → Entity, Entity → Response Model) + `<Nombre>Mappers` (index).
6. **application/repositories/<nombre>/**: `<Nombre>RepositoryAbstract` (contrato) + `<Nombre>Repository` (`@Component @Transactional`, logica de negocio, usa mapper + service abstracto) + `<Nombre>Repositories` (index).
7. **application/use_cases/<nombre>/**: `<Nombre>UseCase` (`@Service`, valida entrada/salida, depende SOLO del repository abstracto).
8. **api/**: `domain/dto/<nombre>/` (records con `@Schema`), `controller/<nombre>/<Nombre>Controller` (solo convierte DTO ↔ Model y llama al use case), `routes/<nombre>/<Nombre>Routes`.
9. **Excepciones**: si el modulo necesita 404/409 propias, crealas en `application/shared/exception/` y registralas en `GlobalExceptionHandler`.
10. **Tests**: unitario del use case (Mockito, mock del repository abstracto) en `src/test/java/com/banking/application/<nombre>/` y web test del controller (`@WebMvcTest`) en `src/test/java/com/banking/api/controller/<nombre>/`.

## Verificacion obligatoria

- `.\gradlew.bat compileJava compileTestJava`
- `.\gradlew.bat test --tests 'com.banking.application.*' --tests 'com.banking.api.*'`
- Smoke test del endpoint nuevo contra la API real y DETENER el backend al terminar (liberar 8080).

## Prohibido

- Adapters, puertos `*Port`, controllers que llamen services, logica de negocio en controllers/mappers/services, autenticacion.
