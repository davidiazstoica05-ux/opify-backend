# Consulta: estructura del repo y modos de corrección del test

- Autor: David (`davidiazstoica05-ux`)
- Fecha: 2026-12-17
- Herramienta: Claude Code (exportación de la conversación; las salidas de las herramientas se omiten)

---

## 🧑 David

echale un ojo al repo y a la rama develop. Hay un archivo  llamado test que esta fuera de la carpeta ¿Es normal verdad?

## 🤖 Claude

Voy a mirar el directorio y el estado de git.

<details><summary>Acciones de la IA (3)</summary>

- **Bash** `ls -la && git rev-parse --is-inside-work-tree 2>&1; git branch -a 2>&1 | head`
- **Bash** `for d in opify-frontend optify-backend; do echo "== $d"; ls -la $d; (cd $d && git branch -a 2>&1 | head; git status --short 2>&1 | head); done; find . -iname 'test*' -not -path '*/node_modules/*' -not`
- **Bash** `for d in opify-frontend optify-backend; do echo "== $d"; (cd $d && git branch --show-current; git status --short | head; echo "-- root tracked:"; git ls-tree --name-only develop; echo "-- test-named:"`

</details>

## 🤖 Claude

Sí, es normal. En `develop` no hay ningún archivo llamado `test` suelto en la raíz de ninguno de los dos repos.

Lo que encontré:

- **Estructura:** `repo-proyectos` no es un repo git. Dentro hay dos repos independientes, `opify-frontend` y `optify-backend`, y los dos están en `develop` con el árbol limpio.
- **Raíz de `opify-frontend`:** solo hay archivos de configuración y carpetas habituales (`angular.json`, `package.json`, `src`, `ia`, etc.).
- **Raíz de `optify-backend`:** tiene `pom.xml`, `mvnw`, `docs`, `ia`, `src`, etc.
- **Archivos con nombre "test":** todos están dentro de `src/`. Son `model/Test.java` en el backend y `models/test.ts` y `services/tests.ts` en el frontend. Son la entidad "Test" del dominio (el catálogo de tests), no archivos de prueba.
- **Tests reales del backend:** están en `src/test/java/...`, que es la ubicación estándar de Maven.

Puede que te refieras a otro archivo, por ejemplo uno que ves en el explorador de VS Code o en otra rama. Si es así, dime su ruta o el nombre exacto y lo miro. Si lo que ves es `Test.java` o `test.ts`, esos son los modelos del dominio y están donde les toca.

## 🧑 David

`/model opus`

## 🧑 David

_Set model to `claude-opus-5-5`_

## 🧑 David

una pregunta. Imagina que estoy haciendo un test ¿El resultado de bien y mal se calcula al final o a medida que se responde la pregunta?

<details><summary>Acciones de la IA (5)</summary>

- **Bash** `grep -rliE 'realizacion|respuesta|correct|acierto' optify-backend/src/main opify-frontend/src/app | head -40`
- **Read** `/home/daviddiaz/Proyectos/repo-proyectos/optify-backend/src/main/java/com/salesianostriana/dam/opify/service/RealizacionService.java`
- **Read** `/home/daviddiaz/Proyectos/repo-proyectos/optify-backend/src/main/java/com/salesianostriana/dam/opify/controller/RealizacionController.java`
- **Read** `/home/daviddiaz/Proyectos/repo-proyectos/opify-frontend/src/app/core/services/realizaciones.ts`
- **Bash** `cd /home/daviddiaz/Proyectos/repo-proyectos/optify-backend && grep -n -A30 'void finalizar' src/main/java/com/salesianostriana/dam/opify/model/Realizacion.java; grep -n -i -B2 -A15 'finalizar' docs/AP`

</details>

## 🤖 Claude

Se calcula **al final**, todo de golpe cuando el usuario pulsa "Finalizar". Mientras respondes no se corrige nada.

**El flujo en vuestro código:**

