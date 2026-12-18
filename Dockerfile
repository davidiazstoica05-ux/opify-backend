# Imagen del back (issue #30). Dos etapas: la primera compila y la segunda solo ejecuta,
# así la imagen final no lleva Maven ni el código fuente.

# ---------- Etapa 1: compilar el .jar con Maven y JDK 21 ----------
# Se usa el mvn de la imagen y no ./mvnw: en Windows el wrapper puede tener saltos de línea CRLF
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Primero solo el pom: si no cambia, Docker reutiliza la capa con las dependencias ya descargadas
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src
# Sin tests: ya los pasa el CI
RUN mvn -q -B package -DskipTests

# ---------- Etapa 2: ejecutar con solo el JRE 21 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Sin permisos de root: si alguien encontrara un fallo en el back, no podría tocar el contenedor
RUN useradd --system opify
USER opify

EXPOSE 8080
# El perfil (SPRING_PROFILES_ACTIVE=prod) y los secretos se pasan al arrancar, no van en la imagen
ENTRYPOINT ["java", "-jar", "app.jar"]
