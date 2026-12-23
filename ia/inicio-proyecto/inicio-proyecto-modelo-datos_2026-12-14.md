# Inicio del proyecto, modelo de datos y reparto de issues

- **Alumno:** David Díaz
- **Asistente:** Claude
- **Fechas de la conversación:** 14/12/2026 y 15/12/2026
- **Extracto preparado el:** 23/12/2026

Selección de las partes de la conversación en las que se plantea el proyecto, se trabaja el modelo de datos y se reparten las issues. Los mensajes del alumno están tal como se escribieron. Se han omitido los avisos de progreso y las partes que tratan de otros temas.

**Mensajes por voz y por escrito:** el alumno dictó algunos mensajes por micrófono y escribió otros con el teclado. Los dictados son más largos y conservan las muletillas, las repeticiones y algún error de la transcripción. En cada mensaje suyo se indica cuál es: 🎤 dictado por voz o ⌨️ escrito. La indicación se ha añadido al preparar este extracto.

## Nota sobre el modelo de datos

El primer modelo de datos se trabajó con otra IA, desde una cuenta a la que el alumno ya no tiene acceso, así que esa conversación no se puede exportar. No forma parte de la conversación con Claude que aparece abajo. El anexo final, redactado después, resume el modelo con el que se empezó a desarrollar en el proyecto.

## 1. Planteamiento del proyecto y pantallas

### 14/12/2026 12:09 · davi · ⌨️ escrito

> Tomando el rol de un experto en diseñador de UI.
> Para esta semana en clase nos han mandado a desarrollar un proyecto grupal entre 4 personas, en este momento estamos definiendo las pantallas para luego dar paso a hacer el modelo de datos a partir del prototipo.
> El guion del proyecto lo tienes adjuntado como contexto, de todas forma se te adjuntara también en este msj.
> Ten en cuenta que la aplicacion tiene que tener los cruds de todas las entidades y además tiene que tener roles de usuario, que serán admin y usuario por ahora.
>
> Te adjunto el enlace del proyecto en figma: https://www.figma.com/design/XH6v15L7CYZ5gbmsnN9ycG/opify?node-id=0-1
> Para que crees las pantallas en el

*Adjunto: Guion del proyecto v1.0.pdf*

### 14/12/2026 12:09 · Claude

Primero leo el guion para sacar las entidades y luego reviso el archivo de Figma antes de crear las pantallas.

### 14/12/2026 12:28 · Claude

Ya tienes el prototipo completo en vuestro Figma: 29 pantallas con la paleta verde del manual, más una sección final con las entidades y los campos que salen de las pantallas, para que la uséis como borrador del modelo de datos.

**Qué hay en cada sección**
- **00 · Componentes:** botón, campo de formulario, etiqueta, opción de respuesta, paginación, menú lateral (uno por rol) y modal de borrado.
- **01 · Acceso:** login y registro. El registro muestra un error de validación, como lo haréis con Reactive Forms.
- **02 · USUARIO (U1–U10):** inicio, catálogo, detalle del test, realizar test, resultado corregido, historial, estadísticas con gráficas y perfil con cambio de contraseña.
- **03 · ADMIN (A1–A17):** panel y CRUD completo de Test, Pregunta (con sus respuestas), Etiqueta, Usuario y Realización. Cada CRUD tiene listado, detalle, formulario y borrado con confirmación.

**Decisiones que he tomado yo (cambiadlas si en clase decidís otra cosa)**
1. **Web de escritorio, no móvil.** El guion pide Angular y deja el cliente móvil para más adelante.
2. **Reparto de roles.** El ADMIN gestiona el contenido y los usuarios. El USER hace tests y gestiona sus propias realizaciones. Así cada AuthGuard protege un menú distinto.
3. **La puntuación no es un campo de la Pregunta.** Va en una tabla intermedia `TestPregunta`, porque el guion dice "puntuación dentro de un test": la misma pregunta puede valer 1 punto en un test y 0,5 en otro (lo veis en A7).
4. **Una Realización no se edita.** Es el registro de un examen ya hecho, así que su CRUD es crear (hacer el test), consultar y borrar.

