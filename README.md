# Opify · API REST

API de **Opify**, la aplicación web para preparar oposiciones de la Junta de Andalucía haciendo tests.
Proyecto interdisciplinar de 2º DAM (Salesianos Triana). El front está en
[`opify-frontend`](https://github.com/davidiazstoica05-ux/opify-frontend).

- **USER**: busca y hace tests, ve su resultado y su historial, marca favoritos, ve sus estadísticas y gestiona su perfil.
- **ADMIN**: CRUD de tests, preguntas (banco reutilizable), etiquetas y usuarios, y ve o borra todas las realizaciones.

## Stack

- Java 21 · Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation) · Lombok
- Spring Security con JWT (stateless) · roles `USER` y `ADMIN`
- H2 en memoria (perfil `dev`) · PostgreSQL 17 (perfil `prod`)
- Docker Compose para levantar la app completa (PostgreSQL + API + front con nginx)

## Dos entornos: ¿cuál uso?

Opify se puede arrancar de dos formas. **Si solo quieres probar la app, usa Producción con Docker**: un comando
y tienes todo (BD, API y web) en `http://localhost`.

| | **Desarrollo** (`dev`) | **Producción** (`prod`) |
|---|---|---|
| Para qué | Programar y depurar | Probar o enseñar la app completa como se entrega |
| Cómo se arranca | `./mvnw spring-boot:run` (back) + `npm start` (front) | `docker compose up --build` |
| Necesitas | JDK 21 y Node 22+ | Docker Desktop |
| Base de datos | H2 **en memoria**: se borra al parar | PostgreSQL en un volumen de Docker: **los datos se conservan** |
| Datos al arrancar | Siempre los mismos datos de prueba (`DataSeed`) | BD limpia, solo con `admin` (y datos de demo si los activas) |
| Usuarios | `admin` / `admin1234`, `user` / `user1234`, `lucia` / `lucia1234` | `admin` con la contraseña que pongas en el `.env` |
| Secretos | Ninguno: ya vienen para desarrollo | `.env` con contraseñas y secreto JWT (obligatorio) |
| Dónde se abre | Web en `http://localhost:4200`, API en `http://localhost:8080` | Todo en `http://localhost` (API en `http://localhost/api`) |

El perfil por defecto es `dev` (`spring.profiles.default=dev` en `application.properties`), así que si no dices
nada el back arranca en desarrollo.

---

## Entorno de desarrollo (H2)

### Requisitos

- **JDK 21**. No hace falta instalar Maven: el proyecto trae el wrapper (`mvnw`).
- Para usar la web: **Node 22 o superior** y el repo `opify-frontend`.

### Arrancar la API

```bash
./mvnw spring-boot:run          # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run        # Windows (CMD o PowerShell)
```

Arranca en `http://localhost:8080` con H2 en memoria. Cada vez que arranca, `config/DataSeed.java` mete los
mismos datos de prueba (usuarios, etiquetas, preguntas, tests y alguna realización), y al parar se pierde todo.

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin1234` | ADMIN |
| `user` | `user1234` | USER |
| `lucia` | `lucia1234` | USER |

Consola de la BD: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:opify`, usuario `sa`, sin contraseña).

### Arrancar la web

En otra terminal, dentro de `opify-frontend`: `npm install` (la primera vez) y `npm start`. Abre
`http://localhost:4200` y entra con cualquiera de los usuarios de la tabla. La API ya acepta peticiones desde
`http://localhost:4200` (CORS).

### Probar la API con Postman

1. `POST http://localhost:8080/auth/login` con el body `{ "username": "user", "password": "user1234" }`.
2. Copia el `token` de la respuesta y ponlo en *Authorization → Bearer Token* en el resto de peticiones.

| Petición | Rol | Qué devuelve |
|---|---|---|
| `GET /tests` | cualquiera | Catálogo paginado (`?q=`, `?etiqueta=`, `?tamano=CORTO\|MEDIO\|LARGO`) |
| `GET /tests/1` | cualquiera | Ficha de un test con sus preguntas |
| `GET /etiquetas` | cualquiera | Todas las etiquetas |
| `GET /favoritos` | USER | Tests favoritos del usuario |
| `GET /estadisticas/mias` | USER | Datos de las gráficas del usuario |
| `GET /admin/resumen` | ADMIN | Contadores del panel (con el token de `admin`) |

Sin token la API responde **401**, y con un rol que no toca, **403**. Todos los endpoints están en
[`docs/API.md`](docs/API.md).

### Tests

```bash
./mvnw -B verify
```

