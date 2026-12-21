# Mejora · Filtrar el catálogo por tamaño del test (back #35 y front #34) - 20/12/2026

Conversación de trabajo: análisis del estado de los repos, revisión de la HU-09 de Javi y la mejora del
filtro por tamaño en `GET /tests` (back) y en el catálogo U2 (front). Las preguntas del alumno van
literales; las respuestas del asistente, resumidas.

---

**Mario:** Analiza completamente el estado de los dos repositorios. Necesito que me digas como seguir, y que
es lo que falta. Dimelo bien explicado, organizado y yendo al grano.

**Asistente:** Revisa ramas, issues, PRs y CI de los dos repos y la copia local. En `develop` están HU-01 a
HU-04, HU-06, HU-07, HU-10 a HU-13 y Docker (#30); la CI pasa. Falta: HU-09 (PRs back #36 y front #35
abiertos, con una sola aprobación), HU-08 (ramas con trabajo pero sin PR), cerrar la issue #8 (el código de
favoritos ya está en `develop`), la mejora del filtro por tamaño (#35/#34, de Mario), la búsqueda avanzada
(#37/#36, opcional) y la entrega HU-14 (prueba el 22/12, tag `v1.0` antes del 23/12 a las 11:00).
Detecta que la issue #35 habla de `TestSpecifications`, que no existe en `develop`: el catálogo filtra con
la consulta JPQL `TestRepository.buscar`. También que `carga-inicial.json` no tiene tests de más de 10
preguntas, así que hay que añadirlos para poder ver el filtro.

**Mario:** Tenemos que empezar a hacer lo del tamaño de los test y revisar la de javi. Vamos a empezar
revisando la de javi

**Asistente:** Revisa los PRs de HU-09 (back #36 y front #35). No tienen conflictos con `develop` y la CI
pasa. En el back pediría dos cambios: el JWT usa el username como sujeto, así que si el admin cambia su
propio username se queda sin sesión (bloquearlo en `actualizar`, igual que quitarse el rol), y no hay
ningún test de `/usuarios`. Además, la tabla de `docs/API.md` tiene filas con celdas duplicadas. Mejoras
menores: código repetido entre `crear` y `actualizar`, sangría e imports. El front es aprobable, con
sugerencias: A15 descarga todas las realizaciones para calcular las cifras, `registerLocaleData` debería ir
en `app.config.ts` y el mensaje de borrado no avisa del 409 cuando el usuario tiene realizaciones.

**Mario:** Como empezamos. Que hacemos.

**Asistente:** Empezar por el back. Plan: enum `Tamano` con el rango de preguntas de cada tamaño, parámetro
opcional en el controller, el service traduce el enum a mínimo y máximo, una condición más en
`TestRepository.buscar`, dos tests nuevos en `carga-inicial.json` reutilizando preguntas del banco y
`docs/API.md`.

**Mario:** Hazlo en el backend. Crea la issue primero, luego rellena el codigo, Antes de rellenarlo,
mandamelo para aprobartelo. Necesito un codigo sencillo facil de entender, sin complejidad. Actua como
profesor de 2DAM

**Asistente:** La issue ya existe (#35), así que no se duplica: propone corregir su texto (cambiar
`TestSpecifications` por la consulta `buscar` y enlazar la issue #34 del front). Presenta el código para
aprobarlo y avisa de que en el perfil `dev` todos los tests del `DataSeed` son cortos, por lo que los tests
nuevos solo se ven con Docker y `CARGA_DEMO=true`.

**Mario:** Mandamelo sin obviar nada de codigo

**Asistente:** Manda los ficheros completos (`Tamano`, `TestController`, `TestRepository`), los imports y el
método `findAll` completos de `TestService`, el bloque final de `carga-inicial.json` y la línea de
`docs/API.md`.

**Mario:** como vas a poner la consulta

**Asistente:** Se añade una sola línea a la consulta que ya existe:

```sql
and (:min is null or size(t.preguntas) between :min and :max)
```

`size()` cuenta las preguntas del test, `between` incluye los extremos (por eso CORTO acaba en 10 y MEDIO
empieza en 11) y `:min is null` hace que el filtro sea opcional, igual que `:etiquetaId is null`.

**Mario:** por que min is null, publicado is null y eso

**Asistente:** Es la forma de hacer un filtro opcional en una sola consulta. En SQL, comparar con `null` no
da ni verdadero ni falso, así que sin el `is null` un filtro sin elegir dejaría la lista vacía. Con
`:x is null or condición`, si no se elige el filtro la condición es verdadera para todos.

**Mario:** No entiendo bien por que se pone

**Asistente:** Ejemplo con tres tests de 5, 19 y 30 preguntas. Sin el `is null`, al elegir "Todos" llega
`null`, el `between` con `null` no se cumple y no sale ninguno. Con el `is null`, funciona como un
interruptor: apagado deja pasar a todos y encendido aplica el rango.

**Mario:** a ver explicamelo con la consulta entera delante

**Asistente:** Recorre la consulta entera condición por condición con cuatro tests de ejemplo (uno de ellos
borrador) y tres casos: sin filtros, con tamaño "Medio" y con tamaño y etiqueta a la vez. Un test aparece
solo si cumple todas las condiciones, y cada filtro está encendido o apagado según llegue un valor o
`null`.

**Mario:** explicamelo de otra forma, osea si publicado es null que pasa? es que no lo entiendo

**Asistente:** Lo traduce a Java: la condición equivale a
`if (publicado == null) return true; return t.isPublicado() == publicado;`. Solo el ADMIN manda `null`, al
elegir "Todos" en A2, y entonces no se quita ningún test.

**Mario:** pero que es lo que entra? explicate bien. como si no supiese del tema

**Asistente:** La consulta recorre la tabla de tests uno a uno y decide si cada uno va en la respuesta:
"entra" significa que aparece en el catálogo. El `where` es como el portero de una discoteca: si le han
dicho un estado o un tamaño, solo deja pasar a los que lo cumplen; si no le han dicho nada (`null`), deja
pasar a todos.

**Mario:** y como sabe que si min es null las muestra todas

**Asistente:** Sigue el camino del `null`: sin `?tamano=` en la URL, Spring pone `tamano = null`, y el
service deja `min` y `max` a `null`. En la consulta, `:min is null` no mira el test, solo el parámetro, así
que da verdadero para todos y el `or` los deja pasar a todos. Con `min = 11` da falso para todos y decide
el `between`.

**Mario:** Vale lo entiendo, ponlo en el codigo y seguimos

**Asistente:** Aplica los cambios en `feature/35-filtro-tamano`:

```java
@Getter
@RequiredArgsConstructor
public enum Tamano {
    CORTO(0, 10),
    MEDIO(11, 20),
    LARGO(21, Integer.MAX_VALUE);

    private final int minPreguntas;
    private final int maxPreguntas;
}
```

```java
// TestService.findAll
Integer min = tamano == null ? null : tamano.getMinPreguntas();
Integer max = tamano == null ? null : tamano.getMaxPreguntas();
Page<Test> pagina = testRepository.buscar(texto, etiquetaId, estado, min, max, pageable);
```

Además: `@RequestParam(required = false) Tamano tamano` en `TestController`, la línea nueva en
`TestRepository.buscar`, los tests "Repaso Constitución y Estatuto" (19 preguntas) y "Simulacro completo"
(30) en `carga-inicial.json`, y `tamano` en `docs/API.md`. `./mvnw -B verify` pasa (36 tests). Arrancando la
aplicación en `dev`: sin filtro y con `CORTO` salen los 2 tests publicados, `MEDIO` y `LARGO` dan 0 (lo
esperado con el `DataSeed`), `CORTO` con `q=constitucion` da 1 y `tamano=XL` da 400.

**Mario:** a que numero de preguntas pertenece cada rango, despues de decirme esto, vamos con el front y ya
cerramos las dos cosas

**Asistente:** CORTO de 0 a 10 preguntas, MEDIO de 11 a 20 y LARGO 21 o más, con los extremos incluidos.

**Mario:** y xl?

**Asistente:** `XL` no es un tamaño: se usó en la prueba como valor inválido para comprobar el 400 que pide
el checklist. Añadir otro tamaño sería una línea más en el enum, pero la issue no lo pide. Propone el
código del front: el tipo `Tamano` en `enums.ts`, `tamano` en `TestFiltros` (el servicio ya envía cualquier
filtro no vacío), `filtrarPorTamano` en el catálogo, el desplegable junto al de etiquetas y un mensaje con
`@empty` cuando no hay tests. Propone descartar el `"analytics": false` que Angular añadió a
`angular.json` y crear la rama desde `develop`.

**Mario:** si

**Asistente:** Crea `feature/34-filtro-tamano` desde `develop` actualizado y aplica los cambios:

```html
<select aria-label="Filtrar por tamaño" (change)="filtrarPorTamano(tamano.value)" #tamano>
  <option value="">Todos los tamaños</option>
  <option value="CORTO">Corto (hasta 10 preguntas)</option>
  <option value="MEDIO">Medio (11-20 preguntas)</option>
  <option value="LARGO">Largo (más de 20 preguntas)</option>
</select>
```

```ts
filtrarPorTamano(valor: string): void {
  this.tamano = valor ? (valor as Tamano) : null;
  this.cargar(0);
}
```

El filtro se guarda en el componente y `cargar` lo envía siempre, así que se mantiene al cambiar de
página. Pasan los 86 tests del front y `npm run build` compila sin errores.

---

## Continuación: explicación del código del front

**Mario:** explicame el codigo añadido del front

**Asistente:** Lo explica siguiendo el recorrido del dato: el tipo `Tamano` limita los valores a los tres
del enum del back; `tamano?` en `TestFiltros` es opcional y `findAll` no cambia porque ya envía cualquier
filtro con valor; el componente guarda el tamaño elegido y `cargar` lo envía siempre, por eso se mantiene
al cambiar de página; el `<select>` llama a `filtrarPorTamano` con `(change)` y `@empty` pinta el mensaje
cuando no hay resultados.

**Mario:** explicamelo bien linea a linea

**Asistente:** Explica cada línea añadida en los cuatro ficheros. Entre otras cosas: el `?` (campo
opcional) evita tocar la pantalla A2; `valor ? (valor as Tamano) : null` convierte la opción "Todos" (texto
vacío, que cuenta como falso) en `null`; `as Tamano` hace falta porque el `<select>` da un `string`; la
variable de plantilla `#tamano` es el `<select>`, no la variable `tamano` del componente; los `value` de las
opciones tienen que coincidir con el enum del back porque se envían tal cual en la URL; y el mensaje va en
un `<li>` porque está dentro de un `<ul>`.

**Mario:** Pide los tests otra vez, con el filtro nuevo y desde la página 0. Siempre desde la primera: si
estabas en la página 3 y el filtro deja solo 2 tests, la página 3 ya no existiría.
esto no lo entiendo

**Asistente:** Ejemplo: con 30 tests y 9 por página hay 4 páginas (de la 0 a la 3). Si estás en la 3 y
eliges "Medio" y solo hay 2 tests medios, todos caben en la página 0. Pedir la página 3 devolvería una lista
vacía y saldría "No hay tests" aunque sí los hay; por eso `cargar(0)` vuelve siempre a la primera página,
igual que el buscador y el filtro de etiquetas.

**Mario:** y que se carga al final?

**Asistente:** `cargar` hace `GET /tests?tamano=MEDIO&page=0&size=9`; el back devuelve un `PageResponse`
(`content` con los tests de esa página, `totalElements`, `totalPages`…); `subscribe` guarda la respuesta en
la signal `pagina` o muestra un aviso si hay error; y Angular repinta las tarjetas, el paginador o el
mensaje de `@empty`.

**Mario:** vale ahora que hacemos

**Asistente:** Antes de los commits añade esta continuación a la exportación. Siguientes pasos: commits y
push de las dos ramas, PRs a `develop` (primero el back), corregir el texto de la issue #35 y dejar la
revisión en los PRs de HU-09 de Javi.
