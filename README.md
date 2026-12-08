# swf-test

Registry of projects onboarded to the **Software Factory**.

This repository stores the details of each project that has been onboarded, so there is one place to see what is in the Software Factory and how each project is set up.

## What goes here

One entry per onboarded project, with details such as:

- Project name and short description
- Owner / team and contact
- Source repository
- Onboarding date and current status

## Development

Java 25, Spring Boot 4.0, Gradle, Postgres 19. Docker must be running.

```sh
./gradlew build      # compile and test (tests start Postgres via Testcontainers)
./gradlew bootRun    # run locally (starts Postgres from compose.yaml)
```

Swagger UI is served at <http://localhost:8080/swagger-ui.html>. It loads `/openapi.yaml` on every page load and lets you execute requests (it fetches the Swagger UI assets from unpkg.com, so the browser needs internet access).

CI runs `./gradlew build` on every PR and push to `main` (`.github/workflows/ci.yml`).

## Adding a project

1. Create a branch.
2. Add the project's details.
3. Open a pull request for review.