Un consejo de senior: antes de dibujar el diagrama, coged cada formulario (A4, A8, A16) y preguntaos de cada campo si es un dato propio o una relación con otra entidad. Así os saldrán solas las tablas y las cardinalidades.

### 14/12/2026 16:44 · davi · ⌨️ escrito

> has pasado por alto lo que dijimos de que queremos que el usuario pueda marcar test como favoritos

### 14/12/2026 16:44 · Claude

Ese requisito no me llegó en este hilo, pero lo añado ahora: botón de favorito, menú «Favoritos» y su pantalla.

### 14/12/2026 16:45 · Claude

Tienes razón, se me pasó. Ya están los favoritos en el Figma.

**Qué he añadido**
- **Componente nuevo «Botón favorito»** con dos estados: activo (corazón rojo relleno) e inactivo (corazón en gris).
- **Menú del USUARIO:** nueva opción «Favoritos». La he puesto en el componente del menú, así que aparece en todas las pantallas de usuario.
- **U2 · Catálogo:** cada tarjeta lleva el corazón y hay un filtro rápido «Solo favoritos».
- **U3 · Detalle de test:** botón «En favoritos» en la cabecera.
- **U11 · Mis favoritos (pantalla nueva):** el listado de tests guardados, con la fecha en que se añadieron y un botón «Empezar».
- **Sección 04:** nueva tarjeta de la entidad **Favorito** (usuario, test, fechaAñadido).

**Dos decisiones para que las comentéis en el grupo**
1. **Quitar un favorito no pide confirmación.** Se puede volver a marcar con un clic, y el modal de confirmación es para lo que no tiene vuelta atrás, como borrar una realización.
2. **El modelo de datos.** Un favorito no es más que una relación N:M entre Usuario y Test. Si os basta con saber si un test es favorito, os vale un `@ManyToMany` directo. Si queréis guardar la fecha para ordenar por "añadido recientemente" (como en U11), necesitáis una entidad intermedia propia, igual que hicimos con `TestPregunta`. Pensad qué os interesa más antes de decidirlo.

## 2. Creación de los repositorios con el modelo de datos

### 14/12/2026 16:51 · davi · 🎤 dictado por voz

> Vale, antes de seguir, mm, vamos a crear el repo, o sea, vamos a hacer un multirepo. Tendremos tendremos el de backend y el de frontend. Entonces, a ver, creo que lo mínimo sería dejar ya el repo creado del backend con todos los modelos y todas las relaciones ya hechas y que arranque y que funcione bien. Y en el frontend, creo que también lo mínimo es dejar hecho ya todas las interfaces que vamos a recibir desde la API. ¿Tú ves esto correcto?

### 14/12/2026 16:52 · Claude

Sí, el planteamiento es bueno: primero el esqueleto común y luego cada uno se reparte las pantallas. Os propongo tres ajustes de senior:

1. **Antes de nada, cerrad el contrato de la API.** Las interfaces del front no deberían copiar las entidades, sino los **DTOs** que devuelva cada endpoint. Una entidad `Usuario` tiene la contraseña y un `UsuarioResponse` no. Haced una lista rápida de endpoints con lo que envían y reciben, y de ahí salen tanto los DTOs del back como las interfaces del front.
2. **Backend mínimo:** entidades y relaciones (con `TestPregunta` y `Favorito` como entidades intermedias), repositorios, un `data.sql` o un `DataSeed` con datos de prueba y la seguridad básica con los roles USER/ADMIN. Que arranque y que devuelva algo en un par de endpoints es la prueba de que las relaciones están bien.
3. **Frontend mínimo:** el proyecto Angular creado, las interfaces, el `environment` con la URL de la API, las rutas vacías por rol y los guards aunque de momento dejen pasar a todos. Así cada uno puede trabajar en su pantalla sin pisar a los demás.

Y en los dos repos: `.gitignore`, un README que diga cómo arrancarlo y una rama `develop` protegida desde el primer día.

¿Quieres que os monte yo los dos repos con esa base, o preferís hacerlo vosotros y os guío paso a paso?

