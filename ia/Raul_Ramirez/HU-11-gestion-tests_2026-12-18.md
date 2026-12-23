# HU-11 · Gestión de tests (back) — 18/12/2026

Conversación de trabajo para la parte back de la HU-11: `POST`, `PUT` y `DELETE /tests`. Respuestas del asistente resumidas.

---

**Raúl:** La siguiente es la HU-11, la gestión de tests del ADMIN. Antes de empezar, mira si puedo hacerla entera sin pisar lo que están haciendo los demás, y dime qué archivos tocaría.

**Asistente:** Sí: solo toca `TestService`, `TestController` y sus DTOs.

**Raúl:** Vale, vamos con la de back, te paso la issue. Mismo método que siempre: una tarea y un commit cada vez. Dime el nombre de la rama, los comandos para crearla desde `develop` y aplica el paso 1.

**Asistente:** Rama `feature/HU-11-gestion-tests` desde `develop`. Paso 1: `POST` y `PUT /tests` (ADMIN). Al editar un test ya realizado, 409 si cambian preguntas, puntuaciones, penalización o tiempo.

**Raúl:** Commit hecho. Sigue con el borrado, y piensa qué tiene que pasar con las realizaciones y los favoritos de ese test.

**Asistente:** Paso 2: `DELETE /tests/{id}` con 409 si tiene realizaciones; si no, borra también sus favoritos.

**Raúl:** Hecho. Ahora lo que necesita el listado A2 del ADMIN.

**Asistente:** Paso 3: `publicado=true|false` (solo ADMIN), y `fechaActualizacion` y `numRealizaciones` en `TestResumenResponse` para las columnas de A2.

**Raúl:** He visto un fallo: si busco un test cuyo nombre lleva tilde y la escribo sin ella (o al revés), no lo encuentra. Arréglalo con una consulta JPQL. Tiene que funcionar igual en H2 y en PostgreSQL, y no distinguir mayúsculas.

**Asistente:** Sustituye la Specification por `TestRepository.buscar` en JPQL con `translate(lower(...))`, que quita tildes en los dos lados. Funciona en H2 y PostgreSQL.

**Raúl:** Pásame un md de cada issue (back y front) con la checklist, los archivos, los commits y los avisos, para el equipo.

**Asistente:** Crea `HU-11_back.md` y `HU-11_front.md`.
