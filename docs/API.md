# Contrato de la API de Opify (v1.0)

Este documento es **el contrato entre el back y el front**. Las interfaces de
`opify-frontend/src/app/core/models` copian exactamente estos DTOs.
Si cambiáis un DTO, cambiad las dos cosas en el mismo sprint y avisad al equipo.

- Base URL en desarrollo: `http://localhost:8080`
- Autenticación: **JWT** en la cabecera `Authorization: Bearer <token>`, obligatoria en todo
  salvo registro y login (ver [Autenticación](#autenticación)). La columna "Rol" de estas tablas
  dice quién puede llamar a cada endpoint.
- Fechas: ISO-8601 sin zona (`2026-12-14T16:00:59`).
- Errores: siempre **Problem Details** (`application/problem+json`):
  `{ type, title, status, detail, instance, errores? }`. `errores` solo aparece en
  los 400 de validación: `[{ campo, mensaje }]`.
- Listados paginados: `?page=0&size=10&sort=campo,asc` y devuelven `PageResponse<T>`:
  `{ content, page, size, totalElements, totalPages, first, last }`.

Leyenda de estado: ✅ implementado en la base · ⬜ pendiente (una issue cada uno).

## Autenticación

1. `POST /auth/login` con `{ "username": "user", "password": "user1234" }` devuelve
   `{ "token": "...", "usuario": UsuarioResponse }`.
2. En el resto de peticiones se envía `Authorization: Bearer <token>`.

El token caduca a las **8 horas** y no hay refresh token: al caducar hay que volver a iniciar sesión.
Sus claims son `sub` (username), `rol`, `iat` y `exp`. El front puede leerlos, pero el back toma
el rol de la base de datos, y un usuario desactivado deja de tener acceso al momento.

| Status | `type` (tras `https://opify.dam/errores/`) | Cuándo |
|---|---|---|
| 401 | `no-autenticado` | Falta el token, está caducado o manipulado, o el usuario está desactivado |
| 401 | `credenciales-incorrectas` | Login con usuario o contraseña mal, o cuenta desactivada |
| 403 | `sin-permiso` | Hay sesión, pero el rol no permite esa acción |

```json
{
  "type": "https://opify.dam/errores/no-autenticado",
  "title": "No autenticado",
  "status": 401,
  "detail": "Necesitas iniciar sesión para acceder a este recurso"
}
```

Cambiar la contraseña (`PUT /auth/password`) da **400** si la actual es incorrecta o la nueva no es
válida. No invalida los tokens ya emitidos: siguen valiendo hasta que caducan.

`apellidos` es obligatorio en el registro y en el alta y edición de usuarios (`RegisterRequest` y
`UsuarioRequest`).

Errores del registro: **400** (validación, contraseñas distintas o de más de 72 bytes) y
**409** (username o email repetidos).

Usuarios de prueba (perfil `dev`): `user` / `user1234` y `lucia` / `lucia1234` (USER),
`admin` / `admin1234` (ADMIN).

## Auth y perfil

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | POST | `/auth/register` | público | `RegisterRequest` | 201 `UsuarioResponse` | Registro |
| ✅ | POST | `/auth/login` | público | `LoginRequest` | `LoginResponse` | Login |
| ✅ | GET | `/auth/me` | autenticado | – | `UsuarioResponse` | U9 |
| ✅ | PUT | `/auth/password` | autenticado | `ChangePasswordRequest` | 204 | U9 |
| ✅ | PUT | `/auth/me` | autenticado | `UpdatePerfilRequest` | `UsuarioResponse` | U9 |
| ✅ | DELETE | `/auth/me` | USER | – | 204 (baja de la cuenta) | U10 |

**Editar mi perfil (`PUT /auth/me`).** Cambia nombre, apellidos y email del usuario del token
(el username y el rol no se cambian aquí). Sirve para USER y ADMIN.

- `nombre`, `apellidos` y `email` son obligatorios: `null`, ausentes, vacíos o solo espacios dan **400** con `errores`.
- Se quitan los espacios del principio y del final.
- **409** si el email ya lo usa otro usuario. Enviar tu propio email no es conflicto.

**Darme de baja (`DELETE /auth/me`).** Solo USER: un ADMIN recibe **403** (`sin-permiso`).
Es un borrado lógico (`activo = false`): se conservan sus realizaciones, pero desde ese momento
el login da **401** y los tokens que ya tuviera también. El username y el email siguen ocupados,
así que no se pueden usar para registrar otra cuenta. El front debe cerrar la sesión tras el 204.

## Tests

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/tests` | autenticado (USER solo ve publicados) | – | `PageResponse<TestResumenResponse>` | U2, A2 |
| ✅ | GET | `/tests/{id}` | autenticado | – | `TestDetalleResponse` | U3, A3 |
| ✅ | GET | `/tests?q=&etiqueta=&publicado=&tamano=` | autenticado | – | `PageResponse<TestResumenResponse>`; `q` busca en nombre y descripción sin distinguir mayúsculas ni tildes, `etiqueta` es su id, `publicado` (true/false) solo filtra para el ADMIN, `tamano` = `CORTO` (hasta 10 preguntas), `MEDIO` (11-20) o `LARGO` (más de 20); otro valor da 400 | U2, A2 |
| ✅ | POST | `/tests` | ADMIN | `TestRequest` | 201 `TestDetalleResponse` (400 si una pregunta o etiqueta no existe o hay preguntas repetidas) | A4 |
| ✅ | PUT | `/tests/{id}` | ADMIN | `TestRequest` | `TestDetalleResponse` (mismos 400; 409 si ya se ha realizado y cambian preguntas, puntuaciones, penalización o tiempo) | A4 |
| ✅ | DELETE | `/tests/{id}` | ADMIN | – | 204 (409 si ya se ha realizado: para ocultarlo, despublicarlo; si no, se borran también sus favoritos) | A5 |

## Preguntas (banco)

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/preguntas?texto=&tema=&etiquetas=&tipo=&estado=&minUsos=&desde=&hasta=` | ADMIN | – | `PageResponse<PreguntaResponse>`; filtros opcionales y combinables (tabla de abajo). Sin filtros, `totalElements` es el total del banco | A6 |
| ✅ | GET | `/preguntas/{id}` | ADMIN | – | `PreguntaResponse` | A7 |
| ✅ | POST | `/preguntas` | ADMIN | `PreguntaRequest` | 201 `PreguntaResponse` (400 si ninguna opción es correcta, falta el tema o alguna etiqueta no existe) | A8 |
| ✅ | PUT | `/preguntas/{id}` | ADMIN | `PreguntaRequest` | `PreguntaResponse` (mismos 400; 409 si ya se ha contestado) | A8 |
| ✅ | DELETE | `/preguntas/{id}` | ADMIN | – | 204 (409 si está en algún test o si ya se ha contestado) | A9 |

> Ojo con los nombres: `Opcion` es cada una de las alternativas (A, B, C, D) de una pregunta.
> Lo que contesta el usuario es `RespuestaUsuario`.

### Búsqueda avanzada del banco (#37, pantallas A6b–A6e)

| Parámetro | Ejemplo | Condición |
|---|---|---|
| `texto` | `texto=constitucion` | el enunciado lo contiene, sin distinguir mayúsculas ni tildes |
| `tema` | `tema=TEMA_5` | código del tema (ver `GET /temas`) |
| `etiquetas` | `etiquetas=1,4` | ids de etiqueta; la pregunta tiene **alguna** de ellas (OR) |
| `tipo` | `tipo=MULTIPLE` | `UNICA` (1 opción correcta) o `MULTIPLE` (más de 1) |
| `estado` | `estado=HUERFANA` | `USADA` (está en algún test) o `HUERFANA` (en ninguno) |
| `minUsos` | `minUsos=2` | está en N tests o más (≥ 0) |
| `desde`, `hasta` | `desde=2026-12-01&hasta=2026-12-21` | fecha de actualización (`yyyy-MM-dd`), las dos incluidas |
| `sort` | `sort=vecesUsada,desc` | `fechaActualizacion` (por defecto, desc), `enunciado`, `vecesUsada` o `tema` (por número) |
| `page`, `size` | `page=0&size=10` | `size` máximo 50 |

Errores 400 (Problem Details): `sort` por otro campo, `desde` posterior a `hasta`, `minUsos` negativo,
o `tema` / `tipo` / `estado` / fecha mal escritos (estos dos últimos con la lista `errores`).
Una combinación sin resultados no es un error: 200 con `content` vacío (A6c).

**`PreguntaResponse`**

```json
{
  "id": 1, "enunciado": "...", "explicacion": "...",
  "tema": { "codigo": "TEMA_1", "numero": 1, "nombre": "La Constitución Española de 1978" },
  "etiquetas": [{ "id": 5, "nombre": "Constitución", "color": "TURQUESA" }],
  "tipo": "UNICA", "multiple": false,
  "vecesUsada": 2,
  "fechaActualizacion": "2026-12-21T18:30:38.123",
  "opciones": [{ "id": 10, "orden": 1, "texto": "...", "correcta": false }]
}
```

`multiple` se mantiene por compatibilidad; dice lo mismo que `tipo`. `vecesUsada` = en cuántos tests está.

**`PreguntaRequest`**: `enunciado`, `explicacion`, `tema` (obligatorio, código del tema),
`etiquetaIds` (opcional; vacío o ausente = sin etiquetas) y `opciones` (mínimo 2, al menos 1 correcta).

## Temas

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/temas` | autenticado | – | `TemaResponse[]` (`codigo`, `numero`, `nombre`), ordenados por número | A6, A8 |

El temario es fijo (enum `Tema`, del `TEMA_1` al `TEMA_10`): no tiene CRUD.

## Etiquetas

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/etiquetas` | autenticado | – | `EtiquetaResponse[]` | A10, filtros |
| ✅ | POST | `/etiquetas` | ADMIN | `EtiquetaRequest` | 201 `EtiquetaResponse` (409 si el nombre ya existe) | A10 |
| ✅ | PUT | `/etiquetas/{id}` | ADMIN | `EtiquetaRequest` | `EtiquetaResponse` (409 si otra etiqueta ya tiene ese nombre) | A10 |
| ✅ | DELETE | `/etiquetas/{id}` | ADMIN | – | 204 (se quita de los tests y preguntas que la tengan, que no se borran) | A11 |

## Realizaciones

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ⬜ | POST | `/tests/{id}/realizaciones` | USER | – | 201 `RealizacionEnCursoResponse` | U4 |
| ⬜ | POST | `/realizaciones/{id}/finalizar` | USER (dueño) | `FinalizarRealizacionRequest` | `RealizacionDetalleResponse` | U4 → U5 |
| ✅ | GET | `/realizaciones/mias` | USER | – | `PageResponse<RealizacionResumenResponse>` | U6 |
| ⬜ | GET | `/realizaciones/{id}` | dueño o ADMIN | – | `RealizacionDetalleResponse` | U5 |
| ✅ | DELETE | `/realizaciones/{id}` | dueño o ADMIN | – | 204 | U7, A13 |
| ✅ | GET | `/admin/realizaciones` | ADMIN | – | `PageResponse<RealizacionResumenResponse>` | A12 |

**Detalles del historial (HU-07)**

- `GET /realizaciones/mias`: paginado, más recientes primero por defecto (`sort=fechaInicio,desc`). Incluye las que están `EN_CURSO`.
- `GET /admin/realizaciones`: parámetros opcionales `usuarioId` y `testId` (se pueden combinar) además de `page`, `size` y `sort`.
- `DELETE /realizaciones/{id}`: 404 si no existe; **403** si es de otro usuario y quien llama no es ADMIN.
  Borra también sus respuestas. Una realización `EN_CURSO` también se puede borrar.
| ✅ | POST | `/tests/{id}/realizaciones` | USER | – | 201 `RealizacionEnCursoResponse` | U4 |
| ✅ | POST | `/realizaciones/{id}/finalizar` | USER (dueño) | `FinalizarRealizacionRequest` | `RealizacionDetalleResponse` | U4 → U5 |
| ⬜ | GET | `/realizaciones/mias` | USER | – | `PageResponse<RealizacionResumenResponse>` | U6 |
| ✅ | GET | `/realizaciones/{id}` | dueño o ADMIN | – | `RealizacionDetalleResponse` | U5 |
| ⬜ | DELETE | `/realizaciones/{id}` | dueño o ADMIN | – | 204 | U7, A13 |
| ⬜ | GET | `/admin/realizaciones` | ADMIN | – | `PageResponse<RealizacionResumenResponse>` | A12 |

## Favoritos

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/favoritos` | USER | – | `PageResponse<FavoritoResponse>` | U11 |
| ✅ | PUT | `/favoritos/{testId}` | USER | – | 204 (idempotente; 404 si el test no existe o no está publicado) | U2, U3 |
| ✅ | DELETE | `/favoritos/{testId}` | USER | – | 204 (idempotente) | U2, U3, U11 |

`TestResumenResponse` lleva también `fechaActualizacion` y `numRealizaciones` (veces que se ha hecho; columnas de A2).

`TestResumenResponse` y `TestDetalleResponse` llevan `favorito` (boolean): si el usuario actual tiene el test en favoritos. En `/favoritos` siempre es `true`.

## Estadísticas y panel

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/estadisticas/mias?ultimas=&dias=&etiquetaId=` | USER | – | `EstadisticasResponse` | U1, U8 |
| ✅ | GET | `/admin/resumen` | ADMIN | – | `AdminResumenResponse` | A1 |


**Detalles de las estadísticas (HU-08)**

Parámetros (todos opcionales):

| Parámetro | Valores | Qué hace |
|---|---|---|
| `ultimas` | **10, 20 o 50** | Las N últimas realizaciones **finalizadas** |
| `dias` | **7, 30, 90 o 365** | Las realizaciones de los últimos N días |
| `etiquetaId` | id de etiqueta | Solo realizaciones de tests con esa etiqueta |

- `ultimas` y `dias` **no se pueden usar a la vez** (400). Sin ninguno de los dos se usa `dias=30`. Cualquier otro valor da **400**.
- La «ventana» son las realizaciones que se tienen en cuenta. Todo se calcula sobre ella, salvo `realizacionesEsteMes` y `testsPendientes`.

Campos de `EstadisticasResponse`:

| Campo | Tipo | Qué es |
|---|---|---|
| `totalRealizaciones` | number | Finalizadas de la ventana |
| `realizacionesEnCurso` | number | `EN_CURSO` de la ventana (con `ultimas` siempre 0) |
| `realizacionesEsteMes` | number | Empezadas este mes natural, de cualquier estado |
| `notaMedia` | number | Sobre 10, 2 decimales |
| `notaMediaAnterior` | number \| null | Nota media del periodo anterior de la misma duración. `null` con `ultimas` o si no hay datos |
| `mejorNota` | number | Mejor nota de la ventana |
| `mejorNotaTest` | string \| null | Test de la mejor nota. `null` si no hay realizaciones |
| `aciertosTotales`, `fallosTotales`, `enBlancoTotales` | number | Suma de la ventana |
| `tiempoMedioMinutos` | number | Duración media de las finalizadas, 1 decimal |
| `evolucion` | `{ fecha, nota, testNombre }[]` | De la **más antigua a la más nueva** |
| `porEtiqueta` | `{ etiqueta, realizaciones, notaMedia, porcentajeAciertos }[]` | En orden alfabético. Cada realización cuenta una vez en cada etiqueta de su test |
| `testsAReforzar` | `{ testId, testNombre, intentos, notaMedia }[]` | Los 3 con la nota media más baja de la ventana |
| `testsPendientes` | `TestResumenResponse[]` | Hasta 3 publicados sin aprobar (última nota < 5) o sin hacer. Llevan `favorito` y `numRealizaciones` |

- Sin realizaciones finalizadas devuelve todo a 0 y las listas vacías (no da error).

**Panel de administración (`GET /admin/resumen`, HU-13)**

| Campo | Tipo | Qué es |
|---|---|---|
| `totalUsuarios` | number | Todos los usuarios, también los dados de baja |
| `usuariosNuevosMes` | number | Altas de este mes |
| `totalTests` | number | Publicados y borradores |
| `testsPublicados` | number | Borradores = `totalTests - testsPublicados` |
| `totalPreguntas` | number | Preguntas del banco |
| `mediaOpciones` | number | Media de opciones por pregunta, 2 decimales (0 si no hay preguntas) |
| `totalRealizaciones` | number | Histórico completo |
| `realizacionesMes` | number | Iniciadas este mes, también las `EN_CURSO` |
| `notaMediaMes` | number \| null | Sobre 10, 2 decimales, solo las `FINALIZADA` iniciadas este mes. `null` si no hay ninguna |
| `realizacionesPorDia` | `{ fecha, total }[]` | Siempre 14 elementos, del más antiguo a hoy, con 0 en los días sin actividad. `fecha` es `AAAA-MM-DD` |
| `testsMasRealizados` | `{ testId, nombre, total }[]` | Máximo 4, de este mes, de mayor a menor |
| `ultimosUsuarios` | `UsuarioResponse[]` | Máximo 3, los más recientes primero |

"Este mes" es el mes natural: desde el día 1 a las 00:00.

## Usuarios (gestión ADMIN)

| Estado | Método | Ruta | Rol | Body | Respuesta | Pantalla |
|---|---|---|---|---|---|---|
| ✅ | GET | `/usuarios?q=&rol=` | ADMIN | – | `PageResponse<UsuarioResponse>`; `q` busca en username, nombre, apellidos y email sin distinguir mayúsculas ni tildes; `rol` = USER o ADMIN | A14 |
| ✅ | GET | `/usuarios/{id}` | ADMIN | – | `UsuarioResponse` (404 si no existe) | A15 |
| ✅ | POST | `/usuarios` | ADMIN | `UsuarioRequest` | 201 `UsuarioResponse` (400 sin username o sin contraseña; 409 si el username o el email ya existen) | A16 |
| ✅ | PUT | `/usuarios/{id}` | ADMIN | `UsuarioRequest` | `UsuarioResponse` (password vacía = no se cambia; el username no se puede cambiar y se ignora; 409 si el email ya existe o si el admin se quita su rol o se desactiva) | A16 |
| ✅ | DELETE | `/usuarios/{id}` | ADMIN | – | 204 (409 si es uno mismo o si tiene realizaciones: entonces, desactivarlo con el PUT) | A17 |

## Reglas de negocio que hay que decidir al implementar

- **Borrar un test con realizaciones**: ¿se impide (409) o se borran en cascada? Hoy la FK lo impide.
- **Borrar una pregunta que está en algún test**: propuesta → 409 (`TestPreguntaRepository.existsByPreguntaId`).
- **Etiquetas**: el nombre es único sin distinguir mayúsculas. Al borrar una etiqueta en uso, sus tests y preguntas solo la pierden.
- **Corrección**: una pregunta es correcta si el conjunto marcado es exactamente el de correctas.
  Fallo = ha marcado opciones pero no exactamente las correctas → resta `puntuacion * penalizacionFallo.factor`. En blanco = 0.
   Nota = `max(0, obtenida) / máxima * 10`, redondeada a 2 decimales.
  Una realización ajena o un test sin publicar dan 404.
- **Baja de cuenta (U10)**: decidido en la HU-03 → `activo = false` (borrado lógico). Ver `DELETE /auth/me`.
- **Borrar un usuario (A17)**: decidido en la HU-09 → 409 si es uno mismo o si tiene realizaciones (para quitarle el acceso, `activo = false`); si no, se borran sus favoritos y sus tests se quedan sin autor.