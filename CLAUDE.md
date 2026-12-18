# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Yacatecuhtli is a financial management REST API on **Spring Boot 4.2 / Java 25** (Maven, Lombok, JPA/Hibernate, PostgreSQL, Flyway, JWT auth). Current APIs apply: `jakarta.*`, `repository.findById(id)`, `repository.deleteById(id)`, `PageRequest.of(page, size)`, Jackson 3 (`tools.jackson.databind`; annotations stay in `com.fasterxml.jackson.annotation`), JUnit Jupiter.

## Commands

Use the Maven wrapper (`./mvnw` in bash, `mvnw` on Windows cmd). The `frontend-maven-plugin` downloads Node and runs `npm install` (which generates apiDoc) on every build; pass `-Dskip.npm` to skip it, as CI does (the Dockerfile runs it, so the docs end up in the jar). Building needs JDK 25; without one on the host, run Maven in `maven:3.9-eclipse-temurin-25`.

```sh
./mvnw test -Dskip.npm                                        # all tests (+ JaCoCo XML at target/site/jacoco/jacoco.xml)
./mvnw test -Dskip.npm -Dtest=PaymentTypeServiceTests          # one test class
./mvnw test -Dskip.npm -Dtest=PaymentTypeServiceTests#shouldX  # one test method
./mvnw clean install -DskipTests -Dskip.npm                    # build jar into target/
./mvnw spring-boot:run -Dskip.npm -Dspring.profiles.active=dev # run on port 9703
npm run apidoc                                                 # regenerate API docs into src/main/resources/static (gitignored)
```

Running requires a PostgreSQL database via env vars `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`; `prod` also needs `APPLICATION_JWT_SECRET_KEY` (at least 32 bytes) and listens on 8080, since only `application-dev.properties` sets 9703. Tests need no external services: `src/test/resources/application.properties` uses in-memory HSQLDB with `ddl-auto=create-drop`.

## Profiles and schema

- `dev`: Hibernate `update` (data survives restarts), Flyway off.
- `prod`: Flyway on (`src/main/resources/db/migration`), `ddl-auto=none`. Entity changes for production need a new Flyway migration (`V<version>__<desc>.sql`).
- JSON keeps the Jackson 2 format (dates as epoch milliseconds) through `spring.jackson.*` settings; IDs come from the single `hibernate_sequence` through the `legacy` naming strategy. `src/test/resources/application.properties` replaces the main file, so change both.

## Architecture

Generic CRUD layer in `core/` built on "ports" (interfaces in `core/port`) and "adapters" (base classes). Each domain module under `domain/` (`account`, `account/balance`, `budget/category`, `budget/group`, `entry` and its sub-features `execute`, `revert`, `schedule`, `transfer`, `payment`, `payment/terms`) follows the same file set:

| File | Role |
|---|---|
| `X` | JPA entity extending `PersistentEntity<XJson>` (or `TimestampEntity`/`VersionedEntity`); must implement `toJson()` |
| `XJson` | DTO implementing `JsonRepresentation`; the only type exposed via HTTP |
| `XConverter` | `ConverterPort<XJson, X>`: `convert(json)` → new entity, `update(json, entity)` |
| `XValidator` | `CrudValidator<XJson>`: `executeValidation(json)` and `exists(id)` |
| `XRepository` | Spring Data repo extending `EntityRepository<X>` (Integer ids) |
| `XService` | usually just extends `ServiceAdapter<XJson, X>` wiring validator/converter/repository |
| `XController` | usually just extends `ControllerAdapter<XJson>` with `@RequestMapping("/api/...")` |
| `XMessageCode` | enum implementing `ErrorMessageCode`, mapping to keys in `i18n/messages.properties` |
| `package-info.java` | apiDoc comments (`@api`, `@apiDefine`) that `npm run apidoc` reads |

`ControllerAdapter` provides POST/PUT/DELETE/GET-by-id/GET-paged (query params `currentPage`, `pageSize`). `ServiceAdapter` runs validator → converter → repository in a transaction. Non-CRUD flows (executing, reverting, scheduling, transferring entries; account balances) add custom controllers/services beside this pattern.

**Responses** are wrapped by `JsonResponseFactory` (`withJson(...)` in `AbstractRestController`); paged results carry `JsonResponseMetadata`.

**Validation errors**: validators collect codes into a `BusinessRuleException` (`addMessage(code)` / `addMessage(() -> cond, code)`), then call `throwException()`, which throws only if errors were added. `ControllerErrorHandler` turns it into a 400 with messages resolved by `MessageService` from `i18n/messages.properties`. A new message code needs its key in `src/main/resources/i18n/messages.properties`, and in `src/test/resources/i18n/messages.properties` if tests check it.

**Security**: stateless JWT (`security/jwt`); `/api/**` requires authentication, `/` is public.

**Order events**: `domain/order` consumes `finance.orders` (`SPRING_RABBITMQ_*`): a sale deposits, a purchase withdraws, a cancel reverses the entry. `Entry.sourceKey` makes redelivery harmless; a message that fails is dead-lettered. Queue names and arguments must match `huitzilopochtli`'s publisher. `Entry.userId` is set from the signed-in user in `@PrePersist` (the order's user for events), `executedBy` on execution.

## Tests

Tests live under `src/test/java` mirroring the main packages, one style per base class:
- `*ControllerTests`: `@WebMvcTest` (excluding `ConverterPort` components) + `@AutoConfigureMockMvc(addFilters = false)` + `AbstractControllerSpec` (MockMvc, `@MockitoBean` service).
- `*RepositoryTests` / `*ServiceTests` / `*ServiceValidationTests`: `@DataJpaTest` + `AbstractRepositorySpec` (HSQLDB, `createPersistedObject`). Each module has an `Abstract*ServiceTests` declaring `@MockitoSpyBean`s for its validator, converter and service, plus an `@Import` of the same classes.
- Test data comes from Fixture Factory templates in `br.com.yacatecuhtli.template` (`*TemplateLoader`, using Datafaker), loaded in `AbstractApplicationSpec.setUp()`. Use `createObject(Class, TEMPLATE)` / `createObjectList(...)`. A new entity/JSON type needs a template loader there.

## Claude Code setup

- `/new-domain-module <Name> <fields>`: skill that scaffolds a full module (main code, i18n keys, apiDoc, Flyway migration, fixture template, tests) from the payment module.
- `module-reviewer`: read-only subagent that checks changed modules against these conventions.
- Hooks (`.claude/settings.json`): edits to existing Flyway migrations are blocked. A Stop hook runs `./mvnw -q test -Dskip.npm` when `src/` or `pom.xml` changed since the last green run, and reports failures back. Disable it locally with `"disableAllHooks": true` in `.claude/settings.local.json`.
