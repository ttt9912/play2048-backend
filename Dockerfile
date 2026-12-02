# Build the jar
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN --mount=type=cache,target=/root/.m2,sharing=locked ./mvnw -B package -DskipTests

# Run it
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/play2048-backend-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
