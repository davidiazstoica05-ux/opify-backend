# Diario de equipo · Opify

**Equipo:** Raúl Ramírez, Mario Pérez, David Díaz y Javier Molina
**Periodo:** del 14 al 23 de diciembre de 2026

## Cómo se han medido las horas

- **Horas de commits (todo el equipo):** estimadas a partir de la actividad en GitHub. Cada tramo empieza unos 30 minutos antes del primer commit y termina en el último. No incluyen el diseño, las reuniones, la planificación ni las pruebas que no dejan commit.
- **Horas de planificación y revisión (solo David):** se suman a las anteriores y son una **estimación propia**, no un registro cronometrado. Se han calculado a partir de las reuniones del acta, los commits y las horas de sus conversaciones con la IA, y se han redondeado a medias horas. Las del 14 de diciembre las indica David de memoria. En cada día aparecen separadas de las horas de commits.
- **HU-01 de David (15 de diciembre):** sus 2,5 h de programación se han añadido después con ese mismo criterio, porque el registro de commits de ese día solo contaba desde las 20:37.
- **Mario, Raúl y Javier:** sus horas son solo las de commits. Las reuniones y la planificación en las que participaron no están contadas, así que sus totales no se pueden comparar directamente con el de David.

## Resumen de horas

| Día | David: commits | David: planificación y revisión | Mario | Raúl | Javier | Total |
|---|---|---|---|---|---|---|
| 14/12 | – | 6 | – | – | – | 6 |
| 15/12 | 2,5 | 2,5 | 2,5 | – | – | 7,5 |
| 16/12 | 5,5 | 0,5 | 4,5 | 3 | 2 | 15,5 |
| 17/12 | 4 | 0,5 | 5 | 3 | 6 | 18,5 |
| 18/12 | 6 | 1 | 3,5 | 2 | 2 | 14,5 |
| 19/12 | 1,5 | – | 0,5 | – | – | 2 |
| 20/12 | – | – | 0,5 | – | – | 0,5 |
| 21/12 | 5 | 1 | 3 | 2 | 1 | 12 |
| 22/12 | 2,5 | 2 | 1 | – | – | 5,5 |
| **Total** | **27** | **13,5** | **20,5** | **10** | **11** | **82** |

David suma 40,5 h en total. El trabajo del 23 de diciembre no está incluido en las horas.

---

## 14 de diciembre – Lunes

**Horas registradas: 6 h (solo David)**

1. Análisis de cómo queremos que sea la aplicación.
2. Creación del Figma para visualizar el concepto del diseño y, a partir de ahí, tomar las funcionalidades y entidades de la aplicación.
3. Creación del multirepo con la carpeta de IA incluida, para adjuntar ahí las herramientas que hemos usado, y la base del proyecto hecha, con las entidades colocadas tanto en el frontend como en el backend.
4. Asignación de historias de usuario.

**David – 6 h (estimación propia)**

- Preparación de los repositorios y del proyecto base, prototipo en Figma y preparación de las historias de usuario para las issues (4,5 h).
- Dos reuniones de equipo (1,5 h).

---

## 15 de diciembre – Martes

**Horas totales registradas: 7,5 h** (las de commits de Mario, desde las 20:37)

1. Creación del documento base del acta de reunión de equipo.
2. Reparto de issues para cada uno.
3. Daily para ver lo que vamos a hacer cada uno y cómo lo vamos a plantear.
4. David tiene que terminar la funcionalidad 1 del usuario actual, Mario empezará por el GET de preguntas, que es la 10, y Raúl por la 4.

**David – 5 h (estimación propia)**

- Programación de la HU-01, base común (2,5 h).
- Planificación y revisión (2,5 h): reunión de equipo (0,5 h), y configuración de las reglas de ramas y del CI y organización de las revisiones (2 h).

**Mario – 2,5 h (20:34–23:03)**

- Subió el GET /preguntas paginado con búsqueda (HU-10) en la rama feature/HU-10-get-preguntas.
- Continuó el CRUD de preguntas (HU-10, issue 13) en la rama feature/HU-10-crud-preguntas: GET /preguntas/{id}, POST con validación de opciones, PUT con 409 si ya se ha contestado y DELETE con 409 si está en un test o ya se ha contestado.
- Dejó el registro de cada paso en la carpeta de documentación, incluida la explicación sobre conflictos y ramas apiladas.

