# Dockerfile - Multi-stage build para Spring Boot
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# Copiar archivos de Maven
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Copiar código fuente
COPY src ./src

# Compilar y crear JAR; conserva dependencias Maven entre reconstrucciones.
RUN --mount=type=cache,target=/root/.m2 sh ./mvnw -B -ntp clean package

# ============================================================
# STAGE 2: Runtime
# ============================================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Instalar curl para healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Crear usuario no-root
RUN groupadd -r appuser && useradd -r -g appuser appuser

# Directorio persistente para las imágenes de celulares
RUN mkdir -p /app/uploads/celulares /app/uploads/perfiles && chown -R appuser:appuser /app/uploads

# Copiar JAR desde builder
COPY --from=builder /app/target/*.jar app.jar

# Cambiar propietario
RUN chown appuser:appuser app.jar

# Cambiar a usuario no-root
USER appuser

# Exponer puerto
EXPOSE 8080

# Healthcheck
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/ventas/login/index.html || exit 1

# Variables de entorno
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport"
ENV SPRING_PROFILES_ACTIVE=prod

# Entry point
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
