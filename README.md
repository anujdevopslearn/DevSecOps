# DevSecOps
DevSecOps Repository

## Running a Java-based container

This README explains how to build and run a Java application inside a Docker container. It includes both a simple workflow (you already have a runnable JAR) and a multi-stage Docker build that compiles a Maven project inside the image.

Prerequisites
- Docker Desktop (or Docker engine) installed and running
- A runnable Java artifact (fat JAR) produced by your build (Maven/Gradle) or source code with a Maven build
- (Optional, local build) Java JDK and Maven/Gradle if you prefer building locally

Quick contract
- Input: a runnable JAR (app.jar) or a Maven-based Java project
- Output: a Docker image (myapp:latest) and a running container exposing application ports
- Error modes: missing JAR, port already in use, Docker not running

1) If you already have a JAR

- Create a `Dockerfile` next to the JAR:

	FROM eclipse-temurin:17-jdk-jammy
	COPY app.jar /opt/app/app.jar
	WORKDIR /opt/app
	ENV JAVA_OPTS=""
	ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

- Build the image (Windows cmd.exe):

	docker build -t myapp:latest .

- Run the container (map port 8080 as example):

	docker run --rm -p 8080:8080 -e JAVA_OPTS="-Xmx512m" --name myapp myapp:latest

2) Multi-stage Dockerfile (build inside image using Maven)

