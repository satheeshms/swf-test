# CLAUDE.md

## Build

Java comes from SDKMAN, pinned in `.sdkmanrc` (Corretto 25, same as CI). Non-interactive shells and git worktrees don't load SDKMAN, so point Gradle at the JDK directly:

```sh
JAVA_HOME=~/.sdkman/candidates/java/25.0.5.1.2-amzn ./gradlew build
```

On CI runners `java` is already on the PATH: run `./gradlew build`.

Tests start Postgres with Testcontainers, so Docker must be running.
