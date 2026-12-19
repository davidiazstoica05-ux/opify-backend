# Issue #30 · BD limpia en `prod` - 18/12/2026

Conversación con Claude Code para corregir la PR #33. Resumen de peticiones, respuestas y decisiones.

---

**David:** (pega el prompt del cambio) El guion pide que `prod` tenga una BD limpia y persistente, y la PR carga
datos de prueba. Separar el bootstrap del admin (siempre) de los datos de demo (opcionales, desactivados), con
un bean condicionado por propiedad, las dos cargas idempotentes, actualizar compose, `.env.example` y README,
verificar, hacer commit y push y redactar la respuesta a la review. Primero explicar y proponer un plan, sin
editar nada hasta aprobarlo.

**Asistente:** Revisa la rama y explica el problema: `prod` cumple la persistencia, pero no la limpieza. El
admin sí se justifica porque el registro solo crea usuarios USER. Propone `CargaInicial` (solo admin,
`@Order(1)`) y `CargaDemo` (`@ConditionalOnProperty`, `@Order(2)`). Avisa de lo que no encaja:

- Con Docker, una variable que falta llega como cadena vacía y `ADMIN_PASSWORD` no sería obligatoria.
- Activar la demo en una BD en uso podría chocar con las restricciones `unique`.
- Hay que añadir un método a `UsuarioRepository`, que es compartido.
- `.env.example` estaba borrado en la copia local; el log de Mario ya existía; GitHub no respondía y no había
  JDK 21.
- `docker compose down -v` borraría los datos que ya había en este equipo.

**David:** ¿La carga inicial se ejecuta en `dev` y la demo en `prod`? Soy David.

**Asistente:** No: las dos son solo de `prod`. En `dev` sigue `DataSeed`. `CargaInicial` crea siempre el admin y
`CargaDemo` solo con `CARGA_DEMO=true`. El log va en la carpeta de David.

**David:** Adelante con el plan.

**Asistente:** Implementa los pasos:

- `findFirstByRolOrderByIdAsc` en `UsuarioRepository`.
- `CargaInicial` solo crea el admin; la demo pasa a `CargaDemo`, que reutiliza usuarios y etiquetas existentes.
- `opify.carga-demo=${CARGA_DEMO:false}`; contraseña de admin obligatoria en compose y rechazo de contraseñas
  vacías.
- `.env.example` y README actualizados.

Verificación: `./mvnw -B verify` en verde (28 tests, con JDK 25 compilando a Java 21). En Docker, en un proyecto
aparte para no borrar datos: demo desactivada y sin `USER_PASSWORD`, 1 usuario y 0 preguntas; demo activada,
3 usuarios y 32 preguntas; al reiniciar no se duplica nada.

**Decisiones:** datos de demo desactivados por defecto; el admin se considera arranque mínimo; volver a
`CARGA_DEMO=false` no borra lo ya cargado; `AGENTS.md` no se toca en esta PR.