If your project uses Maven and you want a reproducible build inside the image, use a multi-stage Dockerfile:

	# ---- build ----
	FROM maven:3.8.8-eclipse-temurin-17 AS builder
	WORKDIR /workspace
	COPY pom.xml .
	COPY src ./src
	RUN mvn -B -DskipTests package

	# ---- runtime ----
	FROM eclipse-temurin:17-jdk-jammy
	WORKDIR /opt/app
	COPY --from=builder /workspace/target/*.jar app.jar
	ENV JAVA_OPTS=""
	ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

Build and run (Windows cmd.exe):

	docker build -t myapp:latest .
	docker run --rm -p 8080:8080 -e JAVA_OPTS="-Xmx512m" --name myapp myapp:latest

Debugging (remote JDWP)

If you need to attach a debugger, enable remote debug and expose a port:

	docker run --rm -p 8080:8080 -p 5005:5005 -e JAVA_OPTS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -Xmx512m" --name myapp myapp:latest

Then attach your IDE to port 5005 on the Docker host.

Logs and lifecycle
- View logs: `docker logs -f myapp`
- Stop: `docker stop myapp`
- Remove image: `docker rmi myapp:latest`

Tips & troubleshooting
- "port already in use": choose a different host port (e.g., `-p 9090:8080`) or stop the process using the port.
- "Cannot connect to Docker daemon": ensure Docker Desktop is running and Windows containers vs Linux containers is correct for your image.
- If your app fails to start, run the container interactively to inspect files:

	docker run --rm -it --entrypoint sh myapp:latest

Environment variables
- Pass config values with `-e NAME=value` or a `.env` file (`--env-file .env`).
- Use `JAVA_OPTS` for JVM tuning (heap, GC, debug).

---

## Simple Spring Boot Application

This repository includes a simple Spring Boot REST API application ready to build and deploy.

### Project Structure

```
.
├── pom.xml                                    # Maven project configuration
├── Dockerfile                                 # Multi-stage Docker build
├── src/
│   ├── main/
│   │   ├── java/com/devsecops/
│   │   │   ├── Application.java              # Main Spring Boot class
│   │   │   └── controller/
│   │   │       └── HelloController.java      # REST API endpoints
│   │   └── resources/
│   │       └── application.properties        # Spring Boot config
```

### Local Build & Run (Windows cmd.exe)

Prerequisites: Java 17+ and Maven installed.

Build the application:
```cmd
mvn clean package
```

Run the JAR directly:
```cmd
java -jar target/simple-springboot-app-1.0.0.jar
```

Or run with Maven:
```cmd
mvn spring-boot:run
```

The application will start on `http://localhost:8080`.

### API Endpoints

- **Health Check**: `GET /api/health` → returns application status
- **Greeting**: `GET /api/greet?name=YourName` → returns a greeting message (default: "World")
- **Echo**: `POST /api/echo` with JSON body `{"message":"hello"}` → echoes the message with timestamp

### Quick Test Examples (Windows cmd.exe)

Using curl (if installed):
```cmd
curl http://localhost:8080/api/health
curl "http://localhost:8080/api/greet?name=DevSecOps"
curl -X POST http://localhost:8080/api/echo -H "Content-Type: application/json" -d "{\"message\":\"test\"}"
```

### Unit Testing (Windows cmd.exe)

The project includes comprehensive unit and integration tests using JUnit 5 and Spring Boot Test framework.

**Test Files:**
- `src/test/java/com/devsecops/controller/HelloControllerTest.java` — Tests for REST endpoints (health, greet, echo)
- `src/test/java/com/devsecops/service/GreetingServiceTest.java` — Tests for business logic (greeting generation, validation, word count, etc.)
- `src/test/java/com/devsecops/ApplicationIntegrationTest.java` — End-to-end integration tests and API contract validation

**Run all tests:**
```cmd
mvn test
```

**Run a specific test class:**
```cmd
mvn test -Dtest=HelloControllerTest
mvn test -Dtest=GreetingServiceTest
mvn test -Dtest=ApplicationIntegrationTest
```

**Run a specific test method:**
```cmd
mvn test -Dtest=HelloControllerTest#testHealthEndpoint_ReturnsOkWithHealthyMessage
```

**Run tests with coverage report:**
```cmd
mvn test jacoco:report
```

**Test Summary:**
- **HelloControllerTest**: 16 tests covering all REST endpoints, HTTP methods, request parameters, error handling, and content types
- **GreetingServiceTest**: 20 tests for business logic validation, edge cases (null, empty, whitespace), and data constraints
- **ApplicationIntegrationTest**: 20 integration tests for end-to-end workflows, API contracts, performance, and Unicode handling

Total: 56+ unit and integration tests ensuring code quality and reliability.

### Docker Build & Run (Windows cmd.exe)

Build the image using the multi-stage Dockerfile:
```cmd
docker build -t simple-springboot:latest .
```

Run the container:
```cmd
docker run --rm -p 8080:8080 --name springboot-app simple-springboot:latest
```

Run with custom JVM options:
```cmd
docker run --rm -p 8080:8080 -e JAVA_OPTS="-Xms256m -Xmx512m" --name springboot-app simple-springboot:latest
```

Run with debug enabled:
```cmd
docker run --rm -p 8080:8080 -p 5005:5005 -e JAVA_OPTS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005" --name springboot-app simple-springboot:latest
```

Test the running container:
```cmd
curl http://localhost:8080/api/health
```

### Configuration

Edit `src/main/resources/application.properties` to customize:
- Server port (`server.port`)
- Logging levels (`logging.level.*`)
- Application name and metadata

### Files Included

- `pom.xml` — Maven configuration with Spring Boot 3.2.2, Java 17, Spring Web starter
- `src/main/java/com/devsecops/Application.java` — Spring Boot entry point
- `src/main/java/com/devsecops/controller/HelloController.java` — REST API with 3 demo endpoints
- `src/main/resources/application.properties` — Spring Boot application settings
- `Dockerfile` — Multi-stage build: Maven build stage → minimal JDK runtime, includes HEALTHCHECK

### Next Steps

1. **Customize the app**: Modify `HelloController.java` to add your own business logic.
2. **Add database**: Include Spring Data JPA and a database driver (e.g., PostgreSQL) in `pom.xml`.
3. **Add testing**: Write unit tests in `src/test/java/` using JUnit 5 (included via `spring-boot-starter-test`).
4. **CI/CD**: Push the Docker image to a registry (Docker Hub, AWS ECR, GitHub Container Registry) in your pipeline.
5. **Orchestration**: Deploy the image to Kubernetes, Docker Compose, or cloud platforms.

---

License
This repository follows the project license in `LICENSE`.
