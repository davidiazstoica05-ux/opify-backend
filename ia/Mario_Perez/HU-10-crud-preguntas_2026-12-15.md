# HU-10 · CRUD de preguntas - 15/12/2026

Conversación de trabajo para la segunda PR de la HU-10 (banco de preguntas): rama nueva, plan de
`GET /{id}`, `POST`, `PUT` y `DELETE`, e implementación guiada de `GET /preguntas/{id}`.
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** Soy Mario (`perezacmar25-cpu`). HU-10, rama `feature/HU-10-crud-preguntas`. Ya está hecho
`GET /preguntas`. Toca `GET /{id}`, `POST`, `PUT` y `DELETE`.

**Asistente:** Lee `AGENTS.md`, `docs/API.md`, el modelo y el código actual (`PreguntaController`,
`PreguntaService`, `PreguntaRepository`, DTOs de pregunta, `GlobalExceptionHandler`). Avisa de que
`AGENTS.md` pide guiar sin escribir código y de que la rama `feature/HU-10-crud-preguntas` no existe:
Mario sigue en `feature/HU-10-get-preguntas`. Propone un plan:

1. `GET /{id}`: `findConOpcionesById` (ya existe, con `EntityGraph`) y `EntidadNoEncontradaException` → 404.
   Un método privado "buscar o 404" reutilizable en PUT y DELETE.
2. `POST` (201): crear la `Pregunta` y añadir las opciones con `addOpcion` (asigna `pregunta` y `orden`).
   `@Size(min = 2)` deja pasar `opciones: null` (falta `@NotNull`); la regla "al menos 1 correcta" va en el
   servicio con `PeticionIncorrectaException` (400).
3. `PUT`: vaciar la lista de opciones y volver a añadirlas, sin asignar una lista nueva (`orphanRemoval`).
   Riesgo: `RespuestaUsuario.opcionesMarcadas` apunta a `Opcion`; si la pregunta ya está en un test hecho,
   borrar sus opciones choca con la FK. Decisión de negocio a hablar con el grupo y documentar en `API.md`.
4. `DELETE` (204): 409 con `ConflictoException` si `testPreguntaRepository.existsByPreguntaId(id)`.
5. Marcar las filas en `docs/API.md`, `./mvnw -B verify` y exportar la conversación.

Pregunta si escribe el código o guía.

**Mario:** No está en develop, puedes confirmarlo tú mismo accediendo al enlace del repo en las instrucciones.

**Asistente:** Lo confirma con `git fetch`: `origin/develop` está en la HU-01 y el commit del GET solo
está en `origin/feature/HU-10-get-preguntas`. Recomienda crear la rama nueva desde la del GET y, como las
PR se mergean con squash, rebasarla con `git rebase --onto origin/develop <commit del GET>` antes de
abrir la PR del CRUD (o abrirla con base `feature/HU-10-get-preguntas`).

**Mario:** Tú ve diciéndome lo que hacer. Cómo empezamos la siguiente issue.

**Asistente:** Intenta leer las issues de la HU-10 y no puede (sin acceso desde su entorno). Da el paso 0
(crear la rama y mover la tarjeta del kanban) y el paso 1: `GET /preguntas/{id}` con un método privado
que busca o lanza `EntidadNoEncontradaException`, un método público `@Transactional(readOnly = true)` que
devuelve `PreguntaResponse`, y un `@GetMapping("/{id}")` con `@PathVariable`. Prueba: `/preguntas/1` → 200
y `/preguntas/9999` → 404 en Problem Details.

**Mario:** ¿Y por qué en la conversación de antes sí has podido hacerlo?

**Asistente:** No puede ver otra conversación. Lo probable: el acceso a GitHub es por sesión, esta vez lo
pidió con permiso de escritura cuando bastaba con lectura (fallo suyo) o allí se aprobó a mano. Pide
permiso para solicitar solo lectura.

**Mario:** Sí.

**Asistente:** Lee las issues públicas. Back #13: falta `GET /{id}`, `POST`/`PUT` con opciones (mínimo 2,
al menos 1 correcta, si no 400) y `DELETE` (409 si está en algún test). Front #13: `PreguntaService`,
A6/A7, A8 con `FormArray` y A9 diálogo de borrado. Avisos:
- La PR del GET no debe llevar `Closes #13` (cerraría la issue a medias): "Parte de #13" y `Closes #13`
  solo en la última.
- La issue propone ramas `feature/<n>-…` y `AGENTS.md` `feature/HU-XX-…`: mantener `HU-10` por coherencia.

**Mario:** Dame comandos de git para crear la rama.