## 3. Preguntas sobre las relaciones del modelo

### 14/12/2026 17:33 · davi · ⌨️ escrito

> En la relacion entre etiqueta y Test no es necesario una tabla intermedia porque no añadimos ningun atributo en esa relación verdad?

### 14/12/2026 17:34 · Claude

Casi. La idea es correcta, pero hay que separar dos cosas que se suelen confundir: **tabla intermedia** y **entidad intermedia**.

**Tabla intermedia: sí la hay, siempre.**
En una base de datos relacional, una relación N:M no se puede guardar de otra forma. Un test no puede tener una columna con "varias etiquetas", ni una etiqueta una columna con "varios tests". Por eso existe la tabla `test_etiqueta (test_id, etiqueta_id)`. La crea Hibernate automáticamente a partir del `@ManyToMany` + `@JoinTable` de `Test.java`. Mírala en la consola H2 y la verás.

**Entidad intermedia: esa es la que no hace falta.**
Como la relación no tiene atributos propios, no necesitas una clase Java para esa tabla. Basta con `@ManyToMany`, y en tu código trabajas con `test.getEtiquetas()` como si fuera una colección normal, sin ver nunca la tabla.

**Compáralo con las otras dos N:M del modelo:**
- `Test` ↔ `Pregunta` necesita `puntuacion` y `orden`. Una tabla oculta de `@ManyToMany` solo tiene las dos claves ajenas y no puede guardar nada más. Por eso hay una entidad `TestPregunta`, y la N:M se descompone en dos relaciones 1:N.
- `Usuario` ↔ `Test` (favoritos) necesita `fechaAnadido`, así que también tiene su entidad, `Favorito`.

**La regla:** N:M sin atributos → `@ManyToMany` (con tabla, sin entidad). N:M con atributos → entidad intermedia con dos `@ManyToOne`.

**Un matiz de senior:** muchos equipos usan la entidad intermedia aunque al principio no haya atributos. Si mañana os piden "fecha en la que se etiquetó el test", pasar de `@ManyToMany` a entidad intermedia supone refactorizar el modelo, los DTOs y las consultas. Para Etiqueta lo veo poco probable, así que `@ManyToMany` está bien. Pero es una buena respuesta si el profesor os pregunta "¿y por qué aquí no hicisteis entidad?".

### 14/12/2026 17:36 · davi · ⌨️ escrito

> *(Citando "respuestas 1:N." de la respuesta anterior)*
>
> Una pregunta puede tener varías respuestas?

### 14/12/2026 17:36 · Claude

Sí. Lo que confunde es el nombre: en el modelo, `Respuesta` significa **opción** (la A, la B, la C, la D), no "lo que contesta el usuario".

Una pregunta tipo test tiene varias opciones, y por eso es 1:N:

```
Pregunta: ¿En qué año se aprobó la Constitución?
 ├─ Respuesta 1: 1976   (correcta = false)
 ├─ Respuesta 2: 1977   (correcta = false)
 ├─ Respuesta 3: 1978   (correcta = true)
 └─ Respuesta 4: 1981   (correcta = false)
```

El guion dice que "una o más respuestas podrán ser correctas", y por eso cada opción lleva su propio boolean `correcta` en vez de tener un solo campo "respuesta correcta" en Pregunta. Si hay más de una correcta, `isMultiple()` devuelve true y en el front se pintan checkboxes en vez de radios.

Lo que contesta el usuario es otra entidad, **`RespuestaUsuario`**. Por cada pregunta de una realización guarda qué opciones marcó (`respuestasMarcadas`, N:M con Respuesta), si acertó y los puntos.

Si os lía el nombre, es buen momento para renombrar `Respuesta` a `Opcion` (y `RespuestaUsuario` a `RespuestaMarcada` o similar). En el front ya lo llamé `OpcionResponse` en la parte del usuario. Es un refactor pequeño ahora y uno grande dentro de una semana, cuando haya pantallas usándolo. ¿Lo hacéis vosotros como primera issue? Te sirve para practicar el flujo issue → rama → PR con 2 aprobaciones.

