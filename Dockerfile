FROM maven:3.9.11-amazoncorretto-25 AS build

WORKDIR /app

# First, copy the pom.xml file to take advantage of the Docker cache
COPY pom.xml .

# Download dependencies, -B used for batch mode (no user interaction)
RUN mvn dependency:go-offline -B

# Copy the source code
COPY src ./src

RUN mvn clean package -DskipTests

FROM amazoncorretto:25-jdk AS runtime

WORKDIR /app

COPY --from=build /app/target/*.jar authentication-service.jar
COPY entrypoint.sh entrypoint.sh

# Add execution rights to the entrypoint.sh script.
RUN chmod +x entrypoint.sh

ENTRYPOINT ["./entrypoint.sh"]