**Asistente:**
```
git switch feature/HU-10-get-preguntas
git pull
git switch -c feature/HU-10-crud-preguntas
git push -u origin feature/HU-10-crud-preguntas
```

**Mario:** (pega la salida del push) ¿Se ha hecho una PR?

**Asistente:** No. Es un aviso de GitHub con el enlace para abrirla. No abrirla hasta tener el CRUD.

**Mario:** Cómo empezamos. Explícamelo bien que lo entienda.

**Asistente:** Explica el recorrido controller → service → repository; por qué `findConOpcionesById`
(el `EntityGraph` trae las opciones en una consulta y evita `LazyInitializationException`); qué es
`Optional`; por qué lanzar una excepción en vez de devolver `null` (el `GlobalExceptionHandler` la
convierte en 404 Problem Details); para qué sirve `@Transactional(readOnly = true)`; y cómo funciona
`@PathVariable`. Da los esqueletos de los métodos sin rellenar.

**Mario:** ¿Qué le paso a la excepción?

**Asistente:** El constructor es `EntidadNoEncontradaException(String entidad, Object id)` y monta el
mensaje "No existe %s con id %s", que llega al front en `detail`. Se le pasa `"pregunta"` y el `id`.

**Mario:** En el método del service me refiero, cuando la lanzo.

**Asistente:** Dentro de `orElseThrow` con una lambda: `() -> new EntidadNoEncontradaException("pregunta", id)`.
No se escribe `throw` (lo hace `orElseThrow`) y va en lambda para que solo se cree si hace falta.

**Mario:**
```java
public Pregunta buscarPorId(Long id){
    return preguntaRepository.findById(id)
            .orElseThrow(() -> new EntidadNoEncontradaException("pregunta", id));
}
```
Ahora qué.

**Asistente:** Dos cambios: `private` (devuelve la entidad, que no debe salir del service) y
`findConOpcionesById` en vez de `findById` (una consulta en vez de dos). Siguiente: el método público
`obtenerPorId` y el del controller.

**Mario:** ¿Que hay uno public y otro private?

**Asistente:** El privado devuelve la entidad y se reutiliza en GET, PUT y DELETE (PUT y DELETE necesitan
la entidad, no el DTO). El público devuelve el DTO al controller. Con uno solo habría que romper la regla
de no sacar entidades o repetir el `orElseThrow` en cada método.

**Mario:**
```java
public PreguntaResponse obtenerPorId(Long id){
    return PreguntaResponse.of(preguntaRepository.findById(id))
}
```

**Asistente:** `findById` devuelve `Optional<Pregunta>`, no compila con `of(...)` y además se salta el 404:
hay que llamar a `buscarPorId(id)`. Faltan el `;` y `@Transactional(readOnly = true)`.

**Mario:** Dame pistas de cómo quedaría.

**Asistente:** Esqueletos con huecos: `PreguntaResponse.of( ___ )` con el método del service que devuelve
una `Pregunta`, y `preguntaRepository.___(id)` con el método que lleva el `@EntityGraph`.

**Mario:**
```java
private Pregunta buscarPorId(Long id){
    return preguntaRepository.findById(id)
            .orElseThrow(() -> new EntidadNoEncontradaException("pregunta", id));
}

@Transactional(readOnly = true)
public PreguntaResponse obtenerPorId(Long id){
    return PreguntaResponse.of(buscarPorId(id));
}
```

**Asistente:** El público está bien. Falta cambiar `findById` por `findConOpcionesById`. Esqueleto del
controller con huecos para la ruta, la anotación y el método del service.

**Mario:**
```java
@GetMapping("")
public PreguntaResponse findById(@RequestParam Long id) {
    return preguntaService.obtenerPorId(id);
}
```

**Asistente:** `""` choca con `findAllTexto` (*Ambiguous mapping*, no arranca): debe ser `"/{id}"`.
`@RequestParam` lee lo que va tras `?` (`/preguntas?texto=…`); `@PathVariable` lee un trozo de la ruta
(`/preguntas/5`), que es lo que pide `API.md`.

**Mario:** ¿No se usa el `ResponseEntity`?

**Asistente:** No hace falta: devolver el DTO a secas ya da un 200, y el 404 lo pone el
`GlobalExceptionHandler`. `ResponseEntity` sirve para controlar estado y cabeceras: se usará en el POST
(201, o `ResponseEntity.created(uri)` con `Location`) y en el DELETE (204), o con `@ResponseStatus`.

**Mario:** Ya con esto, ¿qué faltaría?

