# Mensajes de error en messages.properties (AD-RA03.b) · 2026-12-23

Conversación con Claude Code (modelo Claude Opus 5.5) en el repo `opify-backend`, rama `feature/mensajes-properties`.

> Nota: esta exportación la redactó el propio asistente al terminar la tarea. Recoge literal el
> encargo y las respuestas, y resume los comandos y lecturas de archivos que se hicieron entre medias.

---

## 1. Encargo (David)

> Actúa como un desarrollador senior de Spring Boot. Trabaja en el repo del backend de Opify. Te pido
> explícitamente que escribas el código de esta tarea, y que me expliques cada paso para que yo pueda
> defenderlo en clase.
>
> **Objetivo:** sacar a archivos `.properties` los mensajes de error que hoy están escritos en el código
> (criterio AD-RA03.b, obligatorio). La API tiene que responder igual que ahora: mismos códigos HTTP,
> mismos `type` y mismos textos en los errores de negocio. Solo cambia de dónde sale el texto.
>
> **Rama de partida: `develop`.** Comprobar `git status` (si hay cambios, parar y preguntar), cambiar a
> `develop`, traer `origin/develop`, crear `feature/mensajes-properties` y enseñar la rama y el último commit.
>
> **Antes de escribir código:** leer `AGENTS.md`, el paquete `error`, los DTO `*Request` y `PreguntaFiltro`,
> `application.properties` y los tests de los controllers; buscar todos los mensajes escritos a mano;
> explicar qué es un `MessageSource`; dar el plan por pasos y esperar a que lo apruebe.
>
> **Qué hay que hacer:** `messages.properties` en UTF-8 agrupado por temas y sin claves duplicadas;
> `spring.messages.encoding=UTF-8` y `spring.messages.fallback-to-system-locale=false` sin tocar
> `spring.web.locale`; excepciones propias con clave y argumentos (mantener `(entidad, id)` de
> `EntidadNoEncontradaException`); `GlobalExceptionHandler` como único sitio que traduce; `message = "{clave}"`
> en Bean Validation con `{min}`, `{max}` y `{value}`; externalizar también el 403 de `RealizacionHistorialService`.
>
> **Cuidado con:** `MessageFormat` y los números (1234 → 1.234), las comillas simples (`''`), y que una
> clave que falte se detecte en los tests.
>
> **Fuera del alcance:** `IllegalStateException` de `CargaInicial`/`CargaDemo`, logs, otros idiomas,
> reglas de negocio, endpoints, frontend.
>
> **Tests:** los actuales siguen pasando; nuevos tests de API (404 con id > 999, 409, 400 de negocio,
> 400 de validación con `errores[].mensaje`, 403 al borrar una realización ajena) y un test de claves.
> Terminar con `./mvnw -B verify`.
>
> **Git:** solo en `feature/mensajes-properties`; nada de commit, push ni PR sin preguntar; proponer
> mensaje de commit y una frase para avisar al grupo.
>
> **Al terminar:** explicar cada pieza y seguir un error de principio a fin, tabla de archivos creados
> y modificados (CE4.2) y exportar la conversación a `ia/davidiazstoica05-ux/mensajes-properties_<fecha>.md`.

## 2. Rama (asistente)

- `git status` en `docs/entrega-optativa`: sin cambios pendientes.
- `git fetch origin`, `git switch develop`, `git pull --ff-only origin develop` (ya estaba al día) y
  `git switch -c feature/mensajes-properties`.
- Rama actual `feature/mensajes-properties`; último commit `18c8e11 Mejora #45: borrar una etiqueta aunque
  esté en uso (back) (#46)`, el mismo hash que `origin/develop`.

## 3. Análisis y plan (asistente)

Se leyeron `AGENTS.md`, el paquete `error`, los 11 DTO `*Request`, `PreguntaFiltro`,
`ProblemDetailSecurityHandlers`, los `application*.properties`, los tests de los controllers, el `DataSeed`
y `RealizacionHistorialService`, y se buscaron con `grep` todos los `throw new`.

**Lo que se encontró:**

- Unos 35 `throw new` con texto en 9 servicios, más 11 `EntidadNoEncontradaException(entidad, id)`.
  "Ya existe un usuario con ese email" aparece 4 veces (Auth, Perfil y dos en Usuario); también se repiten
  "Ya existe un usuario con ese nombre de usuario" y "Alguna de las etiquetas no existe".
