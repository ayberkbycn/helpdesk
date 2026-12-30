# External Dependencies and Licenses

The project guide (section 15) asks that relevant licenses and external dependencies are documented. This list
covers the dependencies declared in `pom.xml`, the build and runtime images in `Dockerfile` and
`docker-compose.yml`, and the external services used for development.

- **Release:** `v1.0.0`
- **Versions:** the versions of the Spring libraries and of most test libraries are managed by the Spring Boot
  3.5.0 parent (`spring-boot-starter-parent`); versions set explicitly in `pom.xml` are named below.
- **How the licenses were determined:** from the public license of each project, not with an automated license
  scanner. Before any use outside the course, run a license report (for example the `license-maven-plugin`) on
  the full dependency tree.

## Runtime libraries (part of the application)

| Dependency (`pom.xml`) | Used for | License |
| --- | --- | --- |
| `spring-boot-starter-web` (Spring Framework, Spring MVC, embedded Apache Tomcat, Jackson) | REST API | Apache License 2.0 |
| `spring-boot-starter-validation` (Hibernate Validator) | Input validation | Apache License 2.0 |
| `spring-boot-starter-actuator` | Health endpoint (NFR-04) | Apache License 2.0 |
| `spring-boot-starter-data-jpa` (Spring Data JPA, Hibernate ORM 6) | Persistence | Spring Data: Apache License 2.0; Hibernate ORM 6: GNU LGPL 2.1 |
| `flyway-core`, `flyway-database-postgresql` (Flyway Community) | Database migrations V1–V5 | Apache License 2.0 |
| `org.postgresql:postgresql` (PostgreSQL JDBC driver) | Database driver | BSD 2-Clause |

## Test and build tools (not part of the delivered application)

| Dependency | Used for | License |
| --- | --- | --- |
| `spring-boot-starter-test` (JUnit 5, AssertJ, Hamcrest, Mockito, JsonPath, Spring Test) | Unit, API and acceptance tests | JUnit 5: Eclipse Public License 2.0; Mockito: MIT; Hamcrest: BSD 3-Clause; AssertJ, JsonPath, Spring Test: Apache License 2.0 |
| `spring-boot-testcontainers`, Testcontainers 1.21.4 (`junit-jupiter`, `postgresql`) | Integration tests with PostgreSQL in Docker | Testcontainers: MIT; Spring Boot module: Apache License 2.0 |
| JaCoCo 0.8.13 (`jacoco-maven-plugin`) | Coverage report | Eclipse Public License 2.0 |
| `spring-boot-maven-plugin`, Apache Maven | Build and packaging | Apache License 2.0 |

## Container images

| Image | Used for | License of the main software |
| --- | --- | --- |
| `maven:3.9-eclipse-temurin-21` | Build stage of `Dockerfile` | Maven: Apache License 2.0; Eclipse Temurin (OpenJDK): GPL 2.0 with Classpath Exception |
| `eclipse-temurin:21-jre` | Runtime stage of `Dockerfile` | GPL 2.0 with Classpath Exception |
| `postgres:16-alpine` | Database in `docker-compose.yml` | PostgreSQL License |

The images also contain operating system packages under their own licenses.

## External services (development only)

| Service | Used for | Note |
| --- | --- | --- |
| GitHub (repository, pull requests, Actions, Container Registry) | Version control, review, CI, image registry | Free plan of the repository owner |
| Jira (Atlassian) | Kanban board | Export in `docs/process/jira-export/` |
| Claude (Anthropic) | AI assistance | Use recorded in `docs/process/ai-usage-log.md` |

The application itself calls no external service at runtime.

## License of this project

The repository declares no license of its own: it is a course project, and no permission to reuse the code is
given. All data in the repository is synthetic (users `requester1`, `manager1`, `tech1` and so on; the simulated
client).
