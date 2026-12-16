---
name: convenciones-codigo
description: Convenciones de codigo Java del proyecto (Javadoc en espanol sin tildes, autor, records, nombres de paquetes, tests). Usar al escribir o revisar codigo.
---

# Convenciones de codigo — banking-backend-v2

## Javadoc y comentarios

- Comentarios en **espanol SIN tildes** (evita problemas de encoding UTF-8 en Windows): `gestion` no `gestión`, `numero` no `número`.
- Autor fijo: `@author Steveen Cues`, `@version 1.0.0`.
- Toda clase publica lleva Javadoc explicando su responsabilidad en el flujo.

## Estilo de clases

| Tipo | Patron | Ejemplo |
|---|---|---|
| Models (domain) | `record` con validaciones Bean Validation | `ClientRequestModel` |
| DTOs HTTP (api) | `record` con `@Schema` de Swagger | `CreateClientRequest` |
| Mappers | `@Component` con metodos de instancia | `ClientMapper` |
| Repositories | `abstract class` (contrato) + `class extends` (impl `@Component @Transactional`) | `ClientRepositoryAbstract` / `ClientRepository` |
| Services | `abstract class` (contrato) + `class extends` (impl `@Service @Transactional`) | `ClientServiceAbstract` / `ClientService` |
| Use Cases | `@Service` con un metodo publico por operacion | `ClientUseCase` |
| Index de paquete | clase final utilitaria `XxxMappers`/`XxxRepositories`/`XxxServices` | `ClientMappers` |
| Constantes | `final class` con constructor privado | `ReglasNegocio` |

## Nombres

- Paquetes de use cases: `use_cases` (con guion bajo, no `use-cases`, no valido en Java).
- Modulos: `client`, `account`, `movements` (en application/infrastructure/api); endpoints HTTP en espanol (`/clientes`, `/cuentas`, `/movimientos`).
- Excepciones: `XxxNoEncontradoException` (404), `NegocioException` (400), `SaldoNoDisponibleException` (409), `TransaccionInvalidaException` (400).

## Transacciones

- `@Transactional` en repositories y services concretos (escritura).
- `@Transactional(readOnly = true)` en consultas.
- Los use cases tambien declaran `@Transactional` para coordinar.

## Tests

- Unitarios de use cases: Mockito puro (`@ExtendWith(MockitoExtension.class)`), mock del repository abstracto. Paquete `com.banking.application.<modulo>`.
- Web tests: `@WebMvcTest(controllers = ..., excludeAutoConfiguration = SecurityAutoConfiguration.class)` con `@MockBean` del use case. Paquete `com.banking.api.<modulo>`.
- Integracion: Testcontainers PostgreSQL 16 (`@SpringBootTest @Testcontainers`). Requiere Docker; excluir si no esta disponible.
- Nombres de metodos de test descriptivos o `@DisplayName` en espanol sin tildes.

## Validacion automatica de reglas (el "ESLint de Java")

El proyecto tiene dos validadores que corren con el build y fallan si se rompe una regla:

### 1. Checkstyle (estilo y prohibiciones) — `config/checkstyle/checkstyle.xml`

```powershell
.\gradlew.bat checkstyleMain checkstyleTest   # reporte HTML en build/reports/checkstyle/
```

Reglas activas: sin tabs ni espacios al final, lineas max 120, sin imports sin usar/star/redundantes, orden de imports por grupos (`com.banking` → `io` → `jakarta` → `java` → `javax` → `lombok` → `org` → resto, statics al final), **prohibido `System.out`/`System.err`/`printStackTrace`**, **prohibido `double/float` para dinero**, nombres estandar (clases, metodos, constantes, paquetes), una clase top-level por archivo, llaves obligatorias, metodo max 80 lineas, max 6 parametros, complejidad ciclomatica max 12, Javadoc obligatorio en clases y metodos publicos.

### 2. ArchUnit (arquitectura como tests) — `src/test/java/com/banking/architecture/ArchitectureTest.java`

Se ejecutan con `.\gradlew.bat test` y fallan el build si se viola el flujo:

| Regla | Que valida |
|---|---|
| `CONTROLADORES_NO_ACCEDEN_INFRASTRUCTURE` | api no depende de infrastructure |
| `USE_CASES_NO_ACCEDEN_SERVICES` | use cases solo conocen el repository abstracto |
| `REPOSITORIES_USAN_SERVICES_ABSTRACTOS` | repositories orquestan mappers + services abstractos |
| `REPOSITORIES_NO_USAN_JPA_NI_SERVICES_CONCRETOS` | sin JPA directo en application |
| `MAPPERS_NO_ACCEDEN_PERSISTENCIA` | mappers solo transforman datos |
| `SERVICES_NO_DEPENDEN_DE_REPOSITORIES` | infrastructure sin logica de negocio |
| `DOMINIO_INDEPENDIENTE` | domain sin Spring ni otras capas |
| `MODELS_NO_DEPENDEN_DE_ENTIDADES` | models sin entidades JPA (enums si compartidos) |
| `PROHIBIDO_ADAPTERS` / `PROHIBIDO_PUERTOS` | sin adapters ni `*Port` |
| `PROHIBIDO_SYSTEM_OUT` / `INYECCION_POR_CONSTRUCTOR` | sin consola ni `@Autowired` en clases |
| `ESTRUCTURA_EN_CAPAS` | arquitectura en capas completa (layered) |

### Flujo de verificacion actualizado

```powershell
.\gradlew.bat checkstyleMain checkstyleTest   # 1. estilo
.\gradlew.bat test --tests 'com.banking.application.*' --tests 'com.banking.api.*' --tests 'com.banking.architecture.*'   # 2. tests + arquitectura
```

## Prohibido

- Adapters o carpetas `adapter`.
- Puertos `*Port` entre capas.
- Hardcodear mensajes de negocio o limites (usar `domain/constants`).
- `System.out.println` (usar SLF4J si hace falta log).
- Registrar contrasenas o montos en logs.