- `GlobalExceptionHandler`: 4 títulos y 5 detalles fijos, más el `"valor no válido"` de reserva.
- Ninguna anotación de Bean Validation tenía `message`: salían los textos por defecto de Hibernate Validator.
  Los tests no comprueban esos textos.
- El 403 de `RealizacionHistorialService` salía como `type: about:blank` y `title: Forbidden`, porque lo
  gestionaba Spring y no nuestros handlers.

**Qué es un `MessageSource`:** la interfaz de Spring que, dada una clave, unos argumentos y un `Locale`,
devuelve un texto. El código dice *qué* error es y el `.properties`, *cómo se escribe*. Spring Boot crea un
`ResourceBundleMessageSource` al detectar `messages.properties`; el handler lo usa para traducir claves;
`MessageFormat` sustituye `{0}` y `{1}` (solo cuando hay argumentos, y por eso la comilla doble `''` solo
hace falta en esos mensajes); Bean Validation usa el mismo `MessageSource` para `message = "{clave}"` e
Hibernate Validator rellena `{min}`, `{max}` y `{value}`.

**Plan:** configuración, `messages.properties` con claves `error.titulo.*`, `error.<tema>.<caso>` y
`validacion.<regla>`, base `ExcepcionConClave`, nueva `AccesoProhibidoException` para el 403 (con el mismo
formato), handler con `MessageSource` por constructor, servicios y DTO con claves, tests
`MensajesErrorApiTests` y `MensajesPropertiesTests`, y `./mvnw -B verify`.

**Decisiones propuestas:** (1) el nombre de la entidad del 404 se queda como argumento en las llamadas;
(2) los textos de validación pasan a ser propios ("es obligatorio") en vez de los de Hibernate.

## 4. Aprobación (David)

> si

## 5. Implementación (asistente)

1. Primero se escribió `MensajesErrorApiTests` y se pasó con el código **sin cambiar**, para fijar la
   respuesta de antes. Resultado: pasaban el 404, el 409, el 400 de negocio y el 403. El de validación
   fallaba, como era de esperar (comprueba los textos nuevos). Se descubrió que el 403 no trae `type` en el
   JSON: `about:blank` es el valor por defecto y Jackson no lo escribe. El test se ajustó a
   `jsonPath("$.type").doesNotExist()`.
2. `application.properties`: `spring.messages.encoding=UTF-8` y `spring.messages.fallback-to-system-locale=false`.
3. `messages.properties` con 47 claves agrupadas, comentarios sobre las comillas y sobre los ids.
4. `ExcepcionConClave` (abstracta: clave y argumentos), de la que extienden `ConflictoException`,
   `PeticionIncorrectaException`, `EntidadNoEncontradaException` (misma firma `(entidad, id)` y el id con
   `String.valueOf`) y la nueva `AccesoProhibidoException`.
5. `GlobalExceptionHandler`: `MessageSource` por constructor y los métodos `texto(...)` y `problema(...)`
   resueltos por clave; handler nuevo para `AccesoProhibidoException` con
   `ProblemDetail.forStatusAndDetail(FORBIDDEN, ...)`.
6. Servicios: 35 sustituciones, cada una comprobando cuántas veces aparecía el texto. En `PreguntaService`
   el orden pasa a `new PeticionIncorrectaException("error.pregunta.orden-no-permitido", o.getProperty())`.
   En `RealizacionHistorialService`, `ResponseStatusException` pasa a `AccesoProhibidoException`.
7. DTO: 57 anotaciones con `message = "{validacion.*}"`. El script tocó por error un comentario de
   `PreguntaRequest` y se dejó como estaba.
8. `MensajesPropertiesTests`: claves del código que están en el properties, ninguna clave sobrante, ningún
   texto repetido y comillas bien escritas.
9. `./mvnw -B verify`: **72 tests, 0 fallos, BUILD SUCCESS**.
10. Prueba de que el test de claves funciona: se cambió a propósito `error.usuario.email-repetido` por
    `error.usuario.email-repetidoo` en `PerfilService`, el test falló nombrando la clave y se restauró el archivo.
11. `docs/API.md` no cambia: solo documenta la forma `[{ campo, mensaje }]`.

## 6. Resultado final (asistente)

Ver el último mensaje de la conversación: explicación de cada pieza, recorrido de un error de principio a
fin, tabla de archivos para CE4.2, mensaje de commit propuesto y frase para el grupo.
No se hizo commit, push ni PR.
