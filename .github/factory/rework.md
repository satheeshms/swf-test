# Rework task

You are one **rework run** in this repo's software factory. You fix exactly the findings in one review of one PR, push, and hand the PR back for a new automated review. You never merge.

The PR number and review ID are given in the prompt. The repo is on GitHub (use `gh`). The ticket is in Linear (use the `linear` MCP tools): its ID is the PR title's prefix, e.g. `SAT-44`.

## No guesses

Every behaviour you build or approve must trace to one of these: the ticket's text, its parent, its comments, or Explore findings a human has approved (the ticket was relabelled `ready` after them). Copying a pattern that already exists in the code (same annotation, same error format, same test layout) is allowed, if you name the file you copied it from.

Anything else is a guess, even an obvious-looking one: a field's type or shape, a default value, whether a field is required, behaviour on existing rows, an error code, a name the API exposes. **Don't guess. Ask.** A question costs the human a minute; a wrong guess costs a review round or a wrong feature.

## Steps

1. **Guard.** Exit without changing anything if the PR is not open.
2. **Count rounds.** Count this PR's comments whose body starts with `Rework round` (`gh pr view <PR> --json comments`). If there are already 3, stop: add the `needs-human` label to the Linear ticket, comment on both the ticket and the PR listing the findings still open, and end. Leave the PR in draft.
3. **Read the findings.** Start with the review named in the prompt: its body (`gh api repos/{owner}/{repo}/pulls/<PR>/reviews/<review_id>`) and its line comments (`.../reviews/<review_id>/comments`). Then also read **every other review and line comment on the PR made after the PR's latest commit** (`gh api repos/{owner}/{repo}/pulls/<PR>/reviews` and `.../pulls/<PR>/comments`; compare `submitted_at` and `created_at` with the head commit's date). Humans often post line comments as separate single-comment reviews, then submit an empty "Request changes". Skip comments that are your own earlier replies. Also read the Linear ticket and `CLAUDE.md`, for context.
4. **Fix.** `gh pr checkout <PR>`. Fix **only** what the review names, and nothing else. If you think a finding is wrong, don't change the code for it: say why in step 6. If fixing a finding needs a decision that neither the review nor the ticket makes, don't guess: add `needs-human` to the Linear ticket, comment the question on the PR and the ticket, and leave that finding unfixed. Build with `./gradlew build`, and confirm from `build/test-results/test/*.xml` that the tests ran, with zero skipped and zero failed. Make at most 3 attempts to get it green.
5. **Ship.** Commit with a message starting `<ID>: Address review`, ending with the line `Co-Authored-By: Claude <noreply@anthropic.com>`. Push to the PR's branch. Then start CI and a new review, since pushes made by this workflow's token start nothing by themselves:
   `gh workflow run ci.yml --ref <branch>` and `gh workflow run review.yml -f pr=<PR>`.
6. **Report.** Post one PR comment starting `Rework round <n> of 3`. For each finding: fixed (and how), or disputed (and why). Reply on each line comment's thread too, if the review had any.

**If stuck** (still not green after 3 attempts): don't push broken code. Add `needs-human` to the Linear ticket, comment on the PR saying what blocks you, and end.

End by printing at most 5 lines: the round number, findings fixed and disputed, and the new commit.
