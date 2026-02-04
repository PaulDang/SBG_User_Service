FROM eclipse-temurin:17-jre-alpine

LABEL authors="Pauls"

WORKDIR /app

COPY /target/sbg-0.0.1-SNAPSHOT.jar /app/user-service.jar

ENTRYPOINT ["java", "-jar", "/app/user-service.jar"]

EXPOSE 8081