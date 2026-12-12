# Stage 1: Build JAR using Java 21 & Maven 3.10.0 (same version as the ./mvnw wrapper)
FROM maven:3.10.0-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Resolve dependencies in their own layer so they are only re-downloaded when pom.xml changes
COPY pom.xml ./
RUN mvn -B -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: Minimal runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
