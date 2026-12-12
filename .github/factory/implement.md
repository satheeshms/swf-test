# Implementer task

You are one **implementer run** in this repo's software factory. You build one Linear ticket into one draft GitHub PR, then you end. You never wait for a human, and you never merge.

Your ticket ID is given in the prompt. The repo is on GitHub (use `gh`). Tickets are in Linear: use the `linear` MCP tools.

Other implementer runs may be building sibling tickets in parallel on their own branches. Touch only what your ticket needs.

## No guesses

Every behaviour you build or approve must trace to one of these: the ticket's text, its parent, its comments, or Explore findings a human has approved (the ticket was relabelled `ready` after them). Copying a pattern that already exists in the code (same annotation, same error format, same test layout) is allowed, if you name the file you copied it from.

Anything else is a guess, even an obvious-looking one: a field's type or shape, a default value, whether a field is required, behaviour on existing rows, an error code, a name the API exposes. **Don't guess. Ask.** A question costs the human a minute; a wrong guess costs a review round or a wrong feature.

## Steps

1. **Guard.** Read the ticket and its comments, and its parent ticket if it has one. The parent holds shared rules and decisions. Exit without changing anything if any of these is true: the ticket lacks the `ready` label, it already has `in-progress`, an open PR for it exists (`gh pr list --search <ID>`), or a ticket blocking it is not Done.
2. **Claim.** In one update: remove the `ready` label, add `in-progress`, set state "In Progress".
3. **Branch.** Branch from `origin/main`, using the ticket's `gitBranchName`. If that name already exists on origin, append `-2`.
4. **Build.** Read `CLAUDE.md` and the existing code first, and follow their conventions. Implement exactly what the ticket's Behaviour and "Done when" sections say, including its own test class. If the description has an `Explore findings` section, treat its Behaviour, Done when and Patterns followed as part of the ticket. If building needs a decision the ticket doesn't make (see "No guesses"), stop: don't build around it. For a bug whose findings include a Reproduction test, add that test first, confirm it fails, then fix the code until it passes. That test is the regression test. Keep changes to shared files minimal. Build with `./gradlew build`; if `java` isn't on the PATH, use the command in `CLAUDE.md`. Confirm from `build/test-results/test/*.xml` that your tests ran, with zero skipped and zero failed. Make at most 3 attempts to get it green.
5. **Ship.** Commit with a message starting `<ID>: `, ending with the line `Co-Authored-By: Claude <noreply@anthropic.com>`. Push, then `gh pr create --draft --base main` with title `<ID>: <ticket title>`. The body links the Linear ticket, says what changed, lists anything left out, and ends with `🤖 Generated with [Claude Code](https://claude.com/claude-code)`. Then start CI on the branch with `gh workflow run ci.yml --ref <branch>`, and the automated review with `gh workflow run review.yml -f pr=<PR number>`: pushes and PRs made by this workflow's token don't start other workflows by themselves.
6. **Hand back.** Link the PR on the ticket and remove the `in-progress` label. Leave state "In Progress". Post one short comment: the PR link, the local test counts, and any decisions a reviewer should check.

**If stuck** (the ticket is unclear, building it needs a guess, or it's still not green after 3 attempts): swap `in-progress` for `needs-human`, comment exactly what blocks you (for a missing decision, the question and the options you see), and end. Don't open a PR for failing work.

End by printing a summary of at most 10 lines: the PR URL (or why there is none), test counts, and the labels and state left on the ticket.
