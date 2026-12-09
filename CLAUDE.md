# CLAUDE.md

## Build

Java comes from SDKMAN, pinned in `.sdkmanrc` (Corretto 25, same as CI). Non-interactive shells and git worktrees don't load SDKMAN, so point Gradle at the JDK directly:

```sh
JAVA_HOME=~/.sdkman/candidates/java/25.0.5.1.2-amzn ./gradlew build
```

On CI runners `java` is already on the PATH: run `./gradlew build`.

Tests start Postgres with Testcontainers, so Docker must be running.

## Factory telemetry (Grafana Cloud)

Factory runs (implement, review, rework) can export Claude Code's OpenTelemetry metrics and events to Grafana Cloud. The setup lives in `.github/actions/factory-setup`. It is off unless both repo secrets exist:

- `GRAFANA_OTLP_ENDPOINT`: in Grafana Cloud, open your stack, then Connections > OpenTelemetry > Configure. Copy the OTLP endpoint.
- `GRAFANA_OTLP_HEADERS`: on the same page, create a token with scopes `metrics:write`, `logs:write` and `traces:write`. Copy the generated header, `Authorization=Basic%20<base64 of instanceID:token>`, unchanged.

Each workflow passes the secrets plus `task` and `ticket`/`pr` to the action (`grafana-otlp-endpoint`, `grafana-otlp-headers`, `task`, `ticket` or `pr`). Metrics carry the resource attributes `task`, `ticket` or `pr`, and `gh_run_id`. Traces, prompts and tool content stay off because the repo is public.
