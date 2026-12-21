# HU-09 · Username inmutable en la gestión de usuarios — 21/12/2026

Conversación de trabajo para cerrar la revisión del último commit de la HU-09 (`f27e48c`, `updatable = false`
en `username`) y dejar listas las PR #36 (back) y #35 (front).
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** por que no me deja ejecutar el proyecto

**Asistente:** Revisa el estado de los dos repos y las carpetas locales. La configuración del back (perfil
`dev` con H2, solo pide JDK 21) y el front (`develop`, solo `"analytics": false` en `angular.json`) están bien;
no puede reproducir el fallo sin el mensaje de error. Avisa de que el remoto local del back apunta a
`optify-backend.git` en vez de `opify-backend.git`. Pide el comando y las últimas líneas del error.

**Mario:**

> # Revisión del último commit de la HU-09 · 2026-12-21
>
> (Resumen de una revisión anterior: el commit `f27e48c` está a medias. `UsuarioService.actualizar` sigue
> leyendo, validando y asignando el username, así que el PUT devuelve 200 con el username nuevo mientras en
> la BD sigue el viejo. `UsuarioRequest` lo exige en el PUT, `API.md` no dice que no se cambia y el A16 del
> front deja editarlo. No hay tests de `/usuarios`. Menores: espacio tras la coma y PR #36 por detrás de
> `develop`. Pendiente decidir si el username es inmutable.)
>
> Hay que corregir esos errores. Corrigelos y cuando acabes, me dices los comandos de commit y push necesarios para mergear la pr

**Asistente:** Toma el username como inmutable (es el `sub` del JWT y el commit ya lo decidía) y corrige:

Back (`feature/HU-09-gestion-usuarios`):
- `UsuarioService.actualizar`: deja de leer, comprobar y asignar el username; se ignora el del request.
- `UsuarioService.crear`: 400 si falta el username (como con la contraseña).
- `UsuarioRequest`: `username` sin `@NotBlank` (solo `@Size`), porque al editar ya no hace falta.
- `UsuarioRepository`: fuera `existsByUsernameAndIdNot`, que ya no se usa.
- `Usuario`: espacio tras la coma en `@Column`.
- `docs/API.md`: el PUT indica que el username se ignora y el POST da 400 sin username; arregla las celdas
  duplicadas de las filas A14 y A15.
- Test nuevo `UsuarioControllerTests`: el PUT con otro username devuelve y guarda el original, y el POST sin
  username da 400.

Front (`feature/HU-09-gestion-usuarios`):
- `formulario-usuario.ts`: en modo edición deshabilita el campo `username`.
- `core/models/usuario.ts`: comentario de `UsuarioRequest` actualizado.

El front compila y pasa sus 86 tests. El back no se ha podido compilar desde el entorno del asistente (sin
acceso a Maven Central): hay que pasar `mvnw.cmd verify` antes de subir.