**Asistente:** Revisa el `git diff`: el GET está bien. Retoques: quitar `import java.util.Optional;` que no
se usa y escribir `@GetMapping("/{id}")` con barra. Siguiente: probar `/preguntas/1` y `/preguntas/9999`,
commit `HU-10: GET /preguntas/{id}` y continuar con `POST`, `PUT` y `DELETE`, `API.md` y
`./mvnw -B verify`. Antes del PUT, decidir con el grupo qué pasa al editar una pregunta que ya está en un test.

**Mario:** Seguimos.

*(Se interrumpe para exportar la conversación.)*

**Mario:** Tengo que añadir esta conversación a la carpeta `ia`. Hazlo.

**Asistente:** Crea este archivo, `ia/Mario_Perez/HU-10-crud-preguntas_2026-12-15.md`, con el mismo
formato que el de la primera PR.

---

## Continuación: `POST /preguntas`

**Mario:** Sigo con la HU-10 (banco de preguntas), issue #13 en back y front. Lee `AGENTS.md` de los dos
repos y sigue sus reglas: guíame paso a paso sin escribirme el código. Estado: rama
`feature/HU-10-crud-preguntas` creada desde `feature/HU-10-get-preguntas` y subida; la PR del GET
(commit `cde3114`) aún no está en `develop` (cuando se mergee: `git rebase --onto origin/develop cde3114
feature/HU-10-crud-preguntas`); hecho `GET /preguntas/{id}`. Siguiente: POST, PUT, DELETE, `API.md`,
`verify` y log; después el front. Empezamos por el POST. Explícamelo bien para que lo entienda.

**Asistente:** Lee los dos `AGENTS.md`, `docs/API.md`, `Pregunta`, `Opcion`, los DTOs de `dto/pregunta`,
`GlobalExceptionHandler`, `PreguntaService` y `PreguntaController`. Explica el POST en tres sitios:
- `PreguntaRequest`: casi todas las anotaciones de Bean Validation aceptan `null`; `@Size(min = 2)` deja
  pasar `opciones: null` y acabaría en un `NullPointerException` (500). Añadir `@NotNull` al campo y también
  dentro del genérico (`List<@NotNull @Valid OpcionRequest>`), porque `@Valid` sobre un elemento `null` no
  valida nada. Propone dejar el "mínimo 2" en las anotaciones (el 400 de validación trae la lista
  `errores` con el campo, útil para el formulario A8) y la regla "al menos 1 correcta" en el servicio con
  `PeticionIncorrectaException`. No cambia la forma del JSON, así que no hay que tocar el front ni `API.md`.
- Controller: `@PostMapping`, `@Valid @RequestBody` (sin `@Valid` no se ejecuta ninguna validación) y el
  201 con `@ResponseStatus(HttpStatus.CREATED)` o con `ResponseEntity.created(uri)`; acordar una forma con
  el equipo.
- Servicio: `crear` con `@Transactional` (sin `readOnly`, todo o nada); validar; crear la `Pregunta` sin
  tocar `opciones`; añadir cada `Opcion` (solo `texto` y `correcta`) con `addOpcion`; `save` y devolver
  `PreguntaResponse.of(...)`. Por qué `addOpcion`: el lado dueño de la relación es `Opcion.pregunta`
  (`mappedBy` en `Pregunta`), y sin él `pregunta_id` queda a `null` con `optional = false`; además calcula
  `orden`. `setOpciones` no enlaza la vuelta y, con `orphanRemoval`, sustituir la colección da error. Un
  solo `save` basta por `cascade = ALL`.
- Tabla de pruebas: válida → 201; 2 correctas → `multiple: true`; sin `opciones` → 400; 1 opción → 400;
  `texto` vacío → 400 en `opciones[0].texto`; ninguna correcta → 400 `peticion-incorrecta`.

**Mario:** Dime paso a paso lo que hacer, bien explicado. Actúa como experto en Java. Quiero que me
expliques paso a paso lo que debo seguir para hacer la siguiente issue.

