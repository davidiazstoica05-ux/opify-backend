# HU-05 · Favoritos (back) — 17/12/2026

Conversación de trabajo para la parte back de la HU-05: `GET /favoritos`, `PUT` y `DELETE /favoritos/{testId}`. Respuestas del asistente resumidas.

---

**Raúl:** Te paso las cuatro issues que quedan libres en el tablero. Hay compañeros trabajando a la vez, así que quiero coger la que menos archivos comparta con lo que están haciendo ellos, para no tener conflictos. ¿Cuál me recomiendas y por qué? Dímelo en pocas líneas.

**Asistente:** Recomienda HU-05 Favoritos: depende solo de HU-04 y no comparte archivos con las demás.

**Raúl:** Vamos con la HU-05 de back, te paso la issue. Igual que ayer: tarea por tarea, un commit por cada una, los cambios aplicados en mis archivos y los comandos de git en vertical para lanzarlos yo. Empieza por el paso 1.

**Asistente:** Paso 1: `PUT` y `DELETE /favoritos/{testId}` idempotentes (204), 404 si el test no existe o no está publicado, `@PreAuthorize("hasRole('USER')")`.

**Raúl:** Commit hecho. Sigue con el `GET /favoritos` paginado.

**Asistente:** Paso 2: `GET /favoritos` paginado con `PageResponse<FavoritoResponse>`.

**Raúl:** Hecho. Ahora el campo `favorito` en las respuestas de test. Si cambia algún DTO avísame, que entonces hay que tocar también la interface del front y `docs/API.md`.

**Asistente:** Paso 3: campo `favorito` en `TestResumenResponse` y `TestDetalleResponse`, calculado con `FavoritoRepository.findTestIdsFavoritos` (una consulta por página). Avisa de que cambia el DTO: hay que actualizar la interface del front y `docs/API.md`.

**Raúl:** Me dice un compañero que ya ha mergeado parte de esto. Dime cómo me pongo en la rama actualizada y qué tarea queda por hacer.

**Asistente:** Da los comandos `git fetch`, `git switch` y `git pull` y la tarea que falta.
