# Inicio del proyecto y modelo de datos

- **Alumno:** David Díaz
- **Asistente:** Claude
- **Fecha de la conversación:** 14/12/2026
- **Extracto preparado el:** 23/12/2026

Selección de las partes de la conversación en las que se plantea el proyecto y se trabaja el modelo de datos. Los mensajes del alumno están tal como se escribieron. Se han omitido los avisos de progreso y las partes que tratan de otros temas.

**Mensajes por voz y por escrito:** el alumno dictó algunos mensajes por micrófono y escribió otros con el teclado. Los dictados son más largos y conservan las muletillas, las repeticiones y algún error de la transcripción. En cada mensaje suyo se indica cuál es: 🎤 dictado por voz o ⌨️ escrito. La indicación se ha añadido al preparar este extracto.

## Nota sobre el modelo de datos

El primer modelo de datos se trabajó con otra IA, desde una cuenta a la que el alumno ya no tiene acceso, así que esa conversación no se puede exportar. No forma parte de la conversación con Claude que aparece abajo. El anexo final, redactado después, resume el modelo con el que se empezó a desarrollar en el proyecto.

## 1. Planteamiento del proyecto y pantallas

### 14/12/2026 12:09 · todos · ⌨️ escrito

> Tomando el rol de un experto en diseñador de UI.
> Para esta semana en clase nos han mandado a desarrollar un proyecto grupal entre 4 personas, en este momento estamos definiendo las pantallas.
> El guion del proyecto lo tienes adjuntado como contexto, de todas forma se te adjuntara también en este msj.
> Adjunto tambien el UML del modelo de datos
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
