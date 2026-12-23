# HD-28: two-stage image. Stage 1 builds the jar, stage 2 runs it on a small JRE image.
# Tests are not run here: CI runs them (with Docker for the integration tests) before the image is built.

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
# Run as a normal user, not as root.
RUN useradd --system --uid 1001 helpdesk
COPY --from=build /build/target/helpdesk-*.jar /app/app.jar
USER helpdesk
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
