# Informe de análisis de mercado y referentes de diseño (CE3.1)

**Proyecto:** Opify, aplicación web para preparar tests de oposiciones de la Junta de Andalucía
**Fecha:** 22 de diciembre de 2026
**Equipo:** Raúl Ramírez, Mario Pérez, David Díaz y Javier Molina

## 1. Objetivo y método

Este informe estudia aplicaciones del mercado parecidas a Opify para responder a tres preguntas:

1. ¿Qué ofrecen las aplicaciones de test a una persona que prepara un examen oficial?
2. ¿Qué cubre ya la versión 1.0 de Opify y qué le falta?
3. ¿Qué mejoras conviene llevar a las siguientes versiones?

Se han elegido cinco aplicaciones de dos grupos. Tres son de **oposiciones**, el mismo sector que Opify. Dos son de **autoescuela**, un sector distinto con la misma mecánica: un examen oficial tipo test que se prepara repitiendo preguntas.

El estudio se basa en información pública: fichas de App Store, webs oficiales y páginas de ayuda, enlazadas en el apartado 8. Refleja lo que cada empresa declara, no una prueba de uso. En las tablas, "no consta" significa que la fuente consultada no lo menciona, no que la aplicación no lo tenga.

**Cuándo se hizo.** La primera referencia del equipo fueron las aplicaciones genéricas de test de autoescuela: en la reunión del 15/12, Raúl propuso crear tests con las preguntas falladas siguiendo ese formato. La comparación detallada de este informe se completó el 22/12/2026, con la versión 1.0 ya desarrollada. Por eso sirve para evaluar la aplicación y orientar las siguientes versiones, y no se presenta como origen de las funciones que ya existían.

## 2. Aplicaciones de oposiciones

### 2.1 OpositaTest

Es una plataforma de test para muchas oposiciones, con web y aplicación móvil. En App Store tiene un 4,7 sobre 5 con unas 4.400 valoraciones [1].

- **Funciones:** test por materias y temas, de preguntas falladas o en blanco, simulacros y exámenes oficiales. Las respuestas están justificadas y hay seguimiento de resultados, retos con otros opositores y configuraciones favoritas [1].
- **Repaso de errores:** el usuario crea un test solo con sus preguntas falladas o en blanco y elige número de preguntas, materias y temas [2].
- **Precio:** 15,99 € al mes; 11,99 € al mes en el plan semestral y 7,99 € al mes en el anual, ambos en un pago único. El registro es gratuito y da acceso a algunos test [3].
- **Lo que aporta a Opify:** el error se convierte en material de estudio, porque se puede volver a practicar justo lo que se ha fallado.

### 2.2 ADAMS Test

Es la herramienta de test de la academia ADAMS y la referencia más cercana a Opify, porque tiene productos específicos para la Junta de Andalucía. El de Auxiliares Administrativos anuncia 3.713 preguntas [4].

- **Funciones:** test personalizado, de refuerzo, _focus test_ y simulacros adaptados en duración y forma al examen. Las respuestas están justificadas y se puede consultar la evolución y compararla con la de otros opositores [4].
- **Precio:** 19,99 € por un mes, 54,99 € por seis y 75,99 € por doce, sin renovación automática [4].
- **Lo que aporta a Opify:** el simulacro reproduce las condiciones reales. Según ADAMS, en la convocatoria anterior de Auxiliares cada error restaba un tercio del valor de un acierto [4]. Opify permite configurar esa misma penalización en cada test.

### 2.3 TestOpos Auxiliar Administrativo del Estado

Es una aplicación pequeña, centrada en una sola oposición. Su última versión es de julio de 2019 y tiene un 2,2 sobre 5, con solo 6 valoraciones [5].

- **Funciones:** 7.500 preguntas, 36 exámenes oficiales, dos modos (respuesta instantánea o examen), estadísticas y opción de impugnar una pregunta [5].
- **Precio:** gratuita, con una versión completa de 1,99 € [5].
- **Lo que aporta a Opify:** los dos modos separan aprender de examinarse. También muestra un riesgo del sector: un banco de preguntas necesita mantenimiento, porque la legislación cambia.

## 3. Aplicaciones de autoescuela

### 3.1 TodoTest

Prepara el examen teórico de conducir. Tiene un 4,8 sobre 5 con unas 36.000 valoraciones, la cifra más alta de las cinco [6].

- **Funciones:** exámenes de práctica, test por temas, modo de estudio con explicación tras cada respuesta y registro de preguntas falladas [6].
- **Precio:** gratuita, con paquetes de pago. Los del permiso B van de 2,99 € a 29,99 € [6].
- **Lo que aporta a Opify:** la explicación aparece justo después de responder, cuando el usuario aún recuerda por qué eligió esa opción.

### 3.2 Autoescuela Móvil

También prepara el examen de la DGT. Tiene un 4,7 sobre 5 con unas 9.300 valoraciones [7].

