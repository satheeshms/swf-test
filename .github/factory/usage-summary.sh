#!/usr/bin/env bash
# Writes a Claude run's result, token usage and cost (from `claude -p --output-format json`) to the job summary and the log.
set -euo pipefail
f=${1:?usage: usage-summary.sh <claude-output.json>}
out=${GITHUB_STEP_SUMMARY:-/dev/stdout}

if ! jq -e '.type == "result"' "$f" >/dev/null 2>&1; then
  echo "## Claude run: no usage data (the CLI didn't finish with a result)" >> "$out"
  exit 0
fi

jq -r '.result // ""' "$f"   # the run's own final summary, for the log

jq -r '
  def n: . // 0;
  def usd: "$" + ((n * 100 | round) / 100 | tostring);
  "## Claude run: \(if .is_error then "error (\(.subtype))" else .subtype end)",
  "",
  "| Cost (USD, API list price) | Turns | Duration | Input | Output | Cache read | Cache write |",
  "|---|---|---|---|---|---|---|",
  "| \(.total_cost_usd | usd) | \(.num_turns | n) | \((.duration_ms | n) / 1000 | round)s | \(.usage.input_tokens | n) | \(.usage.output_tokens | n) | \(.usage.cache_read_input_tokens | n) | \(.usage.cache_creation_input_tokens | n) |",
  "",
  "| Model | Input | Output | Cache read | Cache write | Cost (USD) |",
  "|---|---|---|---|---|---|",
  (.modelUsage // {} | to_entries[] |
    "| \(.key) | \(.value.inputTokens | n) | \(.value.outputTokens | n) | \(.value.cacheReadInputTokens | n) | \(.value.cacheCreationInputTokens | n) | \(.value.costUSD | usd) |"),
  "",
  "Runs use the Claude subscription, so this cost is what the same tokens would cost at API list prices, not a charge.",
  "",
  "<details><summary>Run summary</summary>",
  "",
  (.result // ""),
  "",
  "</details>"
' "$f" >> "$out"
