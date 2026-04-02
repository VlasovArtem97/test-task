FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests -pl infra/discovery-server -am
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/infra/discovery-server/target/*.jar app.jar
ENTRYPOINT ["java", "-XX:+UseZGC", "-Dspring.threads.virtual.enabled=true", "-jar", "app.jar"]