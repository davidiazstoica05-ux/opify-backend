# Issue #30 · Docker Compose y PostgreSQL - 18/12/2026

Conversación de trabajo del 18/12 (ordenador del instituto): revisión del PR de HU-08 del back y
pasos 1 y 3-7 de la issue #30 (back contra PostgreSQL, Dockerfile del back y del front, nginx,
`docker-compose.yml` y `.env.example`). Las preguntas del alumno van literales; las respuestas del
asistente, resumidas. El código está en los ficheros del commit.

---

**Mario:** Vale mira ya estoy en el ordenador del instituto. Nos faltaba una cosa. Se me ha asignado la issue #30. Primero vamos a mergear las pr que quedan por mergear y ya despues vamos con esa issue. Qué te parece, tú que harías?

**Asistente:** De acuerdo: primero dejar `develop` con lo terminado y crear la rama de la #30 desde ahí.
Estado: los PRs de HU-12 esperan aprobación, el back de HU-08 (#29) está sin revisar y el front de
HU-08 (#27) tiene cambios pedidos. Orden propuesto para la #30: comprobar Docker, pasos 1 y 3, luego
4-7 y la carga de datos (paso 2) al final, cuando estén mergeadas HU-11 y HU-12.

**Mario:** Si

**Asistente:** Revisa el back de HU-08 (#29): cumple la issue #11 y se junta sin conflictos. Falta
enlazar la issue (la descripción no tiene `Closes #11`). No bloqueante: un comentario anticuado sobre
la HU-02 en el controller, sin tests y detalles de formato.

**Mario:** (captura: PR aprobado, rama por detrás de `develop`)

**Asistente:** *Squash and merge* está desactivado porque la rama va por detrás: *Update branch*,
esperar el CI y mergear.

**Mario:** Antes de mergear, me ha dicho javi que tiene que hacer una cosa. Podemos hacer mientras la issue que me queda o no me lo recomiendas?

**Asistente:** Sí: los pasos 1 y 3 no dependen de los PRs pendientes. Crear la rama
`feature/30-docker-postgres` desde `develop` y configurar `core.autocrlf` en este ordenador.

**Mario:** Ya lo tengo, antes de cambiar nada, dime y explicame lo que vas a hacer

**Asistente:** Explica el paso 1 (PostgreSQL en un contenedor y el back con el perfil `prod`, sin tocar
código) y el paso 3 (`Dockerfile` en dos etapas: Maven + JDK 21 para compilar y solo JRE 21 para
ejecutar; `mvn` de la imagen en lugar de `./mvnw` por los saltos de línea de Windows; perfil y
secretos por variables, no dentro de la imagen; `.dockerignore`).

**Mario:** ahora si,

**Asistente:** Crea `Dockerfile` y `.dockerignore`.

**Mario:** no hagas nada, dime lo que vas a hacer, me lo explicas y lo haces

**Asistente:** Avisa de que ya los había creado y explica su contenido línea a línea. A partir de ahí,
cada cambio se explica antes y se espera confirmación.

**Mario:** docker version ya lo he hecho yo y si lo tengo

**Asistente:** Comandos del paso 1: `docker run` de `postgres:17` y variables de entorno en IntelliJ.

**Mario:** (error: no se puede conectar con el motor de Docker) / (`openssl` no existe en PowerShell)

**Asistente:** Hay que abrir Docker Desktop. El secreto del JWT se genera en PowerShell con
`RandomNumberGenerator`.

**Mario:** no me sale opifyAplication / (error: no encuentra `java.exe` del JDK 21) / (Main class en rojo)

**Asistente:** IntelliJ Community: configuración de tipo *Application*. El JDK 21 configurado ya no
existía (solo había un 25): descargar un JDK 21 desde *Project Structure*. Elegir el módulo `opify` en
`-cp`.

**Mario:** (log: falla la autenticación del usuario `opify` en PostgreSQL)

**Asistente:** El error sale en español: el back está hablando con otro PostgreSQL instalado en el
equipo del instituto, que ocupa el 5432. Se publica el contenedor en el 5433 y se añade `DB_URL`.

**Mario:** la url donde la poongo exactamente / vale ahora que

**Asistente:** En el campo *Environment variables*, al final, separada con `;`.

**Mario:** (log: arranca con `prod` y PostgreSQL 17) / Se han creado

**Asistente:** Paso 1 terminado: se crean las 11 tablas. Los avisos `constraint ... does not exist,
skipping` son normales la primera vez con `ddl-auto=update`. Explica `docker build` y `docker run` con
`host.docker.internal`.

**Mario:** el secreto cual es el enviroment variable entero?

**Asistente:** Solo el valor; en `docker run` cada variable va con su propio `-e`.

**Mario:** (log: la imagen arranca) / (respuesta 401 de `/tests`)

**Asistente:** Paso 3 terminado. El contenedor se ejecuta como `root`: propone un usuario sin permisos.
El secreto pegado en el chat solo vale para pruebas.

**Mario:** el 1 venga

**Asistente:** Añade `useradd --system opify` y `USER opify` al `Dockerfile`.

**Mario:** seguimos / Sí

**Asistente:** Explica y crea el front (en su repo): `Dockerfile` con Node 22 y nginx sin root,
`nginx.conf` (fallback a `index.html` y proxy de `/api/` al servicio `back` quitando el prefijo),
`.dockerignore` y `apiUrl: '/api'` en `environment.ts` (no afecta a `npm start`).

**Mario:** ya / vale si hazlo

**Asistente:** Explica y crea `docker-compose.yml` (`db` con volumen y healthcheck y sin puerto
publicado, `back` con `DB_URL` a `db:5432` y `depends_on` con `service_healthy`, `front` en
`FRONT_PORT`, 80 por defecto) y `.env.example`. El `.env` está en `.gitignore`.

**Mario:** (log: `DB_USER`, `DB_PASSWORD` y `JWT_SECRET` vacíos; PostgreSQL no arranca)

**Asistente:** Los valores se habían puesto en `.env.example` y no existía `.env`. Se renombra a `.env`
y se vuelve a crear la plantilla, para no subir secretos.

**Mario:** hazlo / ya / (captura: `localhost:8080` rechaza la conexión)

**Asistente:** Con el compose se entra por `http://localhost`: el back solo es accesible a través de nginx.

**Mario:** sale el login / si todo bien

**Asistente:** Funciona la cadena completa (navegador, nginx, back y PostgreSQL): el login responde
"usuario o contraseña incorrectos" porque la BD está vacía. Pendiente: paso 2 (carga inicial de datos)
y README. Commit de lo que ya funciona.

---

## Continuación: carga inicial de datos (paso 2) y README

**Mario:** Todavia no han mergeado

**Asistente:** Los PRs pendientes (HU-12, HU-08, HU-05 y HU-11) no cambian ninguna entidad, así que la
carga inicial se puede hacer ya. Propone una clase `CargaInicial` solo en `prod`, idempotente, con las
contraseñas en variables de entorno y los datos en un JSON aparte.

**Mario:** e json es mas seguro?

**Asistente:** En seguridad son iguales: no hay secretos en ninguno. El JSON es más corto y fácil de
revisar; Java avisa de los errores al compilar. Con el JSON, la clase valida cada pregunta al cargar y,
si algo está mal, el back no arranca.

**Mario:** mejor el json, es mas corto

**Asistente:** Comprueba en el BOE los datos dudosos (Estatuto: 109 diputados, capital y sede del TSJA,
día de Andalucía; Ley 39/2015: artículos 43.2 y 125.2). Crea `config/CargaInicial.java` y
`carga-inicial.json` (8 etiquetas, 32 preguntas de la Constitución, el Estatuto, la Ley 39/2015 y el EBEP,
y 4 tests), y añade `ADMIN_PASSWORD` y `USER_PASSWORD` a `docker-compose.yml` y `.env.example`.

**Mario:** Ponlas tu. La de user quiero que sea user1234 y la de admin admin1234

**Asistente:** Las añade al `.env` (no se sube). Son contraseñas débiles: valen para local, no para un servidor real.

**Mario:** donde pongo eso, en la terminal no puedo escribir ahora mismo en la de intellij

**Asistente:** La terminal está ocupada por `docker compose up`: Ctrl+C o abrir otra con el `+`.

**Mario:** ya lo he probado, pruebalo tu tambien

**Asistente:** Prueba en `http://localhost`: login de `admin` y `user` correctos y 401 con contraseña
mala; 4 tests, 32 preguntas y 8 etiquetas; recargar en `/app/tests` da 200; `user` hace el test de la
Constitución (nota 4, la esperada) y aparece en su historial.

**Mario:** Ya esta arrancado

**Asistente:** Tras `docker compose down` y `up`, no se duplica nada y la realización sigue en el historial.
Propone el README: sección "Arrancar con Docker", `CargaInicial` en la estructura y las variables nuevas
en "Perfil de producción".

**Mario:** hazloSi

**Asistente:** Actualiza el README y da los comandos del commit y los textos de los dos PRs.
