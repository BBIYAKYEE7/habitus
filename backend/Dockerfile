FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN ./gradlew --no-daemon bootJar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/habitus-backend-0.0.1-SNAPSHOT.jar app.jar
ENV PORT=8080
USER 10001
CMD ["java", "-jar", "app.jar"]
