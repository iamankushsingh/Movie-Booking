## Multi-stage Dockerfile for building and running the backend (Maven / Spring Boot)
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy the backend module
COPY backend/ ./backend/

# Build the project and package the application (skip tests for faster builds)
RUN mvn -f backend/pom.xml -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the packaged jar from the builder stage. Adjust the glob if your artifact has a classifier.
COPY --from=builder /build/backend/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
