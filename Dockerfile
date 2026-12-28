
FROM gcr.io/distroless/java21-debian12
WORKDIR /app

COPY application/app-service/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]