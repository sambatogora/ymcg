# [Migration] Migrate `<application-name>` from Spring Boot 2.3 / Java 8 to Spring Boot 3.5.16 / Java 25

**Type:** User Story  **Epic:** Spring Boot 3 / Java 25 platform migration  **Labels:** `spring-boot-migration`, `java-25`
**Link:** depends on *[Platform] Create the shared parent POM `bank-platform-parent`*

## User story
**As a** development team,
**I want** to migrate the application from Spring Boot 2.3.0 / Java 8 to Spring Boot 3.5.16 / Java 25,
**so that** we leave a stack that no longer receives security fixes and join the shared platform.

## Context
- Current state: Java 8, Spring Boot 2.3.0. The 2.x line has had no open-source support since 2.7.18 (November 2023).
- Target: Spring Boot 3.5.16 (supports Java 17 to Java 25) and Java 25.
- Once migrated, the application inherits from `bank-platform-parent` (linked ticket).

## Rules to follow (official migration guide)
1. **Do not jump straight to 3.5.** Upgrade one minor version at a time. For each version, read the *"Upgrading from Spring Boot X"* section of its Release Notes: the Spring documentation asks you to review the notes of every version you skip.
2. **Go through the latest 2.7.x (2.7.18) before 3.0**, as the 3.0 migration guide requires.
3. **Switch to Java 17 while on 2.7.18** (it supports Java 8 to 21), because Spring Boot 3.0 requires Java 17 or later. Java 25 comes last, on 3.5.16.
4. **Remove deprecated API usage at every step**: deprecated APIs are removed in later versions.
5. **Add `spring-boot-properties-migrator`** (`runtime` scope) for the whole migration. It reports renamed and removed properties. **Remove it at the end.**
6. **Each step must be stable before the next one:** green build, green tests, one MR or tagged commit per step.

## Migration path and key points

| # | Step | Java | Main points of attention | Reference |
|---|---|---|---|---|
| 1 | 2.3.0 → **2.4.x** | 8 | New config file processing (profiles; fallback option `spring.config.use-legacy-processing`); JUnit 4 engine (`junit-vintage-engine`) removed from `spring-boot-starter-test`; Logback properties renamed; Flyway 7 | [2.4 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.4-Release-Notes) |
| 2 | 2.4 → **2.5.x** | 8 | SQL initialization: `spring.sql.init.*`; `data.sql` now runs before Hibernate, hence `spring.jpa.defer-datasource-initialization=true`; `/info` no longer exposed by default; `message` removed from error responses | [2.5 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.5-Release-Notes) |
| 3 | 2.5 → **2.6.x** | 8 | **Circular references prohibited** by default; **`PathPatternParser`** is the Spring MVC default (affects `mvcMatchers` and Springfox); `env` contributor of `/info` disabled | [2.6 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.6-Release-Notes) |
| 4 | 2.6 → **2.7.18** | 8 | Auto-configurations: `AutoConfiguration.imports` file; **H2 2.x incompatible** with 1.4; `WebSecurityConfigurerAdapter` deprecated, replaced by `SecurityFilterChain`; Flyway modules per database; encryption on by default with the SQL Server 10 driver | [2.7 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-2.7-Release-Notes) |
| 5 | **Java 8 → 17** on 2.7.18 | 17 | JDK and CI/Docker images; Java 17-compatible third-party libraries; recommended: move to Spring Security 5.8 before 3.0 | [3.0 Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide) |
| 6 | 2.7.18 → **3.0.x** | 17 | **`javax.*` → `jakarta.*`**; Spring Security 6; Hibernate 6.1 (groupId `org.hibernate.orm`); trailing-slash URLs no longer matched by default; Spring Batch 5 (`@EnableBatchProcessing` discouraged); no more `spring.factories` for auto-configurations; renamed properties (Redis, Actuator, Micrometer) | [3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide) |
| 7 | 3.0 → **3.1.x** | 17 | Apache HttpClient 4 no longer managed → HttpClient 5; `maven.compiler.release`; Hibernate 6.2; health groups validated at startup | [3.1 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.1-Release-Notes) |
| 8 | 3.1 → **3.2.x** | 17 | **Compiling with `-parameters` is mandatory** (parameter names); new nested-jar loader; H2 2.2; Jetty 12 | [3.2 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.2-Release-Notes) |
| 9 | 3.2 → **3.3.x** | 17 | Flyway 10: one module per database; Prometheus client 1.x; Dropwizard Metrics version no longer managed | [3.3 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.3-Release-Notes) |
| 10 | 3.3 → **3.4.x** | 17 | `@MockBean` / `@SpyBean` deprecated → `@MockitoBean` / `@MockitoSpyBean`; nested `@ConfigurationProperties` validation follows the spec (`@Valid`); graceful shutdown; APIs deprecated in 3.2 removed | [3.4 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.4-Release-Notes) |
| 11 | 3.4 → **3.5.16** | 17 | `heapdump` not accessible by default; `.enabled` properties strictly `true`/`false`; profile naming rules; `applicationTaskExecutor` bean name only | [3.5 Release Notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.5-Release-Notes) |
| 12 | **Java 17 → 25** on 3.5.16 | 25 | JDK 25 in CI and at runtime; annotation processors (Lombok…) declared explicitly in `maven-compiler-plugin` (mandatory since JDK 23); switch to `bank-platform-parent` | Platform ticket |

**Recommended tools:** OpenRewrite recipes (`org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_5`, `org.openrewrite.java.migrate.UpgradeToJava25`) to automate part of the steps, always reviewed; `spring-boot-properties-migrator`; IntelliJ IDEA migration assistant.

**Cross-cutting points:**
- Check compatibility of dependencies **not managed** by Spring Boot (Spring Cloud, Springfox → springdoc, drivers, internal libraries).
- Check test coverage **before** starting: it is the safety net for every step.

## Acceptance criteria
- [ ] The application builds, starts and passes all its tests on **Java 25 / Spring Boot 3.5.16**.
- [ ] The path above was followed: one MR or tag per step, each with a green build and green tests.
- [ ] No Jakarta EE `javax.*` imports left (`javax.persistence`, `javax.validation`, `javax.servlet`…).
- [ ] No usage of deprecated Spring Boot / Spring APIs left.
- [ ] `spring-boot-properties-migrator` removed, and no obsolete-property warning at startup.
- [ ] Non-regression tests of the main user journeys validated in the acceptance environment.
- [ ] The application inherits from `bank-platform-parent` and declares no library version.

## Points of attention
- **3.5 support:** open-source support for the 3.5 line ended in June 2026. Confirm the support strategy (commercial contract) or a later move to 4.x (see the platform ticket).
- **Out of scope:** migration to Spring Boot 4.x.

## References
- 3.0 Migration Guide: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
- Upgrading Spring Boot (official documentation): https://docs.spring.io/spring-boot/upgrading.html
- Release Notes per version: https://github.com/spring-projects/spring-boot/wiki ("Spring-Boot-2.x / 3.x-Release-Notes" pages)
