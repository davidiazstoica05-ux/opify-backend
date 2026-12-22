# Mejora · Continuar un test a medias con el tiempo en pausa (front #45) - 21/12/2026

Conversación de trabajo: elección de una mejora sencilla para después de la v1.0 y su desarrollo en el front.
El back no necesita cambios. Las preguntas del alumno van literales; las respuestas del asistente, resumidas.

---

**Mario:** Proponme una nueva funcionalidad sencilla

**Asistente:** Revisa los dos repos (la v1.0 está en `main`; quedan sin fusionar la búsqueda avanzada de
preguntas y la rama del Figma) y propone «Mis intentos en este test»: filtrar *Mis realizaciones* por test
con un parámetro `testId` opcional en `GET /realizaciones/mias`.

**Mario:** Otra idea

**Asistente:** Propone «Duplicar test» (ADMIN): crear una copia en borrador, útil porque un test ya realizado
no deja cambiar sus preguntas (409).

**Mario:** Seria como editar test no?

**Asistente:** Editar cambia el original y duplicar crea otro nuevo, pero reconoce que se apoya mucho en lo que
ya existe. Propone «Repasar mis fallos».

**Mario:** Pero eso ya está

**Asistente:** Es cierto: el resultado de cada test ya tiene el filtro «Fallos» con la respuesta correcta y la
explicación. Propone un ranking de usuarios por nota media.

**Mario:** Lo veo como que el usuario puede agobiarse por no entrar, no me gusta

**Asistente:** Descarta el ranking. Mirando cómo funciona un test a medias, ve que el progreso solo está en
memoria: al recargar se pierde, se empieza otra realización y la anterior se queda «En curso» sin poder
continuarla. Propone guardarlo en `localStorage`, solo con cambios en el front.

**Mario:** pasame el codigo de como quedaria antes de agregarlo

**Asistente:** Presenta una primera versión con `linkedSignal`, `computed` y una clave de `localStorage` por
usuario, probada en una copia aparte.

**Mario:** Utiliza un codigo mucho mas sencillo, no tengo tanto nivel, actua como profesor de 2DAM

**Asistente:** La rehace solo con `signal` y `localStorage`:

```ts
readonly enCurso = signal<TestEnCurso | null>(
  JSON.parse(localStorage.getItem('opify.enCurso') ?? 'null'),
);

guardarEnCurso(test: TestEnCurso | null): void {
  this.enCurso.set(test);
  localStorage.setItem('opify.enCurso', JSON.stringify(test));
}
```

Se guarda en cada cambio y no en `ngOnDestroy`, porque Angular no lo ejecuta al recargar la página. A cambio de
la sencillez, al cerrar sesión se pierde el test a medias.

**Mario:** Quiero tambien que lo de continuar test salga abajo a la derecha asi como en redondo y que salga al
lado el tiempo parado

**Asistente:** Cambia el aviso de arriba por un botón flotante. Para que el tiempo se pare, se guardan los
segundos que quedan (`segundos`) en lugar de la hora de fin (`finEn`), que se recalcula al volver. Al probarlo
en el navegador ve que el botón tapaba el paginador y añade un hueco debajo del contenido.

**Mario:** que se note que ese boton sirva para eso, que se entienda

**Asistente:** Añade al botón el texto «Continuar test», el nombre del test y «En pausa · quedan 1:29:57». Avisa
de dos límites: salir del test para el reloj (se podrían buscar las respuestas) y la duración del resultado
incluye la pausa, porque la calcula el back.

**Mario:** no entiendo que significan los atributos, actual, finEn,realizacion. No entiendo el metodo cargar, ni
el tic, ni el stringify

**Asistente:** Lo explica con un ejemplo (test de 30 minutos, tercera pregunta, quedan 20). `realizacion` es el
intento que devuelve el back; `actual`, la posición de la pregunta que se ve (empieza en 0); `finEn`, la hora en
milisegundos a la que acaba el tiempo. `cargar` prepara la pantalla tanto al empezar como al volver. `tic` se
ejecuta cada segundo, calcula lo que queda con la hora real, lo guarda y entrega el test al llegar a 0.
`JSON.stringify` convierte el objeto en texto, que es lo único que guarda `localStorage`, y `JSON.parse` hace lo
contrario.

**Mario:** El reloj se para cuando te vas del test no?

**Asistente:** Sí: `ngOnDestroy` llama a `clearInterval` y nadie descuenta más. Al recargar o cerrar la pestaña
también se para, porque la página desaparece. Si solo se cambia de pestaña, sigue corriendo.

**Mario:** Vale. Crea la issue, pon el codigo tú mismo, y pasame los comandos de commit tanto en back como en
front, hazlo en ese orden

**Asistente:** Crea la issue #45 en el front con el formato de la #34. Aplica los cambios en la rama
`feature/45-continuar-test`, creada desde `develop`: `realizacion.ts` (modelo), `realizaciones.ts` (servicio),
`realizar-test.ts` y `main-layout`, más `realizar-test.spec.ts` con tres tests (al recargar se conserva lo
marcado, el tiempo se para al salir y al entregar se borra el progreso). Pasan los 95 tests del front. En el back
solo se sube este registro.
