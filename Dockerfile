# ===== Build stage =====
FROM gradle:8.10-jdk21 AS build
WORKDIR /build

COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY gradle gradle
COPY src src

RUN gradle clean bootJar --no-daemon

# ===== Runtime stage =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S banking && adduser -S banking -G banking
USER banking

COPY --from=build /build/build/libs/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q UP

ENTRYPOINT ["java", "-jar", "app.jar"]
