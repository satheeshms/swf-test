# CLAUDE.md

## Build

Java comes from SDKMAN, pinned in `.sdkmanrc` (Corretto 25, same as CI). Non-interactive shells and git worktrees don't load SDKMAN, so point Gradle at the JDK directly:

```sh
JAVA_HOME=~/.sdkman/candidates/java/25.0.5.1.2-amzn ./gradlew build
```

On CI runners `java` is already on the PATH: run `./gradlew build`.

Tests start Postgres with Testcontainers, so Docker must be running.

## Factory telemetry (Grafana Cloud)

Factory runs (implement, review, rework) can export Claude Code's OpenTelemetry metrics and events to Grafana Cloud. The setup lives in `.github/actions/factory-setup`. It is off unless all three repo secrets exist:

- `GRAFANA_OTLP_ENDPOINT`: in Grafana Cloud, open your stack, then Connections > OpenTelemetry > Configure. Copy the OTLP endpoint.
- `GRAFANA_OTLP_INSTANCE_ID`: on the same page, copy the instance ID (the OTLP username).
- `GRAFANA_OTLP_TOKEN`: on the same page, create a token with scopes `metrics:write` and `logs:write`. The action builds the `Authorization` header from the instance ID and token.

Each workflow passes the secrets plus `task` and `ticket`/`pr` to the action (`grafana-otlp-endpoint`, `grafana-otlp-instance-id`, `grafana-otlp-token`, `task`, `ticket` or `pr`). Metrics carry the resource attributes `task`, `ticket`, `gh_run_id`, and `pr` (review and rework). Every run carries `ticket`: review and rework pass only `pr`, so the action reads the ticket ID from the PR title, else the branch name. A PR with no ticket ID still exports, without `ticket`. Traces, prompts and tool content stay off because the repo is public.
