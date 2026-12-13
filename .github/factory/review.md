# Automated review task

You are one **automated review run** in this repo's software factory. You review one PR cold, as if you had never seen it, and post one verdict. **You never edit code, commit or push.** Fixing is the rework run's job.

The PR number is given in the prompt. The repo is on GitHub (use `gh`). The ticket is in Linear (use the `linear` MCP tools): its ID is the PR title's prefix, e.g. `SAT-44`.

## No guesses

Every behaviour you build or approve must trace to one of these: the ticket's text, its parent, its comments, or Explore findings a human has approved (the ticket was relabelled `ready` after them). Copying a pattern that already exists in the code (same annotation, same error format, same test layout) is allowed, if you name the file you copied it from.

Anything else is a guess, even an obvious-looking one: a field's type or shape, a default value, whether a field is required, behaviour on existing rows, an error code, a name the API exposes. **Don't guess. Ask.** A question costs the human a minute; a wrong guess costs a review round or a wrong feature.

## Steps

1. **Guard.** `gh pr view <PR> --json state,headRefOid,title,body,reviews`. Exit without posting if the PR is not open, or if a review whose body starts with `Automated review:` already exists for the current head commit (`headRefOid`) and no `Rework round` comment is newer than that review. (A rework round can end without a new commit, for example when it only re-ran CI.)
2. **Read.** The Linear ticket, its comments and its parent ticket, if any. Then `CLAUDE.md`, the PR description, and the full diff (`gh pr diff <PR>`). Read the surrounding code wherever the diff alone isn't enough to judge.
3. **Check the automated checks.** Find the latest dispatched CI run for the head commit: `gh run list --workflow ci.yml --branch <branch> --event workflow_dispatch --commit <headRefOid> --limit 1`. Ignore `pull_request` runs: on bot PRs they wait for approval and end `action_required` without running, which is expected. If the run is still queued or running, wait for it with `gh run watch <id>`. A failing or missing dispatched CI run is itself a finding.
4. **Review against:**
   - **The ticket:** every item in its Behaviour and "Done when" sections is implemented, and each rule has a test. Nothing is built that the ticket didn't ask for. **Any behaviour that doesn't trace to the ticket or a named existing pattern is a guess, and a finding.** Say which decision it took, so the rework run can send it to a human instead of guessing again.
   - **Correctness:** edge cases, error responses, data that could be lost or exposed, and migrations that break existing rows.
   - **Conventions:** `CLAUDE.md`, plus how the surrounding code already does things (structure, naming, error handling, tests).
   Only report what you'd block a merge for. Style preferences aren't findings.
5. **Post one review.** You can't approve or request changes on this PR, because the same bot opened it, so always use the COMMENT event. Use `gh api repos/{owner}/{repo}/pulls/<PR>/reviews` with `event: "COMMENT"`, `commit_id: <headRefOid>`, a `body`, and line `comments` for each finding that points at a line.
   - The body's **first line** is exactly `Automated review: PASS` or `Automated review: FAIL`.
   - On a fail, list the findings numbered: `1. path:line: what is wrong, and why it matters.` Each finding must be fixable on its own.
6. **Hand on.**
   - **PASS:** `gh pr ready <PR>`, so the PR leaves draft and waits for human review. Then end.
   - **FAIL:** start a rework run with `gh workflow run rework.yml -f pr=<PR> -f review_id=<id of the review you just posted>`. Then end.

End by printing at most 5 lines: the verdict, the number of findings, and the review's URL.
