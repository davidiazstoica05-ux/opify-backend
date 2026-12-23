# HU-04 · Catálogo de tests (back) — 16/12/2026

Conversación de trabajo para la parte back de la HU-04: `GET /tests?q=&etiqueta=` paginado. Respuestas del asistente resumidas.

---

**Raúl:** Te he pasado una carpeta con los dos proyectos de Opify, el back en Spring Boot y el front en Angular. Antes de tocar nada, échales un vistazo y fíjate en cómo están organizados (paquetes, DTOs, services, excepciones, componentes compartidos), para que lo que hagamos siga las mismas convenciones. Vamos a trabajar solo en local, sin tocar el repo remoto; yo te voy diciendo en qué proyecto va cada cosa. Hazme un resumen corto de cada uno.

**Asistente:** Revisa la estructura de `opify-backend` (Spring Boot, Java 21) y `opify-frontend` (Angular standalone).

**Raúl:** Te paso la issue HU-04 de back, la del catálogo de tests. La checklist tiene tres tareas: el `GET /tests?q=&etiqueta=` paginado, que un USER solo vea los tests publicados y cargar las etiquetas sin N+1. Quiero ir paso a paso en ese orden, con un commit por tarea, y no pases a la siguiente hasta que te diga. Ten en cuenta las reglas de la issue: `@PreAuthorize` en cada endpoint y no tocar `SecurityConfig`. Empieza contándome el plan y luego el paso 1.

**Asistente:** Plan en 3 tareas: búsqueda por texto y etiqueta paginada, que un USER solo vea tests publicados, y cargar las etiquetas sin N+1.

**Raúl:** Aplica el paso 1 directamente en los archivos, en mi rama de esta funcionalidad. Los comandos de git prefiero lanzarlos yo desde Git Bash, así que pásamelos tú, uno debajo de otro, y dime siempre en qué rama estoy.

**Asistente:** Rama `feature/HU-04-catalogo-tests` desde `develop`. Paso 1: filtro por `q` y `etiqueta` en `TestService.findAll` y `TestController`, devolviendo `PageResponse`. Da `git add` y `git commit`.

**Raúl:** Ya he hecho el commit del paso 1. Sigue con el 2 igual que antes: cambios en el archivo y los comandos de git en vertical.

**Asistente:** Paso 2: si quien llama es USER, se fuerza `publicado = true`, pida lo que pida. Usa `UsuarioActual` para saber el rol.

**Raúl:** Hecho el del paso 2. Vamos con el 3, y asegúrate de que de verdad se evita el N+1 al cargar las etiquetas de cada página.

**Asistente:** Paso 3: `findConEtiquetasByIdIn` con `@EntityGraph` para inicializar las etiquetas de la página en una sola consulta.

**Raúl:** Una cosa: no quiero que mergees nada. La rama tiene que salir de la rama base del proyecto y llevar solo los commits de esta issue. Dime cómo dejarla así y subirla sin tocar `develop`.

**Asistente:** Rehace la rama sobre `origin/develop` con `cherry-pick`. Advierte de no usar `git push origin HEAD:develop` y da `git push --force-with-lease -u origin HEAD:feature/HU-04-catalogo-tests`.

**Raúl:** Push hecho. ¿Qué me queda para dar la issue por cerrada?

**Asistente:** Recuerda compilar con `./mvnw -B verify` (no se pudo en su entorno) y abrir la PR a `develop` con `Closes #n`.
