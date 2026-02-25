# Multi-stage Dockerfile for Spring Boot application

# Stage 1: Build with Maven
FROM maven:3.8.8-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

# Stage 2: Runtime with minimal JDK
FROM eclipse-temurin:17-jdk-jammy
WORKDIR /opt/app
COPY --from=builder /workspace/target/simple-springboot-app-*.jar app.jar

# Expose port
EXPOSE 8080

# Environment variables for JVM tuning
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/health || exit 1

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
