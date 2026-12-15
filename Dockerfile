# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /build

COPY . .

# frontend-maven-plugin installs Node and runs apiDoc, so the API docs end up inside the jar
RUN mvn -B clean package -DskipTests


FROM eclipse-temurin:25-jre-alpine

ENV APP_HOME=/home/yacatecuhtli/app
# Default only: override with -e SPRING_PROFILES_ACTIVE=prod. The dev profile lets Hibernate alter the tables.
ENV SPRING_PROFILES_ACTIVE=dev

WORKDIR ${APP_HOME}

COPY --from=build /build/target/yacatecuhtli-*.jar app.jar

EXPOSE 9703

CMD ["java", "-jar", "app.jar"]
