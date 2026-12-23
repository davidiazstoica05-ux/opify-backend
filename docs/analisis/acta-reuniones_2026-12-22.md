# Acta de reuniones de equipo (CE3.1)

**Proyecto:** Opify
**Equipo:** Raúl Ramírez Domínguez, Mario Pérez Acosta, David Díaz Stoica y Javier Molina Hernández
**Periodo:** del 14 al 22 de diciembre de 2026
**Redacción:** 22/12/2026, a partir de las notas de David Díaz

Los apartados "Situación del proyecto" salen del historial de los repositorios. Sirven de contexto y no recogen lo que se dijo en cada reunión.

## Resumen

| Fecha                     | Tipo            | Asistentes     | Tema principal                                       |
| ------------------------- | --------------- | -------------- | ---------------------------------------------------- |
| Lunes 14/12               | Reunión inicial | Los cuatro     | Modelo de datos, paleta, repositorios y reparto      |
| Martes 15/12              | Seguimiento     | Los cuatro     | Funciones base para el viernes y primeras propuestas |
| Miércoles 16/12           | Seguimiento     | David y Javier | Tareas pendientes, propuestas personales y diseño    |
| Jueves 17/12              | Daily           | Los cuatro     | Puesta al día                                        |
| Sábado 19 y domingo 20/12 | Sin reunión     | –              | –                                                    |
| Lunes 21/12               | Seguimiento     | David y Mario  | Últimos retoques del proyecto                        |
| Martes 22/12              | Sin reunión     | –              | –                                                    |

---

## Lunes 14 de diciembre · Reunión inicial

**Asistentes:** los cuatro miembros

- **Primera sesión:** 13:30 – 14:30
- **Segunda sesión:** 17:00 – 17:30, por videollamada

El orden del día, el desarrollo y los acuerdos recogen las dos sesiones en conjunto.

### Orden del día

1. Definición y validación del modelo de datos inicial.
2. Referentes visuales y paleta de colores.
3. Prototipo de pantallas en Figma.
4. Organización de los repositorios y reparto inicial de tareas.

### Desarrollo

- **Modelo de datos:** se analizaron las entidades principales, sus atributos y las relaciones necesarias para cubrir los requisitos del guion y se propusieron algunas más
- **Paleta:** con apoyo de herramientas de IA, el equipo acordó inspirarse en los colores de la Junta de Andalucía (verdes institucionales con blancos y grises neutros) por su claridad y contraste.
- **Prototipo:** se trató la relación entre las entidades y las pantallas de Figma. La primera versión del prototipo se había creado ese mismo día con Claude, a partir de los requisitos y las entidades que aportó el equipo.
- **Repositorios:** se decidió crear los repositorios con un proyecto base mínimo, para que cada miembro pudiera trabajar lo más aislado posible del resto. También se definió la estructura de carpetas necesaria para la evaluación.

### Acuerdos

1. **Modelo de datos:** validar la versión inicial del modelo como base para el desarrollo.
2. **Identidad visual:** usar la paleta inspirada en la Junta de Andalucía en toda la aplicación.
3. **Repositorios:** crear los repositorios con un proyecto base mínimo, para reducir las dependencias entre compañeros. Se crearon esa misma tarde, uno para el backend y otro para el frontend.
4. **Evidencias de IA:** guardar el análisis en una carpeta `análisis` y las conversaciones con la IA en `ia/`, con una subcarpeta por alumno y el formato `tarea_fecha`.

---

## Martes 15 de diciembre · Seguimiento

**Hora:** 16:30 – 17:00 · **Medio:** videollamada · **Asistentes:** los cuatro miembros

### Orden del día

1. Sincronizar el trabajo del equipo.
2. Terminar las funciones base antes del viernes 18.
3. Proponer funciones para después del producto mínimo viable (MVP).
4. Ponerse al día con las tareas de cada uno.

### Propuestas

- **Raúl:** crear tests con las preguntas falladas, al estilo de las aplicaciones de autoescuela.
- **David:** añadir una función que incorpore una consulta programática.

### Acuerdos

1. **Prioridad:** las funciones base debían estar terminadas el viernes 18 sin falta.
2. **Propuestas:** se dejan para después del MVP.

---

## Miércoles 16 de diciembre · Seguimiento

**Hora:** 16:30 – 17:00 · **Medio:** videollamada · **Asistentes:** David Díaz y Javier Molina

### Orden del día

1. Organización y tareas pendientes de cada uno.
2. Propuestas de funciones personales.
3. Cambiar el diseño para que la aplicación no resulte tan básica como otras.

### Propuestas

- **David:** racha y objetivo diario. El inicio mostraría un mensaje como "Llevas 5 días seguidos practicando" y una meta de preguntas al día. Se calcularía con las fechas de las realizaciones, motiva al usuario y luce en la demostración.
- **Javier:** modo test, con la opción de ver la solución al momento o al final.
- **Raúl** (no asistió): se retomó su propuesta del día 15 de crear tests con las preguntas falladas.

### Acuerdos

El cambio de diseño se debatió. Las notas no recogen una decisión al respecto.

---

## Jueves 17 de diciembre · Daily

**Asistentes:** los cuatro miembros

Reunión breve en la que el equipo se puso al día de cómo iba cada tarea. Al ser un daily informal, las notas no recogen la hora ni el medio.

**Situación del proyecto ese día:** se integraron el inicio de sesión y el perfil (David), la realización de tests (Mario), el historial (Javier) y el catálogo (Raúl).

---

## Sábado 19 y domingo 20 de diciembre · Sin reunión

El equipo no tuvo tiempo de reunirse durante el fin de semana.

**Situación del proyecto esos días:** hubo avances individuales. El sábado se integró la gestión de etiquetas y se retocó la de usuarios. El domingo se preparó el filtro del catálogo por tamaño del test.

---

## Martes 22 de diciembre · Sin reunión

**Situación del proyecto ese día:** se integraron la búsqueda avanzada del banco de preguntas, la opción de continuar un test a medias y varias correcciones de la interfaz.

---

## Seguimiento de las propuestas

Estado a 22/12/2026, según los repositorios:

| Propuesta                       | De quién | Relación con el análisis de mercado                               | Estado                                            |
| ------------------------------- | -------- | ----------------------------------------------------------------- | ------------------------------------------------- |
| Test con las preguntas falladas | Raúl     | Formato de las apps de autoescuela; OpositaTest también lo ofrece | Pendiente                                         |
| Consulta programática           | David    | –                                                                 | Hecha: búsqueda avanzada del banco de preguntas   |
| Modo test o modo examen         | Javier   | TestOpos y TodoTest ofrecen respuesta inmediata                   | Pendiente, con tarea creada (back #44, front #47) |
| Racha y objetivo diario         | David    | OpositaTest tiene objetivos semanales y práctica diaria           | Pendiente                                         |

La columna de relación procede del informe de análisis de mercado, completado el 22/12. En las reuniones solo consta la referencia a las aplicaciones de autoescuela.
