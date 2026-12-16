# HU-10 · Búsqueda sin tildes y paginación del banco - 16/12/2026

Conversación de trabajo sobre dos mejoras del banco de preguntas (A6): que el buscador ignore las
tildes y que la paginación con flechas se vea debajo de la tabla.
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** Tenemos que añadir una cosa. Cuando buscamos una pregunta por ejemplo "andalucia", no aparece
porque no se pone la tilde. Tambien en la pagina de preguntas quiero meter abajo la paginacion, con flechas
para navegar. Cuando acabes, dame mensaje de commit y push y add, y dime si tengo que hacer pr

**Asistente:** Revisa el estado: el back está en `feature/HU-10-crud-preguntas` sin cambios pendientes y
el front local estaba en `main`; el trabajo del front está en `feature/HU-10-crud-preguntas-front`, así que
cambia a esa rama. Ninguna de las dos está todavía en `develop`.

Búsqueda sin tildes (back). `findByEnunciadoContainingIgnoreCase` compara con `LIKE` y "andalucia" no
casa con "Andalucía". Lo sustituye por una consulta que pasa los dos lados por `lower` y `translate`
(`áéíóúü` → `aeiouu`), que existe tanto en H2 como en PostgreSQL y no necesita la extensión `unaccent`.
La `ñ` se respeta. El primer intento falla al arrancar porque Hibernate no sabe qué tipo devuelve
`function('translate', ...)` y rechaza el `like`; se arregla indicando el tipo:

```java
@Query("""
        select p from Pregunta p
        where function('translate' as String, lower(p.enunciado), 'áéíóúü', 'aeiouu')
              like concat('%', function('translate' as String, lower(:texto), 'áéíóúü', 'aeiouu'), '%')
        """)
Page<Pregunta> buscarPorEnunciado(String texto, Pageable pageable);
```

`PreguntaService.obtenerPreguntaTexto` pasa a llamar a `buscarPorEnunciado`. Lo comprueba con un test
temporal contra H2 (guarda "¿Capital de ANDALUCÍA?" y la encuentra buscando "andalucia" y "Andalucía") y
lo borra después.

Paginación (front). La página ya usa `<app-paginador>` debajo de la tabla, con flechas y números (venía en
la rama del front). No se veía porque el componente oculta los botones cuando solo hay una página (10
preguntas o menos). Cambia la condición de `totalPages > 1` a `totalPages > 0` en `paginador.html`: con
una página se ven las flechas desactivadas, y sin resultados sigue mostrando solo "No hay preguntas"
(el test del paginador para 0 resultados sigue valiendo). Avisa de que el paginador es compartido, así
que el cambio afecta a cualquier listado que lo use.

PR: no hace falta una nueva; los commits van a las ramas de la HU-10. Si la PR de cada rama ya está
abierta se actualiza sola con el push; si no, se abre la que estaba pendiente hacia `develop`.
