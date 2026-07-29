## Dockerfile for building when build context is the `backend/` folder
FROM maven:3.9.4-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy backend sources into the build context
COPY . /build

# Build the project and package the application (skip tests for faster builds)
RUN mvn -f pom.xml -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the packaged jar from the builder stage. Adjust the glob if your artifact has a classifier.
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
