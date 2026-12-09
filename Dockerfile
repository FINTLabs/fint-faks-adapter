FROM eclipse-temurin:25-jdk-jammy AS builder

WORKDIR /home/gradle

USER root
# Embedded MongoDB requires libcurl to run the tests in this build stage.
RUN apt-get update && apt-get install -y --no-install-recommends libcurl4 \
    && rm -rf /var/lib/apt/lists/*
COPY . .
RUN ./gradlew --no-daemon build

FROM gcr.io/distroless/java25-debian13:nonroot

ENV JAVA_TOOL_OPTIONS="-XX:+ExitOnOutOfMemoryError"

WORKDIR /app

COPY --from=builder /home/gradle/build/deps/external/*.jar /app/
COPY --from=builder /home/gradle/build/deps/fint/*.jar /app/
COPY --from=builder /home/gradle/build/libs/fint-faks-adapter-*.jar /app/fint-faks-adapter.jar

ENTRYPOINT ["java", "-jar", "/app/fint-faks-adapter.jar"]
