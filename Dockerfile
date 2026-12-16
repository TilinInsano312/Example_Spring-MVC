# Etapa de compilación: el pom se copia primero para reutilizar la caché de dependencias.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
# Descarga dependencias antes de copiar el código fuente.
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
# Genera el JAR; las pruebas se ejecutan aparte con `mvn test`.
RUN mvn -q -DskipTests package

# La imagen final solo necesita Java para ejecutar la API.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build /workspace/target/supermarket-0.1.0.jar app.jar
# Ejecuta el proceso sin privilegios de root.
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
