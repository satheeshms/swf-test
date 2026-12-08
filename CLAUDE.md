# CLAUDE.md

## Build

Java comes from SDKMAN, pinned in `.sdkmanrc` (Corretto 25, same as CI). Non-interactive shells don't load SDKMAN, so run Gradle like this:

```sh
source ~/.sdkman/bin/sdkman-init.sh && sdk env && ./gradlew build
```

Tests start Postgres with Testcontainers, so Docker must be running.
