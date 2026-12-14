# Yacatecuhtli

[![CircleCI](https://dl.circleci.com/status-badge/img/gh/huasteka/yacatecuhtli/tree/master.svg?style=svg)](https://dl.circleci.com/status-badge/redirect/gh/huasteka/yacatecuhtli/tree/master)
[![Maintainability](https://api.codeclimate.com/v1/badges/c9de92281b03967cc886/maintainability)](https://codeclimate.com/github/huasteka/yacatecuhtli/maintainability)
[![Test Coverage](https://api.codeclimate.com/v1/badges/c9de92281b03967cc886/test_coverage)](https://codeclimate.com/github/huasteka/yacatecuhtli/test_coverage)

Yacatecuhtli is an open source lightweight financial management API developed with [Spring Boot](https://spring.io/projects/spring-boot).

## Setup

The minimum requirements are:

- [PostgreSQL](https://www.postgresql.org) (tested with 18)
- [Java JDK 25](https://adoptium.net)

## Installation

To download and build the project, open a terminal and execute:

```
git clone https://github.com/huasteka/yacatecuhtli.git
cd yacatecuhtli
mvnw clean install
```

The deployable artifact will be created at `target` directory.

## Configuration

Yacatecuhtli uses Spring Boot which has a configuration file located at `src/main/resources/application.properties` 
that configures the application context with parameters you can find at the [documentation](https://docs.spring.io/spring-boot/appendix/application-properties/)

## Upgrading an existing database

Only for a `prod` database created by the Spring Boot 1.5 version. Its Flyway history is in a `schema_version` table that
current Flyway cannot use, so the application stops with `Found non-empty schema(s) "public" but no schema history table`.

> **Warning:** the Docker image forces the `dev` profile with a system property, so `SPRING_PROFILES_ACTIVE=prod` is
> ignored. `dev` **drops and recreates all tables**. With the image, always replace its command, as in step 3.

1. Move the data to a supported PostgreSQL (dump with the old server, restore into the new one) and keep the dump.
2. Check that `SELECT version, success FROM schema_version;` returns `1.0.0 | t`, which shows that `V1.0.0` was applied.
   Then set the old history aside: `ALTER TABLE schema_version RENAME TO schema_version_flyway3;`
3. Start the application **once** with the `prod` profile, its usual `prod` variables, and
   `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true` plus `SPRING_FLYWAY_BASELINE_VERSION=1.0.0`. With the image, pass them all
   as environment variables, including `SPRING_PROFILES_ACTIVE=prod`, and override the command:
   `docker run -e SPRING_PROFILES_ACTIVE=prod ... <image> java -jar app.jar`. Confirm that the log says
   `The following 1 profile is active: "prod"`.
4. Remove both variables. Left in place, they would silently skip `V1.0.0` on any other non-empty database.

## Tests

To execute all tests, open a terminal and execute:

```sh
mvnw test
```

## Run

To run the application, open a terminal and execute:

```sh
mvnw spring-boot:run
```

## License

Yacatecuhtli is Copyright © 2017 Huasteka.

It is free software, and may be redistributed under the terms specified in the [LICENSE.md](LICENSE.md)
