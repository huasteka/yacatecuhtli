---
name: new-domain-module
description: Scaffold a new CRUD domain module (entity, JSON DTO, converter, validator, repository, service, controller, message codes, apiDoc, Flyway migration, fixture template and tests) following the project's ports/adapters conventions. Use when asked to add a new entity, resource, module or CRUD endpoint to the API.
argument-hint: <ModuleName> <field:type ...> [relations]
---

# New domain module

Create the module `$ARGUMENTS` under `src/main/java/br/com/yacatecuhtli/domain/<package>/`. Copy the **payment** module (`domain/payment/`) as the reference implementation for every file. Read each reference file before writing its counterpart. Below, `X` is the class name (e.g. `PaymentType`), `x-plural` the kebab-case URL segment (e.g. `payment-types`), and `x_table` the snake_case table name.

If the field list or the relations are unclear, ask before writing code.

## Main code (`src/main/java/br/com/yacatecuhtli/domain/<package>/`)

1. **`X.java`**: `@Entity @Table`, extends `TimestampEntity<XJson>` (gives id/version/timestamps columns), `@ToString(callSuper = true) @EqualsAndHashCode(callSuper = true)`. `@Getter @Id @GeneratedValue private Integer id;`, then Lombok `@Getter @Setter` per field. Relations use `@ManyToOne(fetch = FetchType.LAZY, ...)`. `toJson()` uses `XJson.builder()`. Map relations null-safely: `Optional.ofNullable(this.rel).orElseGet(Rel::new).toJson()`.
2. **`XJson.java`**: `@Data @Builder @NoArgsConstructor @AllArgsConstructor @ToString @EqualsAndHashCode @JsonIgnoreProperties(ignoreUnknown = true)`, implements `JsonRepresentation`, `protected` fields. Relations are the other module's `*Json` type. Add `hasX()` helpers that the validator uses.
3. **`XConverter.java`**: `@Component`, extends `JsonConverter<XJson, X>`. `convert()` creates the entity and delegates to `update()`. For relations use `updateRelationship(otherRepository, source.getOther(), target::setOther)`.
4. **`XValidator.java`**: `@Component`, extends `CrudValidator<XJson>`. Implement `executeValidation(json)` and `exists(id)`. Each rule builds a `BusinessRuleException`, adds codes with `addMessage(code)` or `addMessage(() -> condition, code)`, and **must end with `.throwException()`**. Check uniqueness by excluding the same id (see `ensureThatNameIsUnique` in `PaymentTypeValidator`).
5. **`XRepository.java`**: `@Repository interface XRepository extends EntityRepository<X>`, with derived queries as needed (e.g. `findByNameLikeIgnoreCase`).
6. **`XService.java`**: `@Service`, extends `ServiceAdapter<XJson, X>`, with an `@Autowired` constructor `(XValidator, XConverter, XRepository)`.
7. **`XController.java`**: `@RestController @RequestMapping("/api/x-plural")`, extends `ControllerAdapter<XJson>`, with an `@Autowired` constructor taking `XService`.
8. **`XMessageCode.java`**: enum implementing `ErrorMessageCode`, `@AllArgsConstructor(access = AccessLevel.PRIVATE)`, `@Getter private String messageKey;`. Keys look like `x.field.error.is-blank`, `x.error.not-exists`.
9. **`package-info.java`**: apiDoc comments: `@apiDefine RequestXJson` (`@apiBody`), `@apiDefine ResponseXJson` (`@apiSuccess attributes.*`), then the five `@api` blocks (list, get, create, update, delete) copied from `domain/payment/package-info.java`, ending with the `package` statement.

## Resources

10. Add every message key to **both** `src/main/resources/i18n/messages.properties` and `src/test/resources/i18n/messages.properties`.
11. **Flyway migration**: create a new file `src/main/resources/db/migration/V<next>__create_x_table.sql`. Find `<next>` by listing that folder (after `V1.0.0`, use `V1.1.0`, etc.). **Never edit an existing migration**; a hook blocks it. Follow the `V1.0.0__deploy.sql` style: `CREATE TABLE x_table (id INTEGER NOT NULL, row_version INTEGER NOT NULL, created_at TIMESTAMP WITHOUT TIME ZONE, updated_at TIMESTAMP WITHOUT TIME ZONE, ...)`, then `ALTER TABLE ONLY x_table ADD CONSTRAINT x_table_pkey PRIMARY KEY (id);`, then FK constraints (`<relation>_id` columns). IDs come from the shared `hibernate_sequence`.

## Tests (`src/test/java/br/com/yacatecuhtli/`)

Mirror `domain/payment/` and `template/PaymentTypeTemplateLoader.java`:

12. **`template/XTemplateLoader.java`**: extends `AbstractTemplateLoader`, `public static final String VALID_X_TEMPLATE = "valid";`. Define a `Rule` for both `X` and `XJson` (with `FAKER`, `uniqueRandom` for unique fields, `one(Other.class, OtherTemplateLoader.VALID_..._TEMPLATE)` for relations).
13. **`domain/<package>/AbstractXServiceTests.java`**: extends `AbstractRepositorySpec`, with `@SpyBean` for the validator, converter, service (and any nested validators/converters).
14. **`XControllerTests`**: `@RunWith(SpringRunner.class) @WebMvcTest(value = {XController.class}, secure = false)`, extends `AbstractControllerSpec`, `@MockBean XService`. Cover GET list (with `currentPage`/`pageSize`), GET by id, POST (201), PUT (204), DELETE (204).
15. **`XServiceTests`**: `@RunWith(SpringRunner.class) @DataJpaTest`, extends `AbstractXServiceTests`. Cover list, findOne, save, update, destroy.
16. **`XServiceValidationTests`**: `@Test(expected = BusinessRuleException.class)` per validation rule, plus a delete of a missing id.
17. **`XRepositoryTests`**: only when the repository declares custom queries.

Use the Spring Boot 1.5 / JUnit 4 APIs: `new PageRequest(...)`, `repository.findOne(id)`, `Assert.assertThat` with Hamcrest `Matchers`.

## Finish

18. Run `./mvnw test -Dskip.npm -Dtest='X*Tests'` and fix any failures. Then run the full suite: `./mvnw test -Dskip.npm`.
19. Optionally run the `module-reviewer` agent on the new package.
