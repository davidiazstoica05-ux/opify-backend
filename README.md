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
JWT_SECRET=... \
./mvnw spring-boot:run
```

En `prod` no se cargan datos de prueba y la BD es persistente. `JWT_SECRET` es obligatorio (Base64,
mínimo 256 bits, p. ej. `openssl rand -base64 32`): si falta, la app no arranca.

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
└── config/       DataSeed (solo perfil dev)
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
