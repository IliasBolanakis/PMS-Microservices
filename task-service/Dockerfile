# Use a lightweight Java runtime
FROM eclipse-temurin:17-jdk-alpine

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file into the container
# IMPORTANT: This assumes you have run 'mvn clean package' first!
COPY target/*.jar app.jar

# Expose the port (this is just documentation, docker-compose handles the real mapping)
EXPOSE 8080

# Command to run the app
ENTRYPOINT ["java", "-jar", "app.jar"]