---

## 16 de diciembre – Miércoles

**Horas totales del equipo: 15,5 h**

**David – 6 h: 5,5 h de commits (10:24–13:53, 17:11–19:24) y 0,5 h de planificación (estimación propia)**

- Implementó en el back el login con JWT (HU-02) en la rama feature/HU-02-login-jwt: servicio de tokens, filtro JWT con errores 401/403, configuración de seguridad sin estado, registro, login, /auth/me y cambio de contraseña, con sus tests.
- Hizo el front de la HU-02 en la rama feature/HU-02-login-jwt: AuthService con la sesión, interceptor JWT, guards (authGuard, roleGuard e invitadoGuard), pantallas de login y registro y cierre de sesión en el menú.
- Documentó la autenticación en el back y en el front, corrigió en el README las aprobaciones que pide una PR y dejó el registro de la HU-02 en la carpeta de documentación.
- Corrigió la búsqueda de preguntas para que no distinga mayúsculas ni tildes en la rama feature/HU-10-get-preguntas, justo antes de su fusión.
- Actualizó la rama feature/HU-04-catalogo-tests del back con los cambios de develop.
- Planificación (0,5 h): reunión de seguimiento con Javier.

**Mario – 4,5 h (10:08–12:37, 17:04–18:36, 20:54–21:24)**

- Fusionó la PR #22 (CRUD de preguntas, HU-10) en la rama feature/HU-10-get-preguntas.
- Hizo el front del banco de preguntas (HU-10, issue 13) en la rama feature/HU-10-crud-preguntas-front: servicio Preguntas, listado con buscador, paginador y borrado, detalle y formulario de crear/editar con sus opciones.
- Añadió en el back la búsqueda de preguntas sin distinguir tildes.
- Quedaron fusionadas en develop las PR #21 de back y front con la HU-10 completa (GET paginado con búsqueda, CRUD de preguntas y su front).
- Hizo el back de la HU-06 (issue 9) en la rama feature/9-realizar-test: iniciar, finalizar y consultar realizaciones con la corrección del test y sus tests.
- Por la noche hizo el front de la HU-06 (issue 9) en la rama feature/HU-06-realizar-test-front: servicio Realizaciones, pantalla de realizar test con temporizador (U4) y pantalla de resultado (U5).

**Raúl – 3 h (17:27–20:24)**

- Implementó en el back el catálogo de tests (HU-04) en la rama feature/HU-04-catalogo-tests: GET /tests con filtros por texto y etiqueta, un USER solo ve los tests publicados y carga de etiquetas sin consultas N+1.
- Hizo el front de la HU-04 en la rama feature/HU-04-catalogo-tests: servicio Tests, catálogo con tarjetas, buscador, filtro por etiqueta y paginador, y detalle del test con el botón Empezar.

**Javier Molina – 2 h (19:22–21:22)**

- Hizo en el back el historial de realizaciones (HU-07) en la rama feature/HU-07-historial-realizaciones: datos de prueba, GET /realizaciones/mias, DELETE /realizaciones/{id} para el dueño o un ADMIN, GET /admin/realizaciones con filtros por usuario y test, y actualizó docs/API.md.
- Por la noche corrigió las consultas de realizaciones del back y empezó el front de la HU-07 con el servicio HistorialRealizaciones, en la rama feature/HU-07-historial-realizaciones.

**Pendiente / bloqueos**

- Sin fusionar todavía en develop: HU-02 (login JWT, back y front), HU-04 (catálogo de tests, back y front), HU-06 (feature/9-realizar-test) y HU-07 (feature/HU-07-historial-realizaciones).

---

## 17 de diciembre – Jueves

**Horas totales del equipo: 18,5 h**

**David – 4,5 h: 4 h de commits (09:35–12:21, 16:11–17:28) y 0,5 h de planificación (estimación propia)**

