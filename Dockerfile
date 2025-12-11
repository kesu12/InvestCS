FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
#FROM openjdk:21
#RUN apk add --no-cache maven
#
#WORKDIR /Users/Laptop/IdeaProjects/InvestCS
COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM openjdk:21-ea-1-jdk-slim

COPY --from=build /target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]