Es lo mismo que ejecuta el CI (GitHub Actions, job `build`) en cada PR a `develop` o `main`.

---

## Entorno de producción (Docker + PostgreSQL)

Levanta la app completa con un solo comando: PostgreSQL, la API con el perfil `prod` y el front servido por nginx.

### Requisitos

- **Docker Desktop** instalado y **abierto** (en Windows o macOS), o Docker Engine con el plugin Compose en Linux.
- **Los dos repos clonados uno al lado del otro**, y la carpeta del front tiene que llamarse `opify-frontend`
  (el `docker-compose.yml` construye el front desde `../opify-frontend`):

```bash
git clone https://github.com/davidiazstoica05-ux/opify-backend.git
git clone https://github.com/davidiazstoica05-ux/opify-frontend.git
```

```
carpeta/
├── opify-backend/     (aquí están docker-compose.yml, .env.example y el .env que vas a crear)
└── opify-frontend/
```

No hace falta tener Java, Maven, Node ni PostgreSQL instalados: todo se compila dentro de Docker.

### 1. Crear el `.env`

Desde `opify-backend`, copia `.env.example` como `.env` y rellénalo. El `.env` está en `.gitignore`: no se sube
nunca a Git.

| Variable | Obligatoria | Para qué sirve |
|---|---|---|
| `DB_USER`, `DB_PASSWORD` | Sí | Usuario y contraseña de PostgreSQL (la BD se crea con ellos la primera vez) |
| `JWT_SECRET` | Sí | Secreto para firmar los tokens. Base64 de 256 bits como mínimo. Cómo generarlo, en `.env.example` (`openssl rand -base64 32` en Git Bash) |
| `ADMIN_PASSWORD` | Sí | Contraseña del usuario `admin`, el único que se crea en una BD nueva |
| `CARGA_DEMO` | No (`false`) | `true` = cargar datos de ejemplo: usuarios `user` y `lucia`, 8 etiquetas, 32 preguntas reales del temario y 6 tests |
| `USER_PASSWORD` | Solo con demo | Contraseña de `user` y `lucia` cuando `CARGA_DEMO=true` |
| `FRONT_PORT` | No (`80`) | Puerto del navegador. Cámbialo (p. ej. `8081`) si el 80 está ocupado |

Si falta `JWT_SECRET` o `ADMIN_PASSWORD`, la API no arranca: es a propósito, para no desplegar nunca con
secretos por defecto.

> **¿Solo quieres ver la app con contenido?** Pon `CARGA_DEMO=true`. Si no, entrarás en una app vacía y
> tendrás que crear tú las preguntas y los tests como `admin`.

### 2. Arrancar

```bash
docker compose up --build
```

La primera vez tarda unos minutos porque descarga las imágenes y compila el back (Maven) y el front (Angular).
Está listo cuando en el log aparece `Started OpifyApplication` y `CargaInicial: creado el usuario admin`.

### 3. Entrar

Abre `http://localhost` (o `http://localhost:<FRONT_PORT>`) y entra con:

- `admin` / tu `ADMIN_PASSWORD` → panel de administración.
- Con `CARGA_DEMO=true`, también `user` o `lucia` / tu `USER_PASSWORD` → zona de usuario.
- O crea una cuenta nueva desde *Registro* (siempre tiene rol USER).

Los usuarios de desarrollo (`admin1234`, `user1234`...) **no existen** en producción.

### Parar y borrar datos

| Comando | Qué hace |
|---|---|
| `docker compose down` | Para todo. Los datos se conservan en el volumen `opify-datos` |
| `docker compose down -v` | Para todo y **borra la BD**. La próxima vez arranca de cero (solo `admin`, más la demo si está activada) |
| `docker compose up --build` | Vuelve a arrancar. Si cambias el código, `--build` reconstruye las imágenes |

Al volver a arrancar con datos, `CargaInicial` ve que ya hay un ADMIN y no hace nada, y `CargaDemo` ve que ya hay
preguntas y tampoco: no se duplica nada. Pasar `CARGA_DEMO` de `true` a `false` no borra lo cargado: para eso,
`down -v`.

### Cómo encaja

```
Navegador ──► http://localhost (FRONT_PORT)
                 │
           ┌─────▼─────┐   /api/...   ┌──────────┐   red de Docker   ┌──────────────┐
           │ front     │ ───────────► │ back     │ ────────────────► │ db           │
           │ nginx     │  /api/tests  │ Spring   │   jdbc://db:5432  │ PostgreSQL 17│
           │ (Angular) │  → /tests    │ perfil   │                   │ volumen      │
           └───────────┘              │ prod     │                   │ opify-datos  │
                                      └──────────┘                   └──────────────┘
```