**Asistente:** Lo interpreta como lo que queda del back de la #13. Lee además `TestPreguntaRepository`,
`RespuestaUsuario`, `TestPregunta`, `ConflictoException` y `OpcionResponse`. Da una guía por bloques:
1. POST (lo anterior, ordenado en pasos 1.1–1.5, con el método privado `validarOpciones` reutilizable).
2. PUT. Antes, decidir con el grupo: `clear()` con `orphanRemoval` borra las filas de `Opcion`, y si alguna
   está en `respuesta_usuario_marcada` salta la FK (`DataIntegrityViolationException`, 500). Opciones:
   A) 409 si la pregunta está en algún test; B) 409 si alguien ya la ha contestado
   (`existsByPreguntaId` en `RespuestaUsuarioRepository`, HU-06, también de Mario); C) actualizar las
   opciones por id (cambia el DTO). Recomienda la B y documentarla en `API.md`. Pasos: `buscarPorId`,
   regla del 409, `validarOpciones`, setters sobre la entidad *managed* (*dirty checking*),
   `getOpciones().clear()` y `addOpcion` (vaciar antes para que `orden` empiece en 1), y
   `preguntaRepository.flush()` antes de montar el response, porque las opciones nuevas solo se persisten
   al hacer *flush* y sin él saldrían con `id: null`. No usar `setOpciones(new ArrayList<>())` ni `save`.
3. DELETE: primero el 404 con `findById` (`deleteById` no lanza nada si el id no existe en Spring Data 3+),
   después el 409 con `testPreguntaRepository.existsByPreguntaId` (y con las respuestas si se elige la B),
   y `delete` (la cascada borra las opciones). Controller con `@ResponseStatus(HttpStatus.NO_CONTENT)`.
4. Cierre: marcar ✅ en `API.md` y apuntar las decisiones, `./mvnw -B verify`, completar este log, y el
   rebase con `git push --force-with-lease` cuando se mergee la PR del GET (sin `Closes #13` hasta la última PR).

**Mario:** Haz tú el post. Yo ya lo entiendo.

**Asistente:** Escribe el POST directamente en los archivos:
- `PreguntaRequest`: `@NotNull @Size(min = 2) List<@NotNull @Valid OpcionRequest> opciones`, con un
  comentario que explica por qué hace falta `@NotNull`.
- `PreguntaService`: `crear(PreguntaRequest)` con `@Transactional`, builder de `Pregunta` sin `opciones`,
  bucle con `addOpcion(Opcion.builder().texto(...).correcta(...).build())` y
  `PreguntaResponse.of(preguntaRepository.save(pregunta))`; y el privado `validarOpciones`, que lanza
  `PeticionIncorrectaException("La pregunta debe tener al menos una opción correcta")` si
  `anyMatch(OpcionRequest::correcta)` da `false`.
- `PreguntaController`: `create` con `@PostMapping`, `@ResponseStatus(HttpStatus.CREATED)` y
  `@Valid @RequestBody PreguntaRequest`.

Avisa de que no lo ha compilado: hay que pasar `./mvnw -B verify` y la tabla de pruebas.

**Mario:** ¿Para qué sirve `anyMatch`?

**Asistente:** Es un método de `Stream` que devuelve `true` en cuanto **un** elemento cumple la condición
y `false` si no la cumple ninguno. Se para al encontrar el primero y con una lista vacía da `false`.
`OpcionRequest::correcta` equivale a `o -> o.correcta()`. Sus hermanos: `allMatch` (¿todos?) y
`noneMatch` (¿ninguno?).

**Mario:** No entiendo muy bien ese método.

**Asistente:** Lo compara con el bucle equivalente:
```java
boolean hayCorrecta = false;
for (OpcionRequest opcion : request.opciones()) {
    if (opcion.correcta()) {
        hayCorrecta = true;
        break;
    }
}
```
`stream()` pasa las opciones de una en una, `anyMatch` pregunta a cada una "¿eres correcta?" y para en la
primera que dice que sí. Ejemplo con A (false), B (true) y C: sigue con A, para en B y C ni la mira.

**Mario:** ¿Y eso es para validar que el admin pone una opción correcta?

**Asistente:** Sí. En la corrección (HU-06) se compara lo marcado con las opciones correctas; una pregunta
sin ninguna correcta no se podría acertar nunca. Aunque el formulario A8 también lo compruebe, el back
debe validarlo, porque se le pueden mandar peticiones sin pasar por el front (Postman). La validación del
front es para avisar al momento; la del back es la que protege los datos.

**Mario:** Vale, está bien, dame commit.

**Asistente:**
```
git add src/main/java/com/salesianostriana/dam/opify/dto/pregunta/PreguntaRequest.java src/main/java/com/salesianostriana/dam/opify/service/PreguntaService.java src/main/java/com/salesianostriana/dam/opify/controller/PreguntaController.java
git commit -m "HU-10: POST /preguntas con validación de opciones (parte de #13)"
git push
```
Antes, pasar `./mvnw -B verify` y probar el POST.

**Mario:** Exporta esta conversación a la carpeta de Mario Pérez de `ia`.

**Asistente:** Añade esta continuación a `ia/Mario_Perez/HU-10-crud-preguntas_2026-12-15.md`.
