FROM eclipse-temurin:24-jre
WORKDIR /app

COPY build/libs/*.war app.war

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.war"]