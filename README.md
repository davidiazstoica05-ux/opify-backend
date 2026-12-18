# Opify · API REST

API de **Opify**, la aplicación para preparar oposiciones de la Junta de Andalucía haciendo tests.
Proyecto interdisciplinar de 2º DAM (Salesianos Triana). El front está en el repo `opify-frontend`.

## Stack

- Java 21 · Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation)
- Spring Security con JWT (stateless) · roles `USER` y `ADMIN`
- H2 en memoria (perfil `dev`) · PostgreSQL (perfil `prod`)
- Lombok

## Arrancar en local

Solo necesitas un JDK 21. No hace falta instalar Maven: el proyecto trae el wrapper.

```bash
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows
```

Arranca en `http://localhost:8080` con el perfil `dev`: base de datos H2 en memoria
que se rellena con datos de prueba en cada arranque (`config/DataSeed.java`).

Usuarios de prueba:

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin1234` | ADMIN |
| `user` | `user1234` | USER |
| `lucia` | `lucia1234` | USER |

Consola de la BD: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:opify`, usuario `sa`, sin contraseña).

### Probar que funciona

Con Postman: primero haz login y copia el `token` de la respuesta.

- `POST http://localhost:8080/auth/login` con `{ "username": "user", "password": "user1234" }`

En el resto de peticiones, ponlo en *Authorization → Bearer Token* (el de `admin` para `/admin/**`):

- `GET http://localhost:8080/tests` → listado paginado de tests
- `GET http://localhost:8080/tests/1` → ficha de un test con sus preguntas
- `GET http://localhost:8080/etiquetas` → todas las etiquetas
- `GET http://localhost:8080/admin/resumen` → contadores del panel

## Perfil de producción

```bash
SPRING_PROFILES_ACTIVE=prod \
DB_URL=jdbc:postgresql://localhost:5432/opify DB_USER=opify DB_PASSWORD=... \
JWT_SECRET=... ADMIN_PASSWORD=... \
./mvnw spring-boot:run
```

En `prod` la BD es persistente y **arranca limpia**: la primera vez, `CargaInicial` crea solo el usuario `admin`
(el registro siempre crea usuarios USER, así que hace falta un administrador inicial). Si ya hay un ADMIN, no
hace nada. `JWT_SECRET` (Base64, mínimo 256 bits, p. ej. `openssl rand -base64 32`) y `ADMIN_PASSWORD` son
obligatorios: si falta alguno, la app no arranca.

### Datos de ejemplo (opcionales)

Para enseñar la app con contenido, arranca con `CARGA_DEMO=true` y `USER_PASSWORD` (en Docker, en el `.env`).
`CargaDemo` añade los usuarios `user` y `lucia`, etiquetas, preguntas reales del temario y 4 tests
(`src/main/resources/carga-inicial.json`). Solo carga si todavía no hay preguntas, así que no duplica nada.
Con la demo activada la BD ya no está limpia, y volver a `false` no borra lo cargado.

## Arrancar con Docker

La app completa (PostgreSQL + back + front con nginx) con un solo comando.

**Requisitos:** Docker Desktop abierto y los dos repos clonados uno al lado del otro:

```
carpeta/
├── opify-backend/     (aquí están docker-compose.yml y .env)
└── opify-frontend/
```

**Arrancar** (desde `opify-backend`):

1. Copia `.env.example` como `.env` y rellena los valores. El `.env` no se sube nunca a Git.
2. `docker compose up --build`
3. Abre `http://localhost` y entra con `admin` (`ADMIN_PASSWORD`). Con `CARGA_DEMO=true`, también con `user` / `lucia`
   (`USER_PASSWORD`).

**Parar:** `docker compose down` (los datos se conservan en el volumen). `docker compose down -v` los borra
y la siguiente vez la BD vuelve a arrancar solo con el admin (más la demo, si está activada).

**Cómo encaja:** solo se publica el front. nginx sirve Angular y reenvía `/api/...` al back
(`/api/tests` → `back:8080/tests`), así que no hace falta CORS. La BD no publica puerto: el back la encuentra
por la red de Docker como `db`.

**Problemas típicos:**

- *Failed to connect to the docker API*: Docker Desktop no está abierto.
- *Port is already allocated*: el puerto 80 está ocupado; cambia `FRONT_PORT` en el `.env` (p. ej. `8081`).
- *Variable is not set* al arrancar: falta el `.env` o le falta alguna variable de `.env.example`.

## Estructura

```
src/main/java/com/salesianostriana/dam/opify
├── model/        Entidades JPA (todas las asociaciones LAZY)
├── repository/   Spring Data, con @EntityGraph donde hace falta
├── dto/          Records de entrada (*Request) y salida (*Response). Nunca se devuelve una entidad
├── service/      Lógica de negocio y mapeo entidad -> DTO (dentro de @Transactional)
├── controller/   Endpoints REST
├── security/     SecurityConfig, JwtService, filtro JWT y errores 401/403
├── error/        Excepciones propias y GlobalExceptionHandler (Problem Details)
└── config/       DataSeed (dev); CargaInicial y CargaDemo (prod)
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

Ver [`docs/API.md`](docs/API.md): todos los endpoints, sus DTOs y cuáles están ya hechos.

## Flujo de trabajo

1. Cada funcionalidad es una **issue**.
2. Rama desde `develop`: `feature/<n-issue>-descripcion-corta`.
3. Pull request a `develop` con **1 aprobación** de un compañero.
4. Para entregar: merge de `develop` a `main` y tag `v1.0`.

La carpeta [`ia/`](ia/) guarda las exportaciones de las conversaciones con IA de cada miembro.
