FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY . .
ARG MODULE
RUN mvn -q -pl ${MODULE} -am package -DskipTests

FROM eclipse-temurin:21-jre
ARG MODULE
WORKDIR /app
RUN useradd -r -u 1001 app
COPY --from=build /build/${MODULE}/target/*.jar app.jar
USER app
ENTRYPOINT ["java", "-jar", "app.jar"]