# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy parent pom.xml and source code
COPY pom.xml .
COPY otp-common ./otp-common
COPY otp-repository ./otp-repository
COPY otp-service ./otp-service
COPY otp-api ./otp-api

# Build all modules and package the API runner fat-JAR
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copy packaged jar from build stage
COPY --from=build /app/otp-api/target/otp-api-1.0.0-SNAPSHOT.jar app.jar

# Expose port and declare environment defaults
EXPOSE 8080
ENV REDIS_HOST=redis
ENV REDIS_PORT=6379

ENTRYPOINT ["java", "-jar", "app.jar"]