## 4. Revisión del modelo y cambio de nombre de Respuesta a Opcion

### 14/12/2026 17:57 · davi · 🎤 dictado por voz

> Vale, acabo de revisar el baclend. Ahora voy a revisar el frontend. Creo que está bien. Quizás te has excedido un poco. Bueno, no cambies nada todavía. Cuando te diga lo cambies, pero te voy a decir algunas cosas, algunos apuntes. Creo que está bien. Quizás te has excedido un poco al haber hecho ya las excepciones, al haber hecho ya la seguridad, sobre todo la seguridad, porque entiendo que excepciones, pues hay 1, 2, 3, 4 excepciones, pero vamos a necesitar más seguramente. Has hecho la seguridad al completo y estoy cuestionándome si borrarla, porque esto es una cosa que entra dentro de la rúbrica. El nombre respuesta que has utilizado para la pregunta, o sea, para una entidad no es muy correcto y yo lo cambiaría a una opción porque lo que hace es liar un poco al programador y creo que no hay ningún problema más.

### 14/12/2026 17:57 · Claude

Apuntado: no toco nada hasta que me digas. Te doy mi opinión sobre los dos puntos para que lo decidas con calma.

**Renombrar `Respuesta` a `Opcion`:** de acuerdo. Cuando me digas, lo hago en todo el back: entidad, repositorio, DTOs (`RespuestaResponse` → `OpcionResponse`, etc.), la tabla y `docs/API.md`. También en las interfaces del front, para que el contrato siga igual en los dos lados.

**La seguridad:** creo que tu duda es razonable, y te diría que la quites. El motivo es la propia metodología del guion: "si me toca el registro, tengo que hacer el formulario, el endpoint, la validación, el servicio…". Login + registro + JWT es una funcionalidad vertical de manual. Si ya viene hecha, nadie del grupo la habrá implementado. Y si el profesor pregunta por el filtro JWT, quien responda estará explicando código que no ha escrito.

Si la quitamos, ojo con dos cosas:
- **No basta con borrar las clases.** Mientras la dependencia `spring-boot-starter-security` esté en el pom, Spring protege todo con un login básico y una contraseña que genera en el log. Hay dos opciones. La primera es quitar la dependencia hasta que se haga la issue. La segunda es dejar un `SecurityConfig` mínimo con todo en `permitAll`, para que el que la implemente parta de ahí. Yo haría la segunda, igual que dejé los guards del front pasando todo.
- **`TestController` usa `@AuthenticationPrincipal Usuario`** para saber si filtrar los tests publicados. Sin seguridad llegaría `null`, así que habría que simplificarlo a "devolver todos" de momento.

Yo **quitaría**: `JwtService`, `JwtAuthenticationFilter`, `AuthService`, `AuthController`, los handlers 401/403 y el `implements UserDetails` de Usuario. **Dejaría**: la dependencia, el `SecurityConfig` en `permitAll` con un TODO, el campo `rol` y los DTOs de auth, que son contrato y ya los usa el front. Así la issue "Registro + login + JWT" queda limpia para un compañero, de punta a punta con el interceptor y los guards del front.

**Las excepciones:** las dejaría. El `GlobalExceptionHandler` con Problem Details es infraestructura común que usarán todas las issues, y si cada uno lo monta a su manera acabáis con cuatro formatos de error. Tienes razón en que harán falta más excepciones. La idea es que cada uno añada la suya en su issue siguiendo el mismo patrón.

Cuando acabes de revisar el front, dime qué hago con cada punto y lo aplico todo en una rama con su PR, para que la revisen dos personas.

## 5. Historias de usuario y reparto de las issues

### 14/12/2026 18:21 · davi · ⌨️ escrito

