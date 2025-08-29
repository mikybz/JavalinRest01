# Multi-stage build for minimal image
FROM gradle:8.10-jdk21-alpine AS builder
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY src ./src
RUN gradle shadowJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache tini
WORKDIR /app
COPY --from=builder /app/build/libs/javalinrest.jar app.jar
EXPOSE 8080
ENTRYPOINT ["/sbin/tini", "--", "java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
