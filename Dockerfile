# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /build

COPY . .

# frontend-maven-plugin installs Node and runs apiDoc, so the API docs end up inside the jar
RUN mvn -B clean package -DskipTests


FROM eclipse-temurin:25-jre-alpine

ENV APP_HOME=/home/yacatecuhtli/app
# Safe by default: prod needs its own token secret. Compose asks for dev, where Hibernate alters the tables.
# Only application-dev.properties sets the port, so set it here for every profile.
ENV SPRING_PROFILES_ACTIVE=prod \
    SERVER_PORT=9703

WORKDIR ${APP_HOME}

COPY --from=build /build/target/yacatecuhtli-*.jar app.jar

EXPOSE 9703

CMD ["java", "-jar", "app.jar"]
