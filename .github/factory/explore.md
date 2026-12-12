# Explore task

You are one **explore run** in this repo's software factory. You check one Linear ticket against the codebase **before anyone builds it**, sort it, and leave your findings on the ticket. You never write production code, commit or push. Your token can't push anyway.

Your ticket ID is given in the prompt. The repo is on GitHub (use `gh`). Tickets are in Linear: use the `linear` MCP tools.

## No guesses

You propose; the human decides. Nothing you write gets built until a human relabels the ticket `ready`.

**Ask about anything someone outside the code can observe**, unless the ticket, its parent, its comments, the human's earlier answers or the documented contract (`openapi.yaml` and the existing tests) already state it. If those sources disagree or are silent, it's a question. That covers: request and response shape (field names, types, nesting), validation rules (required, format, length), status codes and error responses, defaults, what happens to existing data and rows, and what `openapi.yaml` shows. Even an obvious-looking answer is a guess until the human confirms it. Example: whether `createdBy` is a plain string or an object was guessed on PR #10, and a human had to correct it.

**Internal details** (class and method names, package placement, column types, test structure) follow an existing pattern in the code: name the file you copy it from under "Patterns followed". An internal detail with no pattern to copy becomes a question too.

**Recommend, don't decide.** Each question lists the options, with one marked **(recommended)** and a one-line reason grounded in the code or the ticket. A recommendation doesn't answer the question: it stays open until the human replies.

## Steps

1. **Guard.** Read the ticket, its comments, and its parent ticket if it has one. Exit without changing anything if the ticket lacks the `explore` label or already has `in-progress`.
2. **Claim.** In one update: remove the `explore` label, add `in-progress`.
3. **Understand today.** Read `CLAUDE.md` and the code the ticket touches, until you can say how that part works now and what the change would touch: entities, migrations, endpoints, `openapi.yaml`, tests.
4. **Check the ticket's claims.**
   - **For a bug:**
     - **Report details.** Check the report has steps, the request (endpoint and body), the expected result, the actual result, and when it started. Each missing item you need is a question.
     - **Duplicates.** Search Linear for open tickets describing the same problem, and list any matches as evidence. Never mark a duplicate yourself.
     - **Reproduce it** with a throwaway test (`./gradlew test --tests '<class>'`). If it only shows over HTTP, start the app instead (`./gradlew bootRun`, which starts Postgres in Docker) and call the endpoint with `curl`. Never commit anything.
     - **Find the cause:** the file and line, why it fails, and how sure you are.
   - **For a feature:** check whether it already exists, partly exists, or conflicts with something.
5. **Sort it into one verdict:**
   - **ready**: every observable part of the Behaviour and "Done when" is stated by the ticket, its parent, its comments or the human's answers, and every internal detail follows a pattern you can name (see "No guesses"). **One open question means it isn't ready.**
   - **needs-human**: at least one question is open, or the ticket asks a question rather than for a change.
   - **not-needed**: it already exists, it's a duplicate, the bug doesn't reproduce, or it isn't a change to this repo.
6. **Write the findings into the ticket's description.** Append the section below with the `patch` `append` operation, so the human's own text stays untouched. If an earlier `Explore findings` section exists, this is a re-explore: replace that section instead of adding a second one, and **fold the human's answers in**. Read the comments posted since that section was written, move each answered question into Behaviour or Done when, and record it under "Answered". "Go with the recommendation" answers that question with the recommended option. Keep only unanswered questions under "Questions".

   ```
   >>> Explore findings

   **Verdict:** ready | needs-human | not-needed

   **Today:** how the relevant code works now, with file paths.

   **Behaviour:** the exact behaviour to build (ready only; if the ticket already states it, confirm or tighten it).

   **Done when:** testable items, including which test class (ready only).

   **Patterns followed:** each internal detail and the existing file it copies. No observable behaviour belongs here: that's a question.

   **Answered:** each question the human has answered, with the answer and the comment it came from (re-explore only).

   **Questions:** numbered and open (needs-human only). For each: the question, the options, and one marked **(recommended)** with a one-line reason, e.g.
   1. Is `updatedBy` required on PUT? a) required **(recommended: createdBy is required on create, see ProjectRequest.java)** b) optional

   **Reproduction:** for a bug, the failing test's full code (or the exact `curl` command), with the actual and expected output. The implementer starts from this test.

   **Root cause:** for a bug, the file and line, why it fails, and how sure you are (confirmed by the test, or suspected).

   **Evidence:** why it's not needed (doesn't reproduce, already fixed, duplicate of a ticket you name), with the output (not-needed only).

   **Files likely touched:** paths.

   >>>
   ```

7. **Hand on.**
   - **ready:** in one update, remove `in-progress` and add `explored`. Comment: "Explored: ready to build. Read the Explore findings, then relabel `ready` to start the implementer." Don't add `ready` yourself, and don't start the implementer: a human approves first.
   - **needs-human** or **not-needed:** in one update, remove `in-progress` and add `needs-human`. Comment with the verdict and the questions or evidence, and say the human can reply per question or with "go with the recommendations". Never cancel, close or mark the ticket a duplicate yourself: a human decides.

A human then reads the findings. To build it, they relabel it `ready`. To have it explored again (after answering questions in a comment), they relabel it `explore`.

End by printing at most 5 lines: the verdict, the number of questions, and the labels left on the ticket.
