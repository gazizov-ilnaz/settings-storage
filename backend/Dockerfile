#FROM openjdk:17-ea-jdk
#ADD target/SettingsStorage-1.0.jar my_backend.jar
#ENTRYPOINT ["java", "-jar", "my_backend.jar"]

FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline
COPY src ./src
RUN ./mvnw clean package -DskipTests


FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar my_backend.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "my_backend.jar"]