- **Funciones:** más de 5.000 preguntas, simulador de examen con revisión de errores, test por temas y estadísticas por pregunta. Un algoritmo elige las preguntas según los resultados anteriores [7].
- **Precio:** gratuita con anuncios; quitarlos cuesta 5,99 € [7].
- **Lo que aporta a Opify:** los datos del usuario sirven para decidir qué practicar después, además de para mostrar gráficas.

## 4. Comparativa con Opify

| Función                        | OpositaTest              | ADAMS Test       | TestOpos        | TodoTest           | Autoescuela Móvil    | Opify v1.0                     |
| ------------------------------ | ------------------------ | ---------------- | --------------- | ------------------ | -------------------- | ------------------------------ |
| Simulacro o examen             | Sí                       | Sí               | Sí              | Sí                 | Sí                   | Sí, con tiempo límite opcional |
| Respuestas explicadas          | Sí                       | Sí               | No consta       | Sí                 | En parte (A1/A2 y B) | Sí, en el resultado            |
| Corrección al responder        | No consta                | No consta        | Sí              | Sí                 | No consta            | No                             |
| Test con preguntas falladas    | Sí                       | Test de refuerzo | No consta       | Registro de fallos | Selección automática | No; señala tests a reforzar    |
| Estadísticas o progreso        | Sí                       | Sí               | Sí              | No consta          | Sí                   | Sí, con gráficas y filtros     |
| Favoritos                      | Sí                       | No consta        | No consta       | No consta          | No consta            | Sí                             |
| Comparación con otros usuarios | Retos                    | Sí               | No consta       | No consta          | No consta            | No                             |
| Aplicación móvil               | Sí                       | No consta        | Sí              | Sí                 | Sí                   | No, web de escritorio          |
| Precio                         | Desde 7,99 €/mes (anual) | Desde 19,99 €    | Gratis o 1,99 € | Gratis y paquetes  | Gratis o 5,99 €      | Proyecto educativo             |

### Lo que se desprende de la comparación

- **El simulacro es la base del sector.** Aparece en las cinco aplicaciones y Opify lo cubre.
- **Repasar los fallos es la mayor carencia de Opify.** Cuatro de las cinco ofrecen alguna forma de practicar sobre los errores. Opify permite filtrar los fallos en el resultado y señala los tests con peor nota, pero no crea un test nuevo con esas preguntas.
- **Aprender y examinarse son dos usos distintos.** TestOpos y TodoTest ofrecen un modo con respuesta inmediata. Opify corrige al terminar.
- **El contenido pesa tanto como la aplicación.** Las tres que publican su número de preguntas tienen miles. Opify no puede competir en cantidad, así que le conviene facilitar que el administrador amplíe y organice el banco.

## 5. Conclusiones aplicadas a Opify

### Lo que la versión 1.0 ya resuelve

- **Realización de tests** con tiempo límite opcional y penalización por fallo configurable: ninguna, un cuarto, un tercio o la mitad.
- **Resultado detallado**, con cada respuesta corregida, su explicación y un filtro de fallos y preguntas en blanco.
- **Estadísticas** de evolución de la nota, porcentaje de aciertos por etiqueta y tests a reforzar.
- **Favoritos** e historial de realizaciones.
- **Banco de preguntas reutilizable:** una pregunta puede estar en varios tests y valer distinto en cada uno.

### Propuestas para las siguientes versiones

| Prioridad | Propuesta                                | Origen                    | Referente                                           | Motivo                                                                                |
| --------- | ---------------------------------------- | ------------------------- | --------------------------------------------------- | ------------------------------------------------------------------------------------- |
| 1         | Crear un test con las preguntas falladas | Raúl, reunión del 15/12   | Autoescuela, OpositaTest                            | Es la carencia más clara, y Opify ya guarda qué respondió el usuario en cada pregunta |
| 2         | Elegir entre modo examen y modo test     | Javier, reunión del 16/12 | TestOpos, TodoTest                                  | Separa practicar de examinarse; ya hay una tarea abierta en el repositorio            |
| 3         | Racha y objetivo diario                  | David, reunión del 16/12  | OpositaTest (objetivos semanales y práctica diaria) | Motiva a practicar con constancia; ninguna de las cinco menciona rachas               |
| 4         | Cliente móvil                            | Guion del proyecto        | Cuatro de las cinco                                 | El guion ya lo prevé para versiones posteriores                                       |
| 5         | Avisar de errores en una pregunta        | Este informe              | OpositaTest, TestOpos                               | Ayuda a mantener el banco al día                                                      |

El orden de prioridad es una recomendación de este informe. Las propuestas y los acuerdos del equipo están en el acta de reuniones.

## 6. Referente visual: la paleta de la Junta de Andalucía

Opify toma como referencia los colores del Manual de Identidad Corporativa de la Junta de Andalucía [8], porque su público prepara oposiciones de esa administración. Solo se usa la gama de colores, no el escudo ni los logotipos: Opify es un proyecto educativo sin relación oficial con la Junta.

| Color                             | Código    | Uso en Opify                                 | Origen |
| --------------------------------- | --------- | -------------------------------------------- | ------ |
| Verde principal (Pantone 356 C)   | `#007932` | Botones principales, enlaces y página activa | Manual |
| Verde secundario (Pantone 7740 C) | `#368F3F` | Logotipo e indicadores de acierto            | Manual |
| Negro corporativo                 | `#2E2925` | Textos y menú lateral                        | Manual |
| Blanco                            | `#FFFFFF` | Tarjetas, tablas y formularios               | Equipo |
| Gris claro                        | `#F4F5F4` | Fondo de página                              | Equipo |
| Rojo                              | `#D92D20` | Errores y borrado                            | Equipo |

El rojo no sale de la paleta corporativa. Se mantuvo porque el usuario debe distinguir al momento un acierto de un fallo.

**Contraste.** Se ha calculado con la fórmula de las WCAG, cuyo nivel AA exige 4,5:1 en texto normal y 3:1 en texto grande [9].

| Combinación                              | Contraste | ¿Cumple AA en texto normal? |
| ---------------------------------------- | --------- | --------------------------- |
| Texto negro corporativo sobre blanco     | 14,38:1   | Sí                          |
| Texto negro corporativo sobre gris claro | 13,16:1   | Sí                          |
| Texto blanco sobre verde principal       | 5,55:1    | Sí                          |
| Verde secundario sobre blanco            | 4,07:1    | No, solo en texto grande    |

La paleta funciona en botones y textos. Queda una mejora pendiente: reservar el verde secundario para iconos, barras y texto grande, y usar el verde principal en los textos pequeños.

## 7. Herramientas de inteligencia artificial utilizadas

| Herramienta                                | Para qué se usó                                                                                                      | Papel del equipo                                                                                                                               |
| ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| **Claude** (diseño, desde el 14/12)        | Crear en Figma las pantallas del prototipo y aplicar la paleta                                                       | Aportó los requisitos, las entidades de partida y el manual de color, y pidió cambios como los favoritos o los filtros de la gráfica de inicio |
| **Claude** (modelo de datos, 14/12)        | Proponer y crear la base de entidades y relaciones                                                                   | Revisó el resultado y pidió cambios, como renombrar `Respuesta` a `Opcion`                                                                     |
| **ChatGPT** (análisis de mercado)          | Apoyo en el análisis de mercado                                                                                      | Consultó la herramienta y aportó el borrador del informe                                                                                       |
| **Claude** (ampliación del informe, 22/12) | Buscar las fuentes, comparar las aplicaciones, calcular los contrastes y redactar a partir de un borrador del equipo | Aportó el borrador y el contenido del acta                                                                                                     |

**Qué aportó cada herramienta.** ChatGPT sirvió de apoyo en el análisis de mercado. Claude podía trabajar directamente sobre el archivo de Figma y los repositorios, y consultar páginas web citando la fuente.

**Trazabilidad.** El directorio `ia/` de los repositorios está previsto para las conversaciones con la IA, con una carpeta por alumno y el nombre `tarea_fecha` (CE3.5).

### Cómo se pasó del diseño a los datos

El 14/12 se partió de una lista inicial de entidades y campos. Con ella se creó el prototipo en Figma, y de sus pantallas se dedujo el modelo de datos definitivo. Este orden permitió comprobar que cada campo tenía un sitio en la interfaz. Un ejemplo es la puntuación, que se guarda en la relación entre test y pregunta porque una misma pregunta puede valer distinto en cada test.

## 8. Fuentes

Las valoraciones y los precios cambian con el tiempo. Se indica la fecha de la copia de cada página que se consultó.

1. OpositaTest en App Store (21/12/2026): <https://apps.apple.com/es/app/opositatest-test-oposiciones/id1182367247>
2. Ayuda de OpositaTest, test de refuerzo (22/12/2026): <https://soporte.opositatest.com/hc/es/articles/17522607435921-Configurar-test-de-refuerzo-de-preguntas-falladas-o-en-blanco>
3. Precios de OpositaTest (22/12/2026): <https://blog.opositatest.com/cuanto-cuesta-opositatest-precio-test-oposiciones>
4. ADAMS Test, Auxiliares Administrativos de la Junta de Andalucía (22/12/2026): <https://www.adams.es/producto/adams-test/oposiciones/test-auxiliares-administrativos-junta-de-andalucia-193/>
5. TestOpos en App Store (17/11/2026): <https://apps.apple.com/es/app/testopos-auxiliar-admon-estado/id1006565579>
6. TodoTest en App Store (05/12/2026): <https://apps.apple.com/es/app/id488225258>
7. Autoescuela Móvil en App Store (26/11/2026): <https://apps.apple.com/es/app/autoescuela-m%C3%B3vil-test-dgt/id577189421>
8. Manual de Identidad Corporativa de la Junta de Andalucía, apartado 1.4, "Colores corporativos": <https://www.juntadeandalucia.es/identidad>
9. W3C, WCAG 2.2, contraste mínimo: <https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html>
