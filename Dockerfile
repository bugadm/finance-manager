# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn -B clean verify

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-noble AS runtime

WORKDIR /app

LABEL org.opencontainers.image.source="https://github.com/bugadm/finance-manager"

COPY --from=build /build/target/finance-manager.jar /app/finance-manager.jar

ENTRYPOINT ["java", "-jar", "/app/finance-manager.jar"]
