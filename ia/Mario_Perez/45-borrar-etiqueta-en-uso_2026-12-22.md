# Correcciones tras la v1.0 · Etiquetas en uso (back #45) y test a medias por usuario (front #48) - 22/12/2026

Conversación de trabajo: reparto de varias correcciones en issues y desarrollo de las dos primeras.
Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** Tenemos que corregir unas cosas: icono pausa para continuar el test. Modal de cerrar sesion. Modal de
continuar test y al guardar y salir del test. Cuando entro a admin, me salen las cosas de alguien que por ejemplo a
dejado un test abierto, eso no deberia de pasar. Poner iconos en algunas funcionalidades. Una etiqueta deberia de
poder borrarse aunque esté en un test

Cada cosa iene que ser en un refactor. como lo hacemos

**Asistente:** Revisa los dos repos y propone 5 ramas cortas, una PR por rama, después de fusionar la PR #46. Avisa de
que varias no son refactors porque cambian el comportamiento, y de que el back tampoco deja borrar una etiqueta que
esté en alguna pregunta (regla de la #37).

**Mario:** crearias diferentes issues?

**Asistente:** Sí, una por rama, porque cada PR tiene que cerrar la suya. Propone juntar las dos de iconos.

**Mario:** crealas

**Asistente:** Crea en el front la #48 (test a medias de otro usuario), la #49 (texto del modal de etiquetas), la #50
(modales) y la #51 (iconos), y en el back la #45 (borrar una etiqueta en uso).

**Mario:** Empieza a hacer lo que te he pedido cambiar

**Asistente:** Hace la #48 y la #45, que van en repos distintos.

*Front #48.* El test a medias se guardaba sin decir de quién era. Ahora lleva `usuarioId` y solo lo ve su dueño. Ya no
hace falta borrarlo al cerrar sesión:

```ts
readonly enCurso = computed(() => {
  const test = this.guardado();
  return test?.usuarioId === this.auth.usuario()?.id ? test : null;
});
```

*Back #45.* En vez de responder 409, la etiqueta se quita de sus tests y preguntas y después se borra. Se incluyen las
preguntas porque casi todas las etiquetas del `DataSeed` están en alguna y seguirían sin poder borrarse:

```java
Set.copyOf(etiqueta.getTests()).forEach(test -> test.removeEtiqueta(etiqueta));
preguntaRepository.findByEtiquetasId(id).forEach(p -> p.getEtiquetas().remove(etiqueta));
etiquetaRepository.delete(etiqueta);
```

Añade un test en cada repo y actualiza `docs/API.md`. Pasan los 96 tests del front y los 62 del back.

---

## Continuación: texto del modal de etiquetas (front #49), modales (front #50) e iconos (front #51)

**Mario:** listame las cosas que has cambiado, funcionalidades en general

**Asistente:** Resume lo hecho en la #48 y la #45 y lo que falta: el texto del modal de etiquetas, los modales y los
iconos.

**Mario:** y los iconos de pausa y eso por que no lo haces

**Asistente:** Estaba esperando al commit de la #48 para no mezclar ramas en la misma carpeta, pero no hacía falta: cada
issue toca archivos distintos si el icono de pausa se hace en la #50. Hace todo lo pendiente.

*Front #49.* El modal de borrar una etiqueta avisa de que se quitará de los tests y preguntas que la tengan.

*Front #50.* Modales al cerrar sesión, al continuar un test y al guardar y salir, con el `ConfirmarBorrado` que ya
existía y `peligro: false`. Si se entra en un test con otro a medias, pregunta cuál hacer, como pidió David en la PR #46:

```ts
if (!guardado) {
  this.empezar(testId);
} else if (guardado.realizacion.testId === testId) {
  this.retomar(guardado);
} else {
  this.elegir(testId, guardado);
}
```

Añade el icono de pausa junto a «En pausa · quedan…».

*Front #51.* Iconos en los botones de las pantallas que no tenían, con el mismo icono para la misma acción.

Prueba los modales en el navegador con una API simulada. Pasan los 111 tests del front, ya con `develop` incluido.
