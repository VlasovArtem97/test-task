FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests -pl core/bank-account -am
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/core/bank-account/target/*.jar app.jar
ENTRYPOINT ["java", "-XX:+UseZGC", "-Dspring.threads.virtual.enabled=true", "-jar", "app.jar"]