- Solo se publica el puerto del front. nginx sirve Angular y reenvía `/api/...` al back quitando el prefijo
  (`/api/tests` → `back:8080/tests`). Como el navegador solo habla con un origen, no hace falta CORS.
- La BD no publica puerto: el back la encuentra por la red de Docker con el nombre del servicio, `db`. Así no
  choca con otro PostgreSQL que tengas instalado.
- Las tablas las crea Hibernate la primera vez (`ddl-auto=update`) y no se borran entre arranques.

### Problemas típicos

- *Failed to connect to the docker API*: Docker Desktop no está abierto.
- *Port is already allocated*: el puerto 80 está ocupado. Cambia `FRONT_PORT` en el `.env` (p. ej. `8081`).
- *Falta ADMIN_PASSWORD en el .env* o *variable is not set*: falta el `.env` o le falta alguna variable de `.env.example`.
- *unable to prepare context: path "../opify-frontend" not found*: el front no está clonado al lado o su carpeta
  tiene otro nombre.
- No puedo entrar con `admin1234`: esa es la contraseña de **desarrollo**. En producción es tu `ADMIN_PASSWORD`.
- He cambiado `ADMIN_PASSWORD` y no funciona: el admin solo se crea con una BD vacía. Usa la contraseña antigua o
  borra la BD con `docker compose down -v`.

### Producción sin Docker (opcional)

Si tienes un PostgreSQL propio, también puedes arrancar el perfil `prod` a mano:

```bash
SPRING_PROFILES_ACTIVE=prod \
DB_URL=jdbc:postgresql://localhost:5432/opify DB_USER=opify DB_PASSWORD=... \
JWT_SECRET=... ADMIN_PASSWORD=... \
CORS_ORIGINS=http://localhost:4200 \
./mvnw spring-boot:run
```

`CORS_ORIGINS` es el origen del front que llama a la API (por defecto `http://localhost:4200`).

---

## Estructura

```
src/main/java/com/salesianostriana/dam/opify
├── model/        Entidades JPA (todas las asociaciones LAZY)
├── repository/   Spring Data, con @EntityGraph donde hace falta
├── dto/          Records de entrada (*Request) y salida (*Response). Nunca se devuelve una entidad
├── service/      Lógica de negocio y mapeo entidad -> DTO (dentro de @Transactional)
├── controller/   Endpoints REST, con @PreAuthorize por rol
├── security/     SecurityConfig, JwtService, filtro JWT y errores 401/403
├── error/        Excepciones propias y GlobalExceptionHandler (Problem Details)
└── config/       DataSeed (dev); CargaInicial y CargaDemo (prod)

src/main/resources
├── application.properties        Común a los dos entornos (perfil por defecto dev, JWT 8 h, CORS)
├── application-dev.properties    H2, consola H2 y secreto JWT de desarrollo
├── application-prod.properties   PostgreSQL y secretos por variables de entorno
└── carga-inicial.json            Datos de la demo (CargaDemo)
```

## Modelo de datos

```
Usuario 1──N Realizacion N──1 Test N──M Etiqueta
   │              │               │
   │              1               1
   │              N               N
   │       RespuestaUsuario   TestPregunta (puntuacion, orden)
   │         N──M Opcion          N
   │                              1
   └──1 N Favorito N 1── Test   Pregunta 1──N Opcion (correcta)
```

- **TestPregunta**: entidad intermedia. La pregunta vive en un banco reutilizable y su
  puntuación depende del test, por eso va en la asociación.
- **Favorito**: entidad intermedia Usuario–Test con `fechaAnadido`.
- **Opcion**: cada alternativa (A, B, C, D) de una pregunta; una o varias son correctas.
- **RespuestaUsuario**: lo que marcó el usuario en cada pregunta de una realización (para la corrección).

## Contrato de la API

Ver [`docs/API.md`](docs/API.md): todos los endpoints, sus DTOs, roles y códigos de error.

## Flujo de trabajo

1. Cada funcionalidad es una **issue** (una por historia de usuario, con el mismo número en back y front).
2. Rama desde `develop`: `feature/HU-XX-descripcion`.
3. Pull request a `develop` con `Closes #<n>`, CI (`build`) en verde y **2 aprobaciones** de compañeros. Merge con squash.
4. Para entregar: PR de `develop` a `main` y tag de la versión (`v1.0`).

La carpeta [`ia/`](ia/) guarda las exportaciones de las conversaciones con IA de cada miembro.
