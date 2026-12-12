FROM eclipse-temurin:21-jre
ARG SERVICE
COPY ${SERVICE}-service/build/libs/*-SNAPSHOT.jar /app.jar
USER 10001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-jar", "/app.jar"]
