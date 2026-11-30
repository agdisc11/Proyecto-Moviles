# Imagen de ejecución: el jar se compila antes con `./gradlew buildFatJar`.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY andara-api.jar /app/andara-api.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "/app/andara-api.jar"]