> Toma el rol de un teachleader.
> Necesitamos crear las HU de usuarios para el trabajo, la idea es trabajar de forma vertical como viene explicado en el documento, de forma que todos toquemos backend y frontend.
> Usaremos un panel kanban que apuntara a los dos repos, de esta forma llevaremos un control de lo que realizamos
> Necesito que crees las tareas, en el cuerpo de cada tarea debe haber una checklist con las diferentes funciones a cumplir para terminar esa tarea (Tarjeta).
> En el grupo somos 4 la tareas deben de ser divididas de forma equitativa y MUY IMPORTANTE debes de intentar sobre todo que las tareas de un compañero impidan que otro pueda avanzar en sus tareas, entiendo que habra casos en los que es imposbile, pero si puedes evitarlo mejor.
> Puedes usar de ejemplo como se hizo para el proyecto del kilo.
>
> Los nombre de usuarios en git son para asignar tareas:
> perezacmar25-cpu
> raul2703
> davidiazstoica05-ux (Yo)
> y el del otro compañero llamado Javi que aún no tengo su username pero puedo asignarselas yo a el a mano sin problema
>
> Antes de crear las HU en git escribelas aqui, cuando te de el visto bueno lo pasas a git

### 14/12/2026 18:22 · Claude

Primero reviso el guion, el contrato de la API y las pantallas para trocear las HU en verticales con pocas dependencias.

### 14/12/2026 18:25 · Claude

Aquí tienes el borrador de las HU para que lo revises. Todavía no he creado nada en GitHub. Son 13 HU verticales (back + front) y una de cierre, repartidas en unos 16–18 puntos por persona. No tengo "el proyecto del kilo", así que he usado un formato estándar (historia + checklist Back/Front). Si quieres ese mismo formato, súbelo y lo adapto.

#### Reglas para no bloquearnos
1. **Seguridad abierta hasta HU-02.** `SecurityConfig` sigue en `permitAll` y solo lo toca davi. Cada uno pone desde el primer día `@PreAuthorize` con su rol en sus endpoints. No hacen nada hasta que HU-02 active la seguridad por método, y ese día empiezan a funcionar sin tocar nada.
2. **Usuario actual provisional.** HU-01 crea un servicio `UsuarioActual` que de momento devuelve el usuario `user` del DataSeed. Todo lo que sea "mío" (perfil, favoritos, realizaciones, estadísticas) lo usa. Cuando llegue el JWT solo cambia esa clase.
3. **Front sin login.** Los guards y el interceptor dejan pasar todo, así que se puede entrar en `/app/...` y `/admin/...` directamente.
4. **Datos.** El DataSeed ya trae 3 usuarios, tests, 1 realización y 2 favoritos. Quien necesite más los añade al final en un bloque con su nombre.
5. **Cada uno es dueño de sus ficheros**: un service/controller por HU. Por ejemplo, el historial de realizaciones va separado del de realizar test.
6. **API.md manda.** Si cambias un DTO, cambias back + interface + API.md en el mismo PR y avisas.

#### Dependencias que no se pueden quitar
- **HU-01 (layout y componentes comunes)** la necesitan todos. Va el 14–15/12 y, mientras tanto, se maqueta sin layout.
- **HU-02 (JWT)** la necesitan todos al final. Se cubre con las reglas 1–3 y debe estar mergeada antes del 18/12.
- **HU-06 → HU-07/HU-08**: Javi trabaja con las realizaciones del DataSeed.
- **HU-11 necesita `GET /preguntas` de HU-10**: ese endpoint es el primer PR de perezacmar25-cpu. Mientras, raul hace el listado, el detalle y el borrado.

#### Reparto
| Persona | HU (en este orden) | Puntos |
|---|---|---|
| davidiazstoica05-ux | 01, 02, 03, 13 | 17 |
| perezacmar25-cpu | 10, 06, 12 | 18 |
| raul2703 | 04, 11, 05 | 16 |
| Javi | 07, 08, 09 | 18 |

Calendario: integración el 21/12, pruebas el 22/12 y tag v1.0 el 22 por la tarde. WIP máximo de 2 por persona.

#### Historias
**HU-01 · Preparar la base común** (davi, S)
Back: `UsuarioActual` provisional · comprobar perfiles dev/prod
Front: layouts USER y ADMIN con menú · paginador · diálogo de confirmación · avisos de error Problem Details
Repo: proteger develop/main con 2 aprobaciones · plantilla de PR · carpetas `ia/<nombre>`

