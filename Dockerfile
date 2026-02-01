FROM gradle:8.5-jdk21 AS builder
WORKDIR /app

COPY gradle gradle
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY build-logic build-logic
COPY model model
COPY core core

RUN --mount=type=cache,target=/home/gradle/.gradle \
    ./gradlew :core:bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/core/build/libs/*boot.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
