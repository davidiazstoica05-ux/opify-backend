# HU-10 · GET /preguntas — 15/12/2026

Conversación de trabajo para la primera PR de la HU-10 (banco de preguntas):
contexto del proyecto, reparto del trabajo, ramas y endpoint `GET /preguntas` paginado con búsqueda.
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** ¿Tienes el contexto del proyecto? Te he pasado las carpetas.

**Asistente:** Lee `AGENTS.md` de `opify-backend` y `opify-frontend`. Resume: Opify, app de tests de
oposiciones con roles USER y ADMIN; back Spring Boot 4.2 + Java 21, front Angular 22; entrega v1.0 el
23/12 a las 11:00. Mario es `perezacmar25-cpu`: HU-10 (banco de preguntas), HU-06 (realizar test) y
HU-12 (etiquetas). Avisa de que `AGENTS.md` escribe a veces `optify-backend` en vez de `opify-backend`.

**Mario:** ¿Ves las issues de los repos?

**Asistente:** Sí, 27 issues abiertas. Las de Mario son la #13 (HU-10), #9 (HU-06) y #15 (HU-12) en
ambos repos. La HU-01 (base común) sigue abierta, así que conviene empezar por la HU-10, que no
depende de `UsuarioActual`.

**Mario:** ¿Por dónde tenemos que empezar para no pisarnos?

**Asistente:**
- `UsuarioActual` solo está en la rama `feature/HU-01-usuario-actual`, sin PR. Bloquea a quien lo necesite.
- Ya: HU-10 (Mario), HU-04 (Raúl), HU-09 (Javi), HU-01/HU-02 (David). Después de HU-01: HU-06 y HU-05.
  Después de HU-06: HU-07 y HU-08.
- Riesgos: la HU-06 usa rutas bajo `/tests` y `/realizaciones`; cada HU debe tener su propio controller.
  Archivos compartidos (`DataSeed`, `API.md`, `app.routes.ts`, `core/models`): tocar solo el bloque propio.
- Las reglas no coinciden: la issue pide 2 aprobaciones y ramas `feature/<n>-…`; `AGENTS.md`, 1 aprobación
  y `feature/HU-XX-…`.

**Mario:** Quiero que según la funcionalidad que me toque me digas qué rama crear y qué tengo que hacer
de Java y de frontend, en ambos repositorios.

**Asistente:** Ramas propuestas:

| Repo | Rama | PR |
|---|---|---|
| back (1ª PR) | `feature/HU-10-get-preguntas` | `Refs #13` |
| back (2ª PR) | `feature/HU-10-crud-preguntas` | `Closes #13` |
| front | `feature/HU-10-banco-preguntas` | `Closes #13` |

- Back: `PreguntaService` y `PreguntaController` nuevos, `@PreAuthorize` ADMIN; `GET /preguntas` paginado
  con búsqueda (añadir el parámetro a `API.md`); `GET /{id}` con 404; `POST`/`PUT` validando al menos 1
  correcta (400) y usando `addOpcion`; `DELETE` con 409 si está en algún test.
- Riesgo a comprobar: si `RespuestaUsuario` apunta a `Opcion`, reemplazar opciones en el `PUT` puede fallar.
- Front: `PreguntaService`, A6 lista, A7 detalle, A8 formulario con `FormArray`, A9 diálogo de borrado;
  cambiar solo los `loadComponent` de las rutas de preguntas.

**Mario:** He hecho el método derivado de preguntas, ¿dónde lo uso?

**Asistente:** En `PreguntaService`. Pero `findByEnunciadoIgnoreCase(String)` solo encuentra
coincidencias exactas y no pagina: falta `Containing` y recibir un `Pageable` devolviendo `Page<Pregunta>`.
El controller recibe la petición y delega en el service; el service elige la consulta y convierte a DTO.

**Mario:** Le he puesto que devuelva `Page`, pero no entiendo qué tiene que recibir el método.

**Asistente:** El texto de búsqueda y un `Pageable` (página, tamaño y orden), este último como último
parámetro. Además, el nombre estaba desordenado (`findByContainingEnunciadoIgnoreCase`): primero va la
propiedad y luego la condición → `findBy` + `Enunciado` + `Containing` + `IgnoreCase`.

**Mario:** `Type 'org.hibernate.query.Page' does not have type parameters.`

**Asistente:** Import equivocado: usar `org.springframework.data.domain.Page`. Ojo también con
`Pageable`: el correcto es `org.springframework.data.domain.Pageable`.

**Mario:** Vamos al service.

**Asistente:** Al revisar el repositorio, el `Pageable` importado era `java.awt.print.Pageable`: hay que
cambiarlo. Para el service, seguir el patrón de `TestService`: `@Service`, `@RequiredArgsConstructor`,
repositorio `final`, método `@Transactional(readOnly = true)` que devuelve `PageResponse<PreguntaResponse>`.
El `@Transactional` es obligatorio porque hay `open-in-view=false` y las opciones son LAZY. Si el texto es
`null` o está en blanco, `findAll(pageable)`; si no, el método derivado. El `@BatchSize` de `opciones`
evita el problema N+1.

**Mario:** *(pega su primera versión del service)* ¿Voy bien?

**Asistente:** Cuatro fallos: `jakarta.transaction.Transactional` no tiene `readOnly` (usar el de Spring);
el retorno era `PageResponse<PageResponse>` en vez de `PageResponse<PreguntaResponse>`; el `if` comprobaba
`isEmpty()` antes que `null` (`NullPointerException`) y mejor `isBlank()`; faltaban el cuerpo y el `return`.

**Mario:** ¿A qué igualo el `Page` declarado? / No entiendo cómo sería.

