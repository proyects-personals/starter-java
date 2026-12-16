---
name: agregar-endpoint
description: Agrega un endpoint HTTP a un modulo existente respetando el flujo de capas y actualizando tests.
---

# Prompt: agregar un endpoint

Actua como desarrollador Java del proyecto banking-backend-v2. Lee primero:

1. `.github/skills/flujo-datos/SKILL.md` (seccion "Agregar un endpoint nuevo")
2. `.github/skills/convenciones-codigo/SKILL.md`

## Tarea

Agrega el endpoint `<METODO> /api/v1/<ruta>` al modulo `<MODULO>` (client, account o movements):

1. **DTO HTTP** en `domain/dto/<modulo>/` (record con `@Schema` y Bean Validation). Si la respuesta es nueva, crea tambien el DTO de respuesta.
2. **Controller**: metodo que reciba el DTO, lo convierta a Request Model (`domain/models/`) y llame al use case. Sin logica de negocio. Documenta con `@Operation` y `@ApiResponses`.
3. **Use Case**: metodo publico que valide entrada/salida y delegue en el repository abstracto.
4. **Repository**: metodo en `XxxRepositoryAbstract` + implementacion en `XxxRepository` (usa el mapper y el service abstracto). Si falta persistencia, agrega el metodo al `XxxServiceAbstract` y implementalo en `XxxService` con JPA.
5. **Tests**: caso en el test unitario del use case y en el web test del controller.

## Verificacion obligatoria

- Compilar + tests + smoke test del endpoint (ver `.github/skills/verificacion/SKILL.md`).
- Detener el backend y liberar el puerto 8080 al terminar.

## Reglas

- No saltear capas: el controller NUNCA llama al repository ni al service.
- Mensajes de negocio desde `domain/constants/MensajesNegocio`.
- Errores: 400 validacion, 404 inexistente, 409 negocio.