**HU-02 · Registrarse e iniciar sesión con JWT** (davi, L)
Back: servicio JWT + filtro · SecurityConfig stateless + seguridad por método · UserDetailsService · `POST /auth/register` (409 si hay duplicados) · `POST /auth/login` · 401/403 como Problem Details · `UsuarioActual` real
Front: AuthService · Login y Registro con Reactive Forms · completar guards e interceptor (un 401 cierra sesión) · redirección por rol y botón Salir

**HU-03 · Gestionar mi perfil, contraseña y baja** (davi, M)
Back: `GET/PUT /auth/me` · `PUT /auth/password` · `DELETE /auth/me` (baja lógica)
Front: U9 con formulario de datos y de contraseña · U10 diálogo de baja

**HU-04 · Buscar tests en el catálogo** (raul, M)
Back: `GET /tests?q=&etiqueta=` paginado · el USER solo ve los publicados · grafo de entidad para etiquetas
Front: TestService · U2 con buscador, filtro y paginador · U3 detalle con "Empezar"

**HU-05 · Marcar tests como favoritos** (raul, S)
Back: `GET /favoritos` · `PUT/DELETE /favoritos/{testId}` · campo `favorito` en TestResumenResponse
Front: botón corazón reutilizable en U2/U3 · U11 Mis favoritos

**HU-06 · Realizar un test y ver el resultado** (perez, L)
Back: `POST /tests/{id}/realizaciones` sin revelar las correctas · `POST /realizaciones/{id}/finalizar` con la corrección de API.md (409 si ya está finalizada) · `GET /realizaciones/{id}` · tests unitarios de la corrección
Front: RealizacionService · U4 con navegación, temporizador y confirmación · U5 nota y corrección por pregunta

**HU-07 · Consultar y borrar el historial de realizaciones** (Javi, M)
Back (controller propio): `GET /realizaciones/mias` · `DELETE /realizaciones/{id}` · `GET /admin/realizaciones` con filtros
Front: U6 + U7 · A12 + A13

**HU-08 · Ver mis estadísticas y el inicio** (Javi, L)
Back: `GET /estadisticas/mias?ultimas=10|20|50` · más realizaciones en el DataSeed
Front: librería de gráficos · U1 con tarjeta de aciertos/fallos y filtro 10/20/50 · U8 con gráficas de línea, barras y donut

**HU-09 · Gestionar usuarios (admin)** (Javi, M)
Back: CRUD de `/usuarios` paginado (contraseña cifrada, 409 si hay duplicados, no puede borrarse a sí mismo)
Front: A14 a A17

**HU-10 · Gestionar el banco de preguntas** (perez, L)
Back: **primer PR `GET /preguntas`** · `GET {id}` · POST/PUT con opciones (mínimo 2 y al menos 1 correcta) · DELETE con 409 si está en un test
Front: PreguntaService · A6, A7 · A8 con FormArray de opciones · A9

**HU-11 · Gestionar tests (admin)** (raul, L)
Back: POST/PUT `/tests` con preguntas, puntuación y etiquetas · DELETE (decidir 409 o cascada)
Front: A2, A3 · A4 con selector de preguntas y puntuaciones · A5

**HU-12 · Gestionar etiquetas** (perez, S)
Back: POST/PUT/DELETE `/etiquetas` (409 si el nombre está repetido) · Front: A10 con nombre y color · A11

**HU-13 · Ver el panel de administración** (davi, S)
Revisar `GET /admin/resumen` · A1 con tarjetas y accesos

**HU-14 · Entregar la v1.0** (todos, coordina davi)
Exportaciones de IA en `ia/<nombre>` · README · prueba con los dos roles el 22/12 · merge a main y tag `v1.0` en los dos repos

En el fichero adjunto están los checklists completos, tal cual irán en las issues.