1. **Empezar el test:** el front llama a `POST /tests/{id}/realizaciones`. El back crea la realización `EN_CURSO` y devuelve las preguntas **sin decir cuál es la opción correcta** (lo pone en el comentario de [realizaciones.ts:21](opify-frontend/src/app/core/services/realizaciones.ts#L21)). El front no podría corregir sobre la marcha aunque quisiera, porque no conoce las respuestas buenas.
2. **Mientras respondes:** las respuestas marcadas se quedan solo en el front, en el signal `enCurso` del servicio `Realizaciones` ([realizaciones.ts:19](opify-frontend/src/app/core/services/realizaciones.ts#L19)). No se manda nada al back pregunta a pregunta.
3. **Al finalizar:** el front envía todas las respuestas juntas a `POST /realizaciones/{id}/finalizar`. Ahí el back corrige en `Realizacion.finalizar()` ([Realizacion.java:69-98](optify-backend/src/main/java/com/salesianostriana/dam/opify/model/Realizacion.java#L69-L98)). Para cada pregunta:
   - Si no marcaste nada, cuenta como **en blanco** y suma 0.
   - Si las opciones marcadas son **exactamente** las correctas, es un **acierto** y suma la puntuación de la pregunta.
   - Si no, es un **fallo** y resta `puntuación × factor de penalización` del test.

   Después calcula la nota sobre 10 (nunca por debajo de 0), cambia el estado a `FINALIZADA` y devuelve la corrección completa (`RealizacionDetalleResponse`).

**Por qué está hecho así:** si el back mandara las respuestas correctas al empezar, cualquiera podría verlas en la pestaña Network del navegador. Corregir en el servidor y al final evita esa trampa. Además, simula mejor un examen de oposición, donde no sabes si has acertado hasta el final.

**Una consecuencia:** como las respuestas solo viven en memoria del front, si el usuario recarga la página a mitad de test las pierde. La realización se queda `EN_CURSO` en la base de datos sin respuestas.

**Algo que he visto en `docs/API.md`:** la tabla de endpoints de realizaciones aparece **dos veces** (líneas ~113 y ~127), y las marcas ✅/⬜ no coinciden entre una y otra. Parece un resto de un merge. Conviene que lo arregle quien lleve HU-06 o HU-07 para que el contrato no confunda.

## 🧑 David

Mi compañero se le ha ocurrido de poner dos modos: uno donde se corrija a medida que avanza el test. Otro que sea al final ¿Cuanto costaría implementar eso? Porque viendo lo que me dices es cambiar un poco como funciona todo

<details><summary>Acciones de la IA (1)</summary>

- **Bash** `cd /home/daviddiaz/Proyectos/repo-proyectos && cat optify-backend/src/main/java/com/salesianostriana/dam/opify/dto/realizacion/{RealizacionEnCursoResponse,PreguntaEnCursoResponse,OpcionEnCursoResponse`

</details>

## 🤖 Claude

En realidad no cambia tanto como parece. **La regla de corrección no cambia.** Lo que cambia es *cuándo* se aplica a cada pregunta. Estimo unos **2,5–3 días de trabajo de una persona**, back y front incluidos.

## Lo que ya tenéis y sirve

- `Realizacion.finalizar()` ya corrige pregunta a pregunta dentro de un bucle. Lo que hay dentro de ese bucle se puede sacar a un método que corrija **una sola** pregunta, y luego usarlo desde los dos modos.
- El resultado final (nota, aciertos, fallos) se seguiría guardando igual. Así que **el historial (HU-07) y las estadísticas (HU-08) no se enteran del cambio**.

## Lo que hay que añadir

**Backend (≈1–1,5 días)**
1. Un enum nuevo, tipo `ModoCorreccion` (`AL_FINAL` / `INMEDIATA`), guardado como campo en `Realizacion`. Se elige al iniciar el test.
2. Un endpoint nuevo para responder una pregunta, del estilo `PUT /realizaciones/{id}/respuestas/{preguntaId}`. Tiene que **guardar** la respuesta en base de datos y devolver su corrección. Importante: si solo corrigiera sin guardar, el usuario podría comprobar si acierta, cambiar la respuesta y volver a comprobar. Eso es hacer trampa.
3. Reglas nuevas que comprobar: solo se permite en modo `INMEDIATA`, cada pregunta se responde una sola vez (si ya está respondida, 409), y la pregunta tiene que pertenecer al test.
4. Ajustar `finalizar`: en modo inmediato tiene que usar las respuestas ya guardadas y marcar como "en blanco" las que falten.
5. Tests de todo lo anterior. Ya tenéis `RealizacionTest` como base.

**Frontend (≈1–1,5 días)**
1. Un selector de modo antes de empezar el test.
2. En `realizar-test`, en modo inmediato: al confirmar una pregunta, llamar al endpoint, mostrar si es correcta o no con la explicación, bloquear las opciones y pasar a la siguiente.
3. Actualizar las interfaces de `core/models`.

**Docs y coordinación (≈½ día)**
- Cambian DTOs (`RealizacionEnCursoResponse` y el request de iniciar). Por la regla 6 del `AGENTS.md`, eso obliga a cambiar en la misma PR el back, el front y `docs/API.md`, y a avisar al grupo.

## Lo que yo tendría en cuenta antes de decidir

- **Plazo:** la entrega es el **23/12** y hoy es día 17. Tres días de los seis que quedan es mucho, sobre todo si quedan HUs sin cerrar.
- **¿Lo pide el guion?** Si no lo pide, no suma nota en la v1.0 y sí añade riesgo de romper algo que ya funciona.
- **De quién es:** el código de realizar test es de HU-06 (`perezacmar25-cpu`). Por la regla 5, debería hacerlo esa persona o hacerse de acuerdo con ella.
- **Ventaja extra:** el modo inmediato guarda las respuestas en base de datos según se van dando. Eso arregla en parte el problema que os comenté de perder las respuestas al recargar la página.

**Mi recomendación:** si HU-06 está terminada y el resto de HUs van bien, se puede plantear como una HU nueva (con su issue en los dos repos). Si no, apuntadlo como mejora para después de la v1.0. Lo que no haría es hacer una versión rápida que corrija sin guardar, porque deja abierta la trampa que os he explicado.

¿En qué HU estáis ahora? ¿Y queréis que os prepare el plan por pasos para la issue?

## 🧑 David

ten en cuenta que lo hace integro la IA

## 🤖 Claude

Entonces la estimación cambia bastante. **Escribir el código deja de ser lo caro.** Lo que cuesta tiempo es todo lo que la IA no puede hacer por vosotros.

## Estimación revisada

| Parte | Tiempo aproximado |
|---|---|
| Que la IA escriba back, front, tests y `API.md` | 1–2 horas, en un par de sesiones |
| Revisarlo y entenderlo vosotros | 2–3 horas |
| Probarlo a mano, con back y front arrancados, en los dos modos | 1 hora |
| Corregir lo que salga mal, CI, revisión del compañero, merge de las dos PRs | 1–2 horas, repartidas |
| **Total** | **Medio día–1 día de una persona**, frente a los 2,5–3 días de antes |

## Lo que la IA no os quita

1. **La revisión.** Este cambio toca la lógica central de corrección, la parte que más importa que funcione el día de la entrega. Si se cuela un fallo (por ejemplo, que en modo inmediato se pueda responder dos veces o que la nota final salga mal), lo pagáis en la defensa. Merece una revisión de verdad, no un "approve" rápido.
2. **Los conflictos.** Toca ficheros de HU-06 y DTOs compartidos. Si alguien está trabajando a la vez en `realizar-test` o en `Realizacion`, os vais a pisar. Avisad antes de empezar.
3. **Defenderlo.** Exportáis las conversaciones con la IA a `ia/`, así que el profesor va a ver que lo ha hecho la IA. Lo normal es que os pregunte cómo funciona. Quien lo integre tiene que saber explicar por qué la respuesta se guarda en el momento y cómo se evita la trampa de cambiar la respuesta después de ver la corrección.
4. **La regla del `AGENTS.md`.** Ahora mismo dice "No escribas código salvo que te lo pidamos explícitamente". No es un problema: basta con pedirlo explícitamente en la tarea. Pero si el equipo ha decidido que la IA lo hace entero, conviene que estéis todos de acuerdo.

## Mi recomendación ahora

Con medio día o un día de coste, **sí es viable antes del 23/12**, con dos condiciones:
- HU-06 ya está mergeada en `develop` y funciona.
- Se hace como una HU nueva, con su issue en los dos repos y PRs separadas de lo que ya funciona. Así, si algo sale mal, se descarta sin romper la entrega.

Si queréis seguir, decidme quién se lo queda y si HU-06 está cerrada. Con eso os preparo el texto de las dos issues (back y front) con su checklist, y después hacemos la implementación.