**Asistente:** Se declara sin valor y cada rama del `if/else` le asigna uno (asignación definitiva en Java):

```java
@Transactional(readOnly = true)
public PageResponse<PreguntaResponse> findAll(String texto, Pageable pageable) {
    Page<Pregunta> resultado;   // se declara sin valor: cada rama le asigna uno

    if (texto == null || texto.isBlank()) {
        resultado = preguntaRepository.findAll(pageable);
    } else {
        resultado = preguntaRepository.findByEnunciadoContainingIgnoreCase(texto, pageable);
    }

    return PageResponse.of(resultado, PreguntaResponse::of);
}
```

**Mario:** Explícame el `return`.

**Asistente:** `PageResponse.of` recibe la página y una función de conversión. `PreguntaResponse::of`
equivale a `p -> PreguntaResponse.of(p)`. Por dentro convierte cada pregunta en DTO y copia los datos de
paginación. No se devuelve el `Page` directamente porque serían entidades y su JSON trae campos internos.
Debe hacerse dentro del `@Transactional` para poder leer las opciones LAZY.

**Mario:** ¿Vamos con el controller? / El método al que tengo que llamar es el que acabo de hacer, ¿no?

**Asistente:** Sí: el controller llama al service, nunca al repositorio. Clase con `@RestController`,
`@RequestMapping("/preguntas")`, `@RequiredArgsConstructor` y `@PreAuthorize("hasRole('ADMIN')")` (hoy no
actúa porque no hay `@EnableMethodSecurity`; lo activará la HU-02). Método `@GetMapping` con
`@RequestParam(required = false)` para el texto y `@PageableDefault` para el `Pageable`.

**Mario:** *(pega el método del controller)* ¿Qué me falta?

**Asistente:** `@GetMapping`, `required = false` en `@RequestParam` y cambiar `sort = "fechaCreacion"`:
ese campo es de `Test`, no de `Pregunta` (usar `id` o `enunciado`).

**Mario:** Lo puedes mirar tú mismo en la carpeta.

**Asistente:** Revisados controller, service y repositorio: correctos. Faltaba `@PreAuthorize`; sobraban un
import de `TestResumenResponse` y `java.util.List`; el parámetro `Pageable` se llamaba `pregunta`.

**Mario:** ¿Y qué le pasas si no es una pregunta?

**Asistente:** Instrucciones de paginación, no datos: qué página, cuántos elementos y cómo ordenarlos. El
repositorio lo traduce a `ORDER BY … LIMIT … OFFSET …` más un `COUNT`. Por eso debe llamarse `pageable`.

**Mario:** Revísame si está todo bien.

**Asistente:** `./mvnw -B verify` en la rama `feature/HU-10-get-preguntas`: `BUILD SUCCESS` y el test de
contexto pasa. Pendiente antes del commit: quitar `import java.util.List`, actualizar `API.md`, exportar esta
conversación y probar el endpoint en Postman.

**Mario:** *(sobre la issue del front)* Me quedan esos dos checks. ¿Qué son? ¿Son del front?

**Asistente:** Sí, son las pantallas del panel de admin: «A6 lista y A7 detalle» y «A8 formulario y A9
diálogo de borrado». El check de `PreguntaService` está marcado pero aún no existe en el front.

| Pantalla (front) | Endpoint (back) |
|---|---|
| A6 lista | `GET /preguntas` ✅ |
| A7 detalle | `GET /preguntas/{id}` |
| A8 crear / editar | `POST` / `PUT /preguntas` |
| A9 borrar | `DELETE /preguntas/{id}` |

**Mario:** Entonces esta funcionalidad en el back ya está acabada, ¿no?

**Asistente:** No: solo el primer check de cuatro (`GET /preguntas`), y aún sin subir. Faltan `GET /{id}`,
`POST`/`PUT` y `DELETE` en la segunda rama.

**Mario:** ¿Es una rama por issue?

**Asistente:** Normalmente sí. Aquí el back se divide en dos PR porque la issue pide sacar primero el
`GET /preguntas`, que necesita Raúl para la HU-11. La primera lleva `Refs #13` y la segunda `Closes #13`.

**Mario:** ¿Qué es el banco de preguntas? ¿Y qué se hace en esa funcionalidad?

**Asistente:** El almacén de preguntas reutilizables, independiente de los tests. El admin las lista, ve,
crea, edita y borra. Reglas: mínimo 2 opciones, al menos 1 correcta, puede haber varias correctas
(`multiple` se calcula) y no se borra una pregunta que esté en algún test (409). Meterlas en un test es la
HU-11 y contestarlas, la HU-06.

**Mario:** Ponme en contexto de lo que hemos hecho y de lo que vamos a hacer en esta issue.

**Asistente:** Cadena del contenido: HU-10 (preguntas) → HU-11 (tests) → HU-06 (realizar test). Hecho:
repositorio con búsqueda paginada, service que elige consulta y convierte a DTO, controller
`GET /preguntas?texto=&page=&size=` para ADMIN. Queda: cerrar la primera PR, hacer el resto del CRUD en
`feature/HU-10-crud-preguntas` y las pantallas A6–A9 en `feature/HU-10-banco-preguntas`.

**Mario:** Tengo que hacer pull request de esto, ¿verdad?

**Asistente:** Sí, después de quitar el import sobrante, marcar `GET /preguntas` como hecho en `API.md`
(con `?texto=`) y guardar esta exportación. Comandos:

```bash
git fetch origin
git rebase origin/develop
git add src docs ia
git commit -m "HU-10: GET /preguntas paginado con búsqueda"
git push -u origin feature/HU-10-get-preguntas
```

PR a `develop` con `Refs #13`, revisión de un compañero, CI en verde y aviso a Raúl.