**Antes de pasarlo a GitHub, dime una cosa:** como el trabajo es multirepo, te propongo crear **una issue por HU en cada repo** (por ejemplo "HU-06 · Realizar test [back]" y "[front]"), cada una con su checklist, enlazadas entre sí y las dos en el kanban. Así se respeta "issue → rama → PR" en cada repo. La otra opción es una sola tarjeta por HU en el repo del back. Cuando me des el visto bueno (y me digas cuál de las dos prefieres), lo creo todo.

*Adjunto: historias-usuario-v1.0.md*

### 14/12/2026 18:36 · davi · ⌨️ escrito

> necesito el visto bueno de mis compañeros y te digo. De mientras ¿Puedes hacerme una estimación del tiempo que tomara, con ayuda de la IA (No haciendolo todo sino como apoyo) de cada HU?

### 14/12/2026 18:36 · Claude

Os sale una carga de unas **26–29 horas por persona**, más unas 4 h de revisar PRs y 2–3 h de integración al final. Hasta el 22/12 tenéis 7 días lectivos: a unas 4–5 h al día es justo pero cabe. No hay margen para empezar tarde, así que HU-01 y el `GET /preguntas` deberían estar mañana.

He supuesto que la IA os ayuda con el código repetitivo (DTOs, formularios, CSS, consultas) y a explicaros errores, pero que cada uno escribe y entiende la lógica.

| HU | Back | Front | Total |
|---|---|---|---|
| **davi** | | | **28 h** |
| HU-01 Base común | 1 h | 4 h | 6 h (+1 h repo) |
| HU-02 Login + JWT | 6 h | 6 h | 12 h |
| HU-03 Perfil y baja | 3 h | 4 h | 7 h |
| HU-13 Panel admin | 1 h | 2 h | 3 h |
| **perezacmar25-cpu** | | | **29 h** |
| HU-10 Preguntas | 4 h | 7 h | 11 h |
| HU-06 Realizar test | 6 h | 7 h | 13 h |
| HU-12 Etiquetas | 2 h | 3 h | 5 h |
| **raul2703** | | | **26 h** |
| HU-04 Catálogo | 3 h | 5 h | 8 h |
| HU-11 Tests admin | 5 h | 7 h | 12 h |
| HU-05 Favoritos | 3 h | 3 h | 6 h |
| **Javi** | | | **28 h** |
| HU-07 Historial | 3 h | 4 h | 7 h |
| HU-08 Estadísticas | 5 h | 7 h | 12 h |
| HU-09 Usuarios | 4 h | 5 h | 9 h |
| **HU-14 Entrega** | | | 2–3 h cada uno |

**Dónde ayuda la IA y dónde no:**
- **Ahorra más tiempo** en los CRUD de admin (HU-09, HU-12), en maquetar desde el Figma y en los DTOs y validaciones. Ahí podéis ir un 40–50 % más rápido.
- **Ahorra menos** en la configuración del JWT (HU-02), la corrección con penalización (HU-06) y las consultas agregadas de estadísticas (HU-08). Lo que más tiempo se lleva ahí es depurar (CORS, 401/403, cálculos que no cuadran) y entender lo que hacéis, porque el profesor os puede preguntar por cualquier bloque. Por eso esas tres HU son las de más horas.

**Riesgos:** HU-02 es la crítica. Si el 17/12 no está mergeada, se retrasa la integración de todos. Si vais con retraso, estas son las cosas que se pueden recortar sin incumplir el guion: el temporizador de U4, los filtros de A12 y el campo `favorito` dentro de la tarjeta (bastaría con usar el listado de U11).

Cuando tengas el visto bueno del equipo, me dices y lo paso a GitHub.

### 15/12/2026 09:42 · davi · ⌨️ escrito

> molinahejav26-ops es el nombre de git de javi.
> Añade las issues acordadas a cada una con su checklist ¿Puedes añadirla tambien al kanban? Aunque aun no esta creado

### 15/12/2026 09:42 · Claude

Voy primero a comprobar los permisos en los dos repos y luego creo las issues.

### 15/12/2026 09:44 · Claude

