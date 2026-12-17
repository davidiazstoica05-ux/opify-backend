# HU-06 · Realizar un test y ver el resultado (back) — 16/12/2026

Conversación de trabajo para el back de la HU-06: elegir la siguiente issue, corrección del test,
DTOs, servicio y controlador de realizaciones.
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** vamos a continuar con la siguiendo las issues que me tocan. Ahora que tocaria

**Asistente:** Revisa ramas, issues y PRs. La HU-10 está terminada en back y front, pendiente de las 2
aprobaciones (back #21, front #21). Quedan la HU-12 (etiquetas, talla S) y la HU-06 (realizar test, talla L).

**Mario:** Que es mejor empezar por la 12 o por la 06

**Asistente:** La HU-06: es el núcleo de la app, la más arriesgada y la HU-12 cabe en cualquier hueco.
Quedan por comprobar si alguien espera las etiquetas y si la HU-06 depende del código de la HU-10.

**Mario:** Revisa primero todo lo necesario y ya despues dime la mejor opcion.

**Asistente:** Revisa `develop`, las issues y `docs/API.md`:
- La HU-12 no bloquea a nadie: `GET /etiquetas` ya existe y la HU-11 solo necesita `GET /preguntas`.
- La HU-06 tiene en `develop` todo lo que necesita (entidades, DTOs, `UsuarioActual`) y la regla de
  corrección ya está escrita en `API.md`.
- Prueba con los dos roles el 22/12 y merge a `main` antes del 23/12: mejor empezar por la grande.
- Riesgos: conflicto menor en `RespuestaUsuarioRepository` con la PR de la HU-10, y en la HU-12 borrar
  una etiqueta usada por tests fallaría por la FK.

Rama: `feature/9-realizar-test` desde `develop`.

**Mario:** Ya, ahora que

**Asistente:** Escribe directamente todo el back de la HU-06.

**Mario:** que estas haciendo, por que tardas tanto

**Asistente:** Estaba arrancando la app para probar los endpoints; el código ya compilaba y los tests pasaban.

**Mario:** no pero no hagas el codigo, proponmelo y yo te doy el visto bueno

**Mario:** deshazlo y proponmelo desde aqui

**Asistente:** Deshace los cambios y propone el trabajo en 4 pasos: corrección, DTOs, servicio y controlador.
Primera propuesta de la corrección en `Realizacion.finalizar(...)` con sus tests.

**Mario:** lo veo excesivo y complejo, hazme algo mas basico

**Asistente:** Versión más simple: compara el conjunto de ids marcados con el de correctas (`equals`).
Un id de opción ajeno cuenta como fallo. Dos tests unitarios.

**Mario:** que es factor

**Asistente:** La fracción del valor de la pregunta que resta un fallo, según `PenalizacionFallo`:
`NINGUNA` 0, `UN_CUARTO` 0,25, `UN_TERCIO` 1/3, `MEDIA` 0,5.

**Mario:** y porque-tp

**Mario:** de que te sirve en blanco, y no entiendo el - tp

**Asistente:**
- `tp` es la `TestPregunta` del bucle: la puntuación está ahí porque la misma pregunta puede valer
  distinto en cada test.
- El `-` es un signo: el fallo vale el valor de la pregunta en negativo, así `+=` resta.
- Las preguntas en blanco hay que contarlas porque las pide la pantalla de resultado (U5) y porque no
  restan, a diferencia de un fallo.
- Propone escribir la penalización en pasos (`penalizacion = valor * factor; puntos = -penalizacion`).

**Mario:** estas dandole -0,33 de valor a los puntos no? lo estas asignando

**Asistente:** Sí: acierto = valor, en blanco = 0, fallo = −valor × factor. Se suma al total y se guarda
en la `RespuestaUsuario` para la corrección.

**Mario:** vale eso añadelo, cuando lo hagas, continuamos con lo siguiente

**Asistente:** Añade `finalizar` en `Realizacion` y `RealizacionTest` (acierto, fallo y en blanco con nota
2,22; nota nunca negativa). Los tests pasan.

```java
double puntos = 0;
if (marcada.isEmpty()) {
    enBlanco++;
} else if (marcada.equals(correctas)) {
    aciertos++;
    puntos = tp.getPuntuacion();
} else {
    fallos++;
    double penalizacion = tp.getPuntuacion() * test.getPenalizacionFallo().getFactor();
    puntos = -penalizacion; // negativo: al sumarlo, resta
}
```

Propone el paso 2: un `of(...)` en cada DTO de realización, sin tocar el repositorio.

**Mario:** Espera, explicame el por que es necesario cada metodo y por que estan en la misma clase

**Asistente:** Cada `of` va en su propio DTO. Los controllers devuelven DTOs y, con `open-in-view=false`,
la conversión se hace en el service. Van por parejas porque los DTOs están anidados:
`RealizacionEnCursoResponse` → `PreguntaEnCursoResponse` (sin la correcta) y
`RealizacionDetalleResponse` → `RespuestaUsuarioResponse` (con la correcta). Sigue el estilo de
`RealizacionResumenResponse.of`.

**Mario:** vale hazlo y seguimos

**Asistente:** Añade los `of`. Propone `RealizacionService`: iniciar (404 si el test no está publicado),
finalizar (solo el dueño, 409 si ya estaba finalizada) y consultar (dueño o ADMIN). Una realización
ajena da 404 porque no existe una excepción para el 403.

**Mario:** vale hazlo

**Asistente:** Crea el servicio. Propone `RealizacionController` con las rutas completas en cada método
para no tocar `TestController`, `@PreAuthorize` en cada endpoint y actualizar `API.md`.

**Mario:** vale hazlo

**Asistente:** Crea el controller, marca los 3 endpoints en `API.md` y añade la regla de los 404.
`mvnw test` pasa (3 tests).
