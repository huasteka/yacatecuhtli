# Yacatecuhtli

[![CircleCI](https://dl.circleci.com/status-badge/img/gh/huasteka/yacatecuhtli/tree/master.svg?style=svg)](https://dl.circleci.com/status-badge/redirect/gh/huasteka/yacatecuhtli/tree/master)
[![Maintainability](https://api.codeclimate.com/v1/badges/c9de92281b03967cc886/maintainability)](https://codeclimate.com/github/huasteka/yacatecuhtli/maintainability)
[![Test Coverage](https://api.codeclimate.com/v1/badges/c9de92281b03967cc886/test_coverage)](https://codeclimate.com/github/huasteka/yacatecuhtli/test_coverage)

Yacatecuhtli is an open source lightweight financial management API developed with [Spring Boot](https://spring.io/projects/spring-boot).

## Setup

The minimum requirements are:

- [PostgreSQL](https://www.postgresql.org) (>= 14)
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
