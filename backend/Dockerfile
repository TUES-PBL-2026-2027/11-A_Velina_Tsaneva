# Етап 1: сглобяване с Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# pom.xml е отделно, за да не се теглят библиотеките наново при всяка промяна в кода.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Етап 2: само Java и готовото приложение
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -S -u 1001 schoolhub
COPY --from=build /app/target/*.jar app.jar
USER 1001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
