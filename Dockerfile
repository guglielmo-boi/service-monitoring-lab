FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY catalog-service catalog-service
COPY shipping-service shipping-service
COPY checkout-service checkout-service
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /src/${SERVICE}/target/${SERVICE}-1.0.0.jar /app/app.jar
# Version paired with the OpenTelemetry API dependency in pom.xml.
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.15.0/opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
