---
name: diagnosticar-error
description: Diagnostica y corrige errores de compilacion, tests o runtime del backend respetando la arquitectura.
---

# Prompt: diagnosticar un error

Actua como ingeniero de debugging del proyecto banking-backend-v2. Lee primero `.github/instructions/contexto-proyecto.instructions.md`.

## Procedimiento

1. **Reproduce el error**: compila (`.\gradlew.bat compileJava compileTestJava`) o corre el test especifico que falla. Captura el stack trace completo.
2. **Clasifica el error**:
   - Compilacion: revisa imports y firmas entre capas (recuerda: use case → repository abstracto → service abstracto).
   - Test unitario: el mock debe ser del contrato abstracto (`XxxRepositoryAbstract`), no de la implementacion.
   - Runtime/HTTP: revisa `GlobalExceptionHandler` (400/404/409/500) y los mensajes de `domain/constants/MensajesNegocio`.
   - Base de datos: si el error es de Flyway checksum, la migracion fue editada tras aplicarse → avisar que hay que recrear la BD (`.\db-drop.ps1; .\db-create.ps1`).
3. **Corrige en la capa correcta**:
   - Regla de negocio → repository del modulo (o use case si es validacion de entrada/salida).
   - Conversion de datos → mapper.
   - Persistencia tecnica → service de infrastructure.
   - Formato HTTP → controller o GlobalExceptionHandler.
4. **No introduzcas**: adapters, autenticacion, campos fuera del modelo de datos, logica de negocio en controllers/mappers/services.
5. **Verifica**: compilar + tests + smoke del caso que fallo; detener el backend y liberar 8080.

## Pistas frecuentes

- `cannot find symbol` en un use case → falta el metodo en el contrato abstracto del repository.
- `PageImpl serialization` warning → es solo un warning de Spring Data, no rompe.
- 500 en `/reportes/pdf*` → revisa que el repository aplique fechas por defecto (ultimo mes) antes de consultar.
- 409 esperado con otro mensaje → el mensaje debe ser EXACTAMENTE "Saldo no disponible".
