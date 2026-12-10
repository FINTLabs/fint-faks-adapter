FROM gcr.io/distroless/java25-debian13:nonroot

ENV JAVA_TOOL_OPTIONS="-XX:+ExitOnOutOfMemoryError"

WORKDIR /app

COPY build/deps/external/*.jar /app/
COPY build/deps/fint/*.jar /app/
COPY build/libs/*.jar /app/fint-faks-adapter.jar

ENTRYPOINT ["java", "-jar", "/app/fint-faks-adapter.jar"]