Ya están creadas las **27 issues**. Cada HU tiene una issue en cada repo: el número coincide en los dos (HU-01 es la #4 y HU-13 la #16) y HU-14 (entrega) es la [#17 del back](https://github.com/davidiazstoica05-ux/optify-backend/issues/17). Cada issue lleva su checklist, el responsable, la talla, la estimación en horas, las dependencias, las reglas del equipo y el enlace a su pareja back/front. Las he etiquetado con `historia de usuario` y `talla S/M/L`.
[Issues del back](https://github.com/davidiazstoica05-ux/optify-backend/issues) · [Issues del front](https://github.com/davidiazstoica05-ux/opify-frontend/issues)

**Lo que tienes que hacer tú:**

1. **Raúl.** GitHub no me deja asignarle porque todavía no es colaborador de los repos (o no ha aceptado la invitación). Invítale en *Settings → Collaborators* de los dos repos y después asígnale las **#7, #8 y #14** de cada repo (o avísame y lo hago yo). Javi ya está asignado con `molinahejav26-ops`.

2. **El kanban.** Mi acceso no permite crear ni modificar GitHub Projects, así que tendrás que crearlo tú. Son unos 5 minutos:
   1. En tu perfil, entra en **Projects → New project → plantilla "Board"** y ponle de nombre "Opify v1.0".
   2. En la columna Todo pulsa **+ Add item** y escribe `#`. Elige *optify-backend*, marca todas las issues y pulsa *Add selected items*. Repite con *opify-frontend*.
   3. En **⋯ → Workflows**, deja activos "Item closed → Done" y "Pull request merged → Done". Activa también "Auto-add to project" con el filtro `is:issue,pr is:open` para que las issues nuevas entren solas. Si en tu plan solo hay un auto-add, ponlo en el back.
   4. Añade la columna "In review". En "In progress", pulsa **⋯ → Set limit** y pon **8** (2 por persona).
   5. En **⋯ → Settings → Manage access**, añade a los tres compañeros con permiso Write. En cada repo, ve a la pestaña *Projects → Link a project* para que el tablero aparezca allí.

Un detalle: en la memoria del proyecto pone que la protección de `main`/`develop` está con **1 aprobación**, pero el guion pide **2** y las issues dicen 2. Te recomiendo subirlo a 2 en el ruleset.

## Anexo. Resumen del modelo de datos inicial

*Redactado después de la conversación. No es un mensaje enviado el 14/12.* La entidad Respuesta pasó a llamarse Opcion esa misma tarde.

- **Usuario:** id, nombre, apellidos, username (único), email (único), contraseña, rol (USER o ADMIN), activo, fecha de alta, último acceso.
- **Test:** id, nombre, descripción, tiempo límite (opcional), penalización por fallo, publicado, fechas de creación y actualización. Lo crea un Usuario y tiene varias Etiquetas (N:M).
- **Etiqueta:** id, nombre (único), color, descripción. Clasifica los tests (fácil, medio, difícil, simulacro…).
- **Pregunta:** id, enunciado, explicación (opcional). Tiene varias Respuestas y puede estar en varios Tests. Es de tipo única o múltiple según cuántas respuestas correctas tenga.
- **Respuesta:** id, texto, es correcta (puede haber una o más por pregunta), orden. Pertenece a una Pregunta.
- **TestPregunta (asociación Test–Pregunta):** orden y **puntuación**. La puntuación va aquí y no en la Pregunta, porque el guion dice que cada pregunta tiene una puntuación dentro de un test.
- **Realización:** id, usuario, test, fecha de inicio y fin, estado (en curso o finalizada), puntuación obtenida y nota. Es el registro de un examen hecho, así que no se edita.
- **RespuestaUsuario:** qué respuestas marcó el usuario en cada pregunta de una Realización, si acertó y los puntos (+/−).
- **Favorito:** un Usuario marca un Test como favorito. Un mismo test solo puede ser favorito una vez por usuario; se guarda la fecha en que se añadió.

**Roles:** USER hace tests, ve y borra sus propias realizaciones, consulta sus estadísticas y gestiona sus favoritos y su perfil. ADMIN gestiona (CRUD) tests, preguntas, etiquetas y usuarios, y puede ver y borrar todas las realizaciones.