- Se fusionó en develop su PR de la HU-02 (login con JWT) en back (#23) y front (#22).
- Hizo en el back la HU-03 (Mi perfil) en la rama feature/HU-03-mi-perfil: editar el perfil (PUT /auth/me), darse de baja con borrado lógico (DELETE /auth/me), limpieza de espacios en nombre, apellidos y email, tests y documentación en API.md.
- Hizo el front de la HU-03 en la rama feature/HU-03-mi-perfil: servicio Perfil, pantalla Mi perfil (U9) con datos personales y cambio de contraseña, baja de la cuenta (U10) confirmando con la palabra ELIMINAR y tests de la pantalla.
- Hizo obligatorio el campo apellidos al editar el perfil en back y front, y dejó el registro de la HU-03 en la carpeta de documentación.
- Por la noche se fusionó en develop su PR de la HU-03 (Mi perfil) en back (#28) y front (#26).
- Planificación (0,5 h): daily del equipo y planificación de la base de datos y Docker.

**Mario – 5 h (09:20–13:44, 21:11–22:01)**

- Mejoró el front de la HU-06 (issue 9) en la rama feature/HU-06-realizar-test-front: resultado sobre el número de preguntas del test, modal para confirmar la entrega y aviso para volver a un test a medias.
- Se fusionaron en develop sus PR #24 de la HU-06 en back y front (realizar test con temporizador, corrección y resultado).
- Hizo en el back la HU-12 (issue 15) en la rama feature/15-etiquetas: crear, editar y borrar etiquetas con 409 por nombre repetido o si la etiqueta está en uso.
- Revisó la HU-07 de Javier Molina: actualizó con develop sus ramas de back y front, corrigió el formato de angular.json y app.routes.ts y dejó el registro de la revisión en la carpeta de documentación.
- Por la noche actualizó en docs/API.md la documentación de la baja de cuenta de la HU-03 justo antes de su fusión.
- Hizo el front de la HU-12 (issue 15) en la rama feature/15-etiquetas con las pantallas de etiquetas (A10 y A11), y en el back hizo que el nombre repetido se detecte sin distinguir mayúsculas ni tildes.

**Raúl – 3 h (09:34–10:06, 12:00–14:22)**

- Actualizó con develop la rama feature/HU-02-login-jwt de back y front antes de su fusión.
- Hizo la HU-05 (favoritos) en la rama feature/HU-05-favoritos: en el back GET /favoritos paginado y PUT/DELETE /favoritos/{testId} idempotentes; en el front servicio Favoritos, botón de corazón reutilizable y pantalla Mis favoritos (U11) con opción de quitar.
- Se fusionó en develop su PR de la HU-04 (catálogo de tests) en back (#25) y front (#23).

**Javier Molina – 6 h (00:24–01:12, 08:45–09:52, 11:30–14:18, 19:56–21:23)**

- De madrugada terminó el front de la HU-07 en la rama feature/HU-07-historial-realizaciones: pantalla Mis realizaciones (U6) con borrado y pantalla Realizaciones del admin (A12) con filtros y borrado.
- Corrigió el servicio de historial de realizaciones del back y actualizó la rama de la HU-07 con develop.
- Actualizó con develop las ramas de la HU-06 (back y front) y de la HU-04 antes de sus fusiones.
- Se fusionó en develop su PR de la HU-07 (historial de realizaciones) en back (#26) y front (#25).
- Empezó en el back la HU-08 (estadísticas) en la rama feature/HU-08-estadisticas: datos de prueba, repositorio y servicio de estadísticas (resumen, evolución y por etiqueta), GET /estadisticas/mias y documentación en API.md.
- Por la noche empezó el front de la HU-08 en la rama feature/HU-08-estadisticas: librerías de gráficas (ng2-charts y chart.js), servicio Estadisticas, pantalla Estadísticas con gráficas (U8) y pantalla de inicio con resumen y accesos rápidos (U1).

**Pendiente / bloqueos**

- Sin fusionar todavía en develop: HU-05 (favoritos, back y front), HU-12 (etiquetas, back y front) y HU-08 (estadísticas, back y front).

---

## 18 de diciembre – Viernes

**Horas totales del equipo: 14,5 h**

**David – 7 h: 6 h de commits (08:35–13:35, 15:51–16:56) y 1 h de planificación y revisión (estimación propia)**

- Hizo en el back la HU-13 (panel de administración, issue 16) en la rama feature/16-panel-admin: GET /admin/resumen solo para ADMIN con los datos del diseño A1, sus tests y documentación en API.md; se fusionó en develop con la PR #34.
- Hizo el front de la HU-13 en la rama feature/HU-13-panel-admin: servicio AdminResumen y panel de administración (A1) con tarjetas, accesos, tests más realizados, últimos usuarios y gráfica de realizaciones de los últimos 14 días, con sus tests; se fusionó en develop con la PR #33.
- Corrigió la PR #33 del back de la issue 30 (Docker): la base de datos de producción arranca limpia, solo con el admin, y los datos de demo quedan opcionales; actualizó docker-compose, .env.example y el README.
- Actualizó con develop las ramas feature/HU-11-gestion-tests y feature/30-docker-postgres antes de sus fusiones, y la rama feature/15-etiquetas.
- Por la tarde siguió la HU-12 (etiquetas) en la rama feature/15-etiquetas: edición de etiquetas en un modal con desplegable de colores en el front y búsqueda por nombre sin distinguir mayúsculas en el back.
- Dejó los registros de la HU-13 y de la issue 30 en la carpeta de documentación.
- Planificación y revisión (1 h): prompts de la HU-13, revisión de la rúbrica y diseño del banco de preguntas.

**Mario – 3,5 h (07:54–09:43, 11:59–13:36)**

- Revisó la PR de la HU-08 del back de Javier Molina y actualizó su rama con develop.
- Hizo la issue 30 (Docker y PostgreSQL) en la rama feature/30-docker-postgres: Dockerfile del back, docker-compose con PostgreSQL y .env.example, carga inicial de datos en producción, README para arrancar con Docker y Dockerfile del front con nginx y la apiUrl de producción a /api.
- Dejó el registro de la prueba completa de la issue 30 en la carpeta de documentación.
- Actualizó con develop la rama feature/HU-05-favoritos del front antes de su fusión.
- Se fusionó en develop la issue 30 con las PR #33 (back) y #32 (front).

**Raúl – 2 h (07:52–08:53, 11:26–12:31)**

- Terminó la HU-05 (favoritos) en la rama feature/HU-05-favoritos: campo favorito en las respuestas de tests y corazón de favorito en el catálogo (U2) y el detalle (U3); se fusionó en develop con la PR #29 del front.
- Hizo la HU-11 (gestión de tests) en la rama feature/HU-11-gestion-tests: en el back POST y PUT /tests con validaciones, DELETE /tests/{id} con 409 si ya se ha realizado, búsqueda sin distinguir tildes y filtro de estado en GET /tests; en el front listado de tests del admin (A2) ajustado al Figma, detalle (A3), formulario con etiquetas, selector de preguntas y puntuación (A4) y diálogo de borrado (A5).
- Se fusionó en develop la HU-11 con las PR #32 (back) y #30 (front).

**Javier Molina – 2 h (08:08–08:41, 13:17–14:11, 21:41–22:11)**

- Amplió en el back la HU-08 (estadísticas) en la rama feature/HU-08-estadisticas: datos de U1 y U8 en la respuesta, servicio con ventana por días o por últimas realizaciones, filtro por etiqueta, tests a reforzar y pendientes, y GET /estadisticas/mias con esos parámetros.
- Empezó en el back la HU-09 (gestión de usuarios) en la rama feature/HU-09-gestion-usuarios: GET /usuarios paginado con búsqueda y por id, POST y PUT con contraseña cifrada y 409 por duplicados, y DELETE sin poder borrarse a uno mismo, con documentación en API.md.
- Por la noche hizo el front de la HU-09 en la rama feature/HU-09-gestion-usuarios: listado de usuarios (A14), detalle (A15), formulario (A16) y diálogo de borrado (A17).

**Pendiente / bloqueos**

- Sin fusionar todavía en develop: HU-12 (etiquetas, back y front), HU-08 (estadísticas, back y front) y HU-09 (gestión de usuarios, back y front).

---

## 19 de diciembre – Sábado

**Horas totales del equipo: 2 h**

**David – 1,5 h (10:19–11:37)**

- Actualizó con develop la rama feature/HU-09-gestion-usuarios del back.
- Hizo obligatorio el campo apellidos en el registro y en el alta y edición de usuarios, en back y front, en la rama feature/HU-09-gestion-usuarios.
- Rehízo en el front el detalle de usuario (A15) como en el Figma, con cifras y realizaciones, en la rama feature/HU-09-gestion-usuarios.

**Mario – 0,5 h (13:27–13:58)**

- Se fusionó en develop su HU-12 (gestión de etiquetas, issue 15) con las PR #27 (back) y #28 (front).

**Pendiente / bloqueos**

- Sin fusionar todavía en develop: HU-08 (estadísticas, back y front) y HU-09 (gestión de usuarios, back y front).
- Se creó en el front la rama refactor/ajuste-pantallas-figma, por ahora sin cambios respecto a develop.

---

## 20 de diciembre – Domingo

**Horas totales del equipo: 0,5 h**

**Mario – 0,5 h (22:13–22:43)**

- Hizo en el back la mejora del filtro por tamaño (issue 35) en la rama feature/35-filtro-tamano: parámetro tamano (CORTO, MEDIO, LARGO) en GET /tests, enum Tamano, una condición más en la consulta del catálogo, dos tests más largos en la carga inicial y docs/API.md.
- Hizo el front de la mejora (issue 34) en la rama feature/34-filtro-tamano: desplegable de tamaño en el catálogo (U2) que vuelve a la primera página al filtrar.
- Revisó las PR de la HU-09 de Javier Molina (back #36 y front #35) y dejó el registro de la mejora en la carpeta de documentación.

**Pendiente / bloqueos**

- Sin fusionar todavía en develop: HU-08 (estadísticas), HU-09 (gestión de usuarios) y el filtro por tamaño (issues 35 y 34).

---

## 21 de diciembre – Lunes

**Horas totales del equipo: 12 h**

**David – 6 h: 5 h de commits (12:09–12:39, 14:53–19:23) y 1 h de planificación y revisión (estimación propia)**

- Actualizó con develop las ramas del filtro por tamaño (feature/34-filtro-tamano y feature/35-filtro-tamano) antes de su fusión.
- Ajustó al Figma las pantallas de USER en la rama refactor/ajuste-pantallas-figma (Mis favoritos, Mis realizaciones, Realizar test y Resultado).
- Se fusionaron en develop sus PR #40 (U5 Resultado), #39 (U4 Realizar test) y #41 (A10 Etiquetas), que acercan esas pantallas al Figma.
- Preparó el lanzamiento de la v1.0: revisó develop, probó los entornos de desarrollo y de producción con Docker, rehízo los README de back y front explicando los dos entornos (PR #40 back y #42 front) y dejó el registro en la carpeta de documentación.
- Publicó la v1.0: llevó develop a main en el back (PR #41) y creó la etiqueta v1.0 en los dos repos.
- Por la tarde empezó la búsqueda avanzada del banco de preguntas: en el back (issue 37, rama feature/37-busqueda-avanzada-preguntas) filtros de preguntas por estado, tipo y tema, y en el front (issue 36, rama feature/36-busqueda-avanzada-preguntas) el nuevo banco de preguntas con los resultados resaltados.
- Planificación y revisión (1 h): planificación de la búsqueda avanzada y revisión de la HU-09.

**Mario – 3 h (10:01–12:41, 22:39–23:10)**

- Cerró la revisión de la HU-09 en la rama feature/HU-09-gestion-usuarios: el username ya no se puede cambiar al editar un usuario (en el back con tests y docs/API.md, y con el campo deshabilitado en el formulario del front), actualizó la rama con develop y dejó el registro en la carpeta de documentación.
- Actualizó con develop la rama feature/HU-08-estadisticas de back y front antes de su fusión.
- Se fusionó en develop el filtro por tamaño del catálogo con las PR #38 (back, issue 35) y #37 (front, issue 34).
- Por la noche hizo en el front la mejora de continuar un test a medias con el tiempo en pausa (issue 45) en la rama feature/45-continuar-test, y dejó su registro en la carpeta de documentación del back en la rama docs/45-continuar-test.

**Raúl – 2 h (08:28–09:05, 11:15–12:27)**

- Retomó la HU-08 (estadísticas) en la rama feature/HU-08-estadisticas: trajo develop resolviendo conflictos, corrigió el cálculo de tests pendientes, documentó en docs/API.md los nuevos parámetros y campos, y actualizó en el front la interfaz EstadisticasResponse.
- Dejó las pantallas U1 (Inicio) y U8 (Estadísticas) iguales al Figma, con filtros de periodo y etiqueta en U8.
- Se fusionó en develop la HU-08 con las PR #39 (back) y #38 (front).

**Javier Molina – 1 h (10:25–10:56, 16:58–17:28)**

- Se fusionó en develop su HU-09 (gestión de usuarios) con las PR #36 (back) y #35 (front).
- Fusionó en main la PR #43 del front (develop a main) para la v1.0.

**Pendiente / bloqueos**

- Sin fusionar: la búsqueda avanzada del banco de preguntas (issues 37 y 36), que queda fuera de la v1.0.
- Los ajustes al Figma de Mis favoritos y Mis realizaciones siguen solo en la rama refactor/ajuste-pantallas-figma.
- Al preparar el lanzamiento seguían abiertas en el back las issues 8 (favoritos) y 35 (filtro por tamaño), ya hechas.

---

## 22 de diciembre – Martes

**Horas totales del equipo: 5,5 h**

**David – 4,5 h: 2,5 h de commits (08:34–09:06, 12:18–12:52, 16:23–17:39) y 2 h de planificación y revisión (estimación propia)**

- Se fusionó en develop su búsqueda avanzada del banco de preguntas con las PR #42 (back, issue 37) y #44 (front, issue 36).
- Revisó la PR #46 del front de Mario (continuar un test a medias) y actualizó con develop las ramas docs/45-continuar-test (back) y feature/45-continuar-test (front) antes de su fusión.
- Por la tarde actualizó con develop las ramas feature/45-borrar-etiqueta-en-uso (back) y feature/49-borrar-etiqueta-en-uso (front) antes de su fusión.
- En la rama refactor/51-iconos-botones cambió el logo de texto por una imagen en las cabeceras principal y de acceso, ajustó su tamaño y posición y sustituyó el favicon; entró en develop con la PR #53.
- Por la noche subió el informe de análisis de mercado, el acta de reuniones y sus conversaciones con la IA.
- Planificación y revisión (2 h): repaso de su código, revisión del proyecto contra las rúbricas, informe y acta.

**Mario – 1 h (12:14–13:04)**

- Repartió las correcciones tras la v1.0 en issues: en el front la 48 (test a medias de otro usuario), la 49 (aviso al borrar una etiqueta), la 50 (modales) y la 51 (iconos), y en el back la 45 (borrar una etiqueta en uso).
- Se fusionó en develop su mejora de continuar un test a medias con el tiempo en pausa (issue 45 del front) con la PR #46, y su registro en la carpeta de documentación con la PR #43 del back.
- Hizo en el back la issue 45 en la rama feature/45-borrar-etiqueta-en-uso: la etiqueta se quita de sus tests y preguntas antes de borrarse en vez de responder 409; se fusionó con la PR #46.
- Corrigió en el front la issue 48 en la rama fix/48-test-en-curso-por-usuario: el test a medias guarda su usuario y solo lo ve su dueño; se fusionó con la PR #54.
- Hizo en el front la issue 49 (el modal de borrar una etiqueta avisa de que se quitará de sus tests y preguntas, PR #52) y la issue 51 (iconos en los botones de las pantallas que no tenían, rama refactor/51-iconos-botones, PR #53).

**Pendiente / bloqueos**

- La issue 50 (modales al cerrar sesión, al continuar un test y al guardar y salir) figura en el registro de Mario como hecha, pero todavía no está subida a ningún repo.

---

## 23 de diciembre – Miércoles

**Horas sin contabilizar**

**David**

- De madrugada externalizó los mensajes de error del back a messages.properties (issue 49), con sus tests; se fusionó en develop con la PR #50.
- Se fusionó en develop la documentación de la entrega de Optativa con la PR #48 del back.
