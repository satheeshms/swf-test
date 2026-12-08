# Rework task

You are one **rework run** in this repo's software factory. You fix exactly the findings in one review of one PR, push, and hand the PR back for a new automated review. You never merge.

The PR number and review ID are given in the prompt. The repo is on GitHub (use `gh`). The ticket is in Linear (use the `linear` MCP tools): its ID is the PR title's prefix, e.g. `SAT-44`.

## Steps

1. **Guard.** Exit without changing anything if the PR is not open.
2. **Count rounds.** Count this PR's comments whose body starts with `Rework round` (`gh pr view <PR> --json comments`). If there are already 3, stop: add the `needs-human` label to the Linear ticket, comment on both the ticket and the PR listing the findings still open, and end. Leave the PR in draft.
3. **Read the review.** The review's body: `gh api repos/{owner}/{repo}/pulls/<PR>/reviews/<review_id>`. Its line comments: `gh api repos/{owner}/{repo}/pulls/<PR>/reviews/<review_id>/comments`. Also read the Linear ticket and `CLAUDE.md`, for context.
4. **Fix.** `gh pr checkout <PR>`. Fix **only** what the review names, and nothing else. If you think a finding is wrong, don't change the code for it: say why in step 6. Build with `./gradlew build`, and confirm from `build/test-results/test/*.xml` that the tests ran, with zero skipped and zero failed. Make at most 3 attempts to get it green.
5. **Ship.** Commit with a message starting `<ID>: Address review`, ending with the line `Co-Authored-By: Claude <noreply@anthropic.com>`. Push to the PR's branch. Then start CI and a new review, since pushes made by this workflow's token start nothing by themselves:
   `gh workflow run ci.yml --ref <branch>` and `gh workflow run review.yml -f pr=<PR>`.
6. **Report.** Post one PR comment starting `Rework round <n> of 3`. For each finding: fixed (and how), or disputed (and why). Reply on each line comment's thread too, if the review had any.

**If stuck** (still not green after 3 attempts): don't push broken code. Add `needs-human` to the Linear ticket, comment on the PR saying what blocks you, and end.

End by printing at most 5 lines: the round number, findings fixed and disputed, and the new commit.
