# ── Build stage ─────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Download dependencies first (layer cached unless pom.xml changes)
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── Runtime stage ────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/codementor-backend-*.jar app.jar

# Non-root user for security
RUN addgroup -S codementor && adduser -S codementor -G codementor
USER codementor

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
