
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/jenkins-cicd-practice-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
