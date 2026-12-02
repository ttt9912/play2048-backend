# play2048-backend

A Spring Boot REST backend for the game 2048. The server owns the game state and the rules, and it can suggest the next move.

## Prerequisites

- **Java 25** (JDK)
- **Maven** is optional. The project ships with the Maven Wrapper (`./mvnw`), which downloads the right Maven version on first use.

## Run

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

The API is generated from `src/main/resources/static/openapi.yaml` during the build, so no extra step is needed.

The app starts on port 8080:

- Swagger UI: http://localhost:8080/swagger-ui.html
- API base path: http://localhost:8080/api

## Build and test

```bash
./mvnw clean verify                              # compile and run tests
java -jar target/play2048-backend-0.0.1-SNAPSHOT.jar   # run the packaged jar
```
