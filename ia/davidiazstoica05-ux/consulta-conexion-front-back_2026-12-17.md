# Consulta: conexión front-back y controller de /realizaciones

- Autor: David (`davidiazstoica05-ux`)
- Fecha: 2026-12-17
- Herramienta: Claude Code (exportación de la conversación; las salidas de las herramientas se omiten)

---

## 🧑 David

puedes dejarme claro donde se conecta el front con el back supopngo que en el servicio de angular como en cualquier api verdad?

## 🤖 Claude

Voy a buscar en el código dónde hace las llamadas HTTP el front.

<details><summary>Acciones de la IA (4)</summary>

- **Bash** `ls; grep -rlE "HttpClient" --include=*.ts . --exclude-dir=node_modules | head -30; grep -rnE "apiUrl|baseUrl|localhost:8080" --include=*.ts --exclude-dir=node_modules . | head -20`
- **Bash** `grep -rnE "@CrossOrigin|allowedOrigins|server.port|@RequestMapping" --include=*.java --include=*.properties --include=*.yml --exclude-dir=node_modules . | head -30`
- **Bash** `cat opify-frontend/src/environments/*.ts; grep -rn "cors\|allowed" optify-backend/src/main/resources/*.properties optify-backend/src/main/resources/*.yml 2>/dev/null; sed -n 1,40p opify-frontend/src/a`
- **Bash** `grep -rn "cors\|allowed" optify-backend/src/main/resources/ ; sed -n 1,45p opify-frontend/src/app/core/interceptors/jwt-interceptor.ts; grep -n "Interceptor" opify-frontend/src/app/app.config.ts`

</details>

## 🤖 Claude

Sí, el front se conecta con el back desde los servicios de Angular, con `HttpClient`, como en cualquier API REST. Estos son los puntos concretos.

## 1. La URL base del back
En [environment.development.ts](opify-frontend/src/environments/environment.development.ts) (`ng serve`) está `apiUrl: 'http://localhost:8080'`. Ahí es donde arranca Spring Boot. En producción la URL es un `TODO` (`https://api.opify.example.com`), así que falta poner la real cuando despleguéis.

## 2. Los servicios que hacen las llamadas
Todos están en `opify-frontend/src/app/core/` y usan `${environment.apiUrl}/...`:

| Servicio Angular | Ruta del back | Controller Spring |
|---|---|---|
| `auth/auth-service.ts` | `/auth` (login, register) | `AuthController` |
| `services/perfil.ts` | `/auth/me` | `PerfilController` |
| `services/tests.ts` | `/tests`, `/etiquetas` | `TestController`, `EtiquetaController` |
| `services/preguntas.ts` | `/preguntas` | `PreguntaController` |
| `services/realizaciones.ts` y `historial-realizaciones.ts` | `/realizaciones/...`, `/admin/realizaciones` | `AdminController` y el controller de realizaciones, que sirve `RealizacionService` |

## 3. El interceptor JWT
[jwt-interceptor.ts](opify-frontend/src/app/core/interceptors/jwt-interceptor.ts) está registrado en `app.config.ts` con `provideHttpClient(withInterceptors([jwtInterceptor]))`. Hace dos cosas con cada petición a vuestra API:
- Añade la cabecera `Authorization: Bearer <token>`.
- Si el back responde 401, cierra sesión y manda a `/login`. El 401 de `/auth/login` queda fuera, porque significa credenciales incorrectas.

## 4. CORS, en el lado del back
Como el front corre en `localhost:4200` y el back en `8080`, el navegador exige CORS. Se configura en [SecurityConfig.java](optify-backend/src/main/java/com/salesianostriana/dam/opify/security/SecurityConfig.java#L98) con `opify.cors.allowed-origins`. Vale `http://localhost:4200` en `application.properties`. En prod se lee de la variable de entorno `CORS_ORIGINS`.

## Al desplegar
Hay que cambiar dos cosas, y las dos tienen que coincidir:
- `apiUrl` en `environment.ts`.
- `CORS_ORIGINS` en el back, con el dominio donde sirváis el front.

No he visto qué controller sirve `/realizaciones`. Solo he buscado los `@RequestMapping` a nivel de clase, y ese controller no me ha salido. Es posible que use rutas completas en cada método.

## 🧑 David

donde has estado trabajando?

## 🤖 Claude

Solo he leído, no he modificado nada. Todo fue de lectura, con `grep`, `cat` y `sed`, y no hay ediciones ni archivos nuevos.

Esto es lo que miré, todo dentro de `/home/daviddiaz/Proyectos/repo-proyectos`:

- **Front (`opify-frontend/`)**
  - Busqué `HttpClient` y `apiUrl` en los `.ts`, lo que me llevó a los servicios de `src/app/core/services/` y `core/auth/`.
  - Leí los dos archivos de `src/environments/`.
  - Leí [jwt-interceptor.ts](opify-frontend/src/app/core/interceptors/jwt-interceptor.ts) y la línea del interceptor en `app.config.ts`.
- **Back (`optify-backend/`)**
  - Busqué `@RequestMapping`, `@CrossOrigin` y `allowedOrigins` en los `.java`.
  - Miré `application.properties` y `application-prod.properties` para ver la configuración de CORS.

No abrí [SecurityConfig.java](optify-backend/src/main/java/com/salesianostriana/dam/opify/security/SecurityConfig.java) entero. Solo vi, por el `grep`, la línea 98 donde se asigna `allowedOrigins`. Tampoco abrí `RealizacionService.java`, que es el archivo que tenías abierto en el IDE al empezar.

## 🧑 David

mira qué controller sirve /realizaciones

<details><summary>Acciones de la IA (1)</summary>

- **Bash** `cd /home/daviddiaz/Proyectos/repo-proyectos/optify-backend && grep -rn "realizaciones" --include=*.java src/main | head -20`

</details>

## 🤖 Claude

Hay dos controllers, y los dos usan rutas completas en cada método, sin `@RequestMapping` a nivel de clase. Por eso mi `grep` anterior no los encontró.

**[RealizacionController](optify-backend/src/main/java/com/salesianostriana/dam/opify/controller/RealizacionController.java)**, que usa `RealizacionService`:
- `POST /tests/{testId}/realizaciones` (línea 20) empieza una realización.
- `POST /realizaciones/{id}/finalizar` (línea 27) la finaliza.
- `GET /realizaciones/{id}` (línea 34) la consulta.

**[RealizacionHistorialController](optify-backend/src/main/java/com/salesianostriana/dam/opify/controller/RealizacionHistorialController.java)**, que usa `RealizacionHistorialService`:
- `GET /realizaciones/mias` (línea 34) es el historial del usuario. Acepta paginación.
- `DELETE /realizaciones/{id}` (línea 42) lo puede borrar el dueño o un ADMIN.
- `GET /admin/realizaciones` (línea 50) es el listado de admin. Admite los filtros opcionales `usuarioId` y `testId`.

En el front, `historial-realizaciones.ts` llama a los tres endpoints de `RealizacionHistorialController`. `realizaciones.ts` llama a los de `RealizacionController`.

No he comprobado que el front use exactamente los mismos verbos y rutas que el back. Solo he cruzado los nombres de las rutas.
