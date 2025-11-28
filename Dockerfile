FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/api-gateway-1.0-SNAPSHOT.jar app.jar

RUN addgroup -S spring && adduser -S spring -G spring
USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]