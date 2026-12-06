# [Platform] Create the shared parent POM `bank-platform-parent`

**Type:** Technical story  **Labels:** `platform`, `spring-boot-migration`, `security`  **Priority:** TBD

## Context
Each back-end application declares its own Spring Boot and library versions (Lombok, commons-lang3, Jackson…), hard-coded, duplicated or diverging. Fixing a CVE means editing N POMs across N repositories.

## Goal
Create a single parent POM, published to Artifactory, that centralises versions, build configuration and security rules. A CVE is fixed once in the parent; each application only bumps its `<parent>` version.

## Requirements
1. New repository `bank-platform`, artifact `com.bank.platform:bank-platform-parent` (packaging `pom`), semantic versioning.
2. The parent inherits from `spring-boot-starter-parent`: this is the **only place** where the Spring Boot version is written.
3. `java.version` = 25.
4. `dependencyManagement` + properties for libraries **not managed** by Spring Boot (commons-io, Guava…).
5. Overrides of Spring Boot-managed versions, through the official version properties, only to fix a CVE, each with a comment naming the CVE. Example: `commons-lang3.version` = 3.18.0 for CVE-2025-48924.
6. `pluginManagement`: annotation processors declared explicitly (Lombok, `spring-boot-configuration-processor`), which is mandatory from JDK 23 onwards.
7. Maven Enforcer rules inherited by every application:
   - Maven ≥ 3.6.3, Java ≥ 25;
   - `banDuplicatePomDependencyVersions`;
   - `bannedDependencies`: `log4j-core` < 2.17.1, `log4j:log4j`, `commons-lang3` < 3.18.0, `commons-io` < 2.14.0, `javax.servlet` / `javax.persistence` / `javax.validation`.
8. Artifactory `distributionManagement` (releases / snapshots).
9. **Not allowed in the parent:** business code and a `<dependencies>` section. The parent only manages versions; each application picks its own starters.
10. README: usage, release process, CVE scenarios (attached: *README projet 2 - scenarios CVE.md*).

## Acceptance criteria
- [ ] `mvn clean deploy` publishes `bank-platform-parent:1.0.0` to Artifactory.
- [ ] A pilot application inherits from the parent and builds **with no library `<version>`** in its POM.
- [ ] `mvn help:effective-pom` shows the Spring Boot version and Java 25 coming from the parent.
- [ ] `mvn dependency:tree` shows commons-lang3 3.18.0.
- [ ] The pilot build **fails** if: JDK < 25; `commons-io` 2.6 is forced; `log4j-core` 2.14.1 is added.
- [ ] Changing a version in the parent and releasing 1.0.1 is enough: the application gets the fix by changing only its `<parent>` version.
- [ ] README reviewed and approved by the team.

## Out of scope
- Migrating existing applications (one ticket per application).
- Internal starters (e.g. HTTP audit): separate tickets. The parent only manages their version.

## Open questions
- **Target Spring Boot version.** Open-source support for the 3.5 line ended in June 2026. Staying on 3.5 requires commercial support (Tanzu or a third party); otherwise, target the 4.x line.
- Maven version on CI (3.6.3 minimum, 3.9.x recommended).
- Exact Artifactory repository names and final groupId.

## Proposed sub-tasks
1. Create the repository and the parent POM (requirements 1–6).
2. Add the Enforcer rules and the Artifactory configuration (requirements 7–8).
3. Validate on a pilot application (acceptance criteria).
4. Write the README and the release process (requirement 10).
