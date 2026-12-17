# Stock Trades API — Extend & Harden (Spring Boot Assessment)

This is a **brownfield** back-end assessment. You inherit a partially working Spring Boot service for brokerage **stock trades**. Your job is to **diagnose defects**, **restore contract compliance**, **implement missing behaviour**, and **design and build a new capability** from a requirement.

AI tools are **allowed**, but the submission is scored on **your judgment, debugging, design, and ability to defend choices**—not on whether a generated greenfield CRUD app compiles. Copy-paste solutions that only satisfy public tests without Phase B or evidence of understanding will not receive a Senior rating.

---

## Technologies

- Java **21+**
- Spring Boot **3.x**
- Maven
- H2 (default) or another documented RDBMS
- JUnit 5/Jupiter

---

## Time Limit

**120 minutes (2 hours).**

Use this as a rough guide — adjust based on your pace, but stay within the limit:

| Phase | Suggested Time |
|-------|---------------|
| Phase A — Repair & complete | 60–75 minutes |
| Phase B — Design & build | 45–60 minutes |

Prioritise fixing failing public tests first, then Phase B, then polish. A complete Phase B with clear design reasoning carries more weight than perfect polish on Phase A alone.

---

## Assessment Phases

| Phase | What | Automated tests given? |
|-------|------|------------------------|
| **A — Repair & complete** | Fix starter bugs; implement stubbed price endpoint | **Yes** — public suite in `src/test/java` |
| **B — Design & build** | User portfolio summary from [PHASE_B.md](PHASE_B.md) | **No** — you write spec + tests |
| **Live (after submit)** | 60–90 min pairing extending your Phase B with a new requirement | Interviewer-led — **required for final outcome** |

**Important:** Passing Phase A means you proceed to the live session. Your final outcome is determined by the quality of your Phase B work and live session performance together — not by Phase A alone.

If you run out of time on Phase B, submit what you have. A partial Phase B with a clear `API.md` and honest `APPROACH.md` is better than no Phase B at all.

---

## What You Receive (Starter)

- A **partially working** API (`TradeController`, `TradeService`, `StockPriceService` stub).
- **Public verification tests** (`TestSuite`) — run with `mvn clean test`.
- [CONTRACT_PUBLIC.md](CONTRACT_PUBLIC.md) — Phase A observable behaviour for endpoints under test.
- [PHASE_B.md](PHASE_B.md) — prose requirement for the feature you design.

**You do not receive:** hidden evaluator tests, the full internal contract, or Phase B acceptance tests.

---

## What You Must Deliver

| # | Deliverable | Required |
|---|-------------|----------|
| 1 | **Working Phase A API** — public `mvn clean test` **PASS** | Yes |
| 2 | **`README.md`** — build, run (port **8000**), test, base path | Yes |
| 3 | **`CHANGES.md`** — bugs found, how you diagnosed them, what you changed | Yes |
| 4 | **`APPROACH.md`** — design decisions, trade-offs, code-linked evidence | Yes |
| 5 | **`API.md`** — your REST specification for Phase B | Yes |
| 6 | **Phase B implementation** — matches `API.md` | Yes |
| 7 | **Candidate tests** — min. **5** tests you wrote for Phase B logic (under `src/test/java/.../candidate/`) | Yes |
| 8 | **Price/aggregation unit tests** — min. **3** cases for highest/lowest logic (normal, empty range, edge) | Yes |

Optional: Docker, OpenAPI, pagination, etc. — document in `APPROACH.md` if present.

---

## Immediate rejection

| Violation | Consequence |
|-----------|-------------|
| `APPROACH.md`, `CHANGES.md`, or `API.md` missing | **Fail** — incomplete submission |
| Public `mvn clean test` fails | **Fail** — Phase A not complete |
| Verification tests removed or disabled | **Fail** |
| Phase B absent and no `API.md` | **Caps outcome** — live session required to determine result |
| `API.md` contradicts implementation | **Caps outcome** — design coherence is evaluated |

---

## Phase A — Repair Checklist (Guidance)

Public tests currently fail. Use [CONTRACT_PUBLIC.md](CONTRACT_PUBLIC.md) as a guide to complete Phase A. 

Expected defect areas (non-exhaustive):
1. **Trade listing order** — contract requires ascending `id`.
2. **Date-range filters** — inclusive `yyyy-MM-dd` boundaries (GMT).
3. **Duplicate trade ID** — must return **400**, not persist twice.
4. **Price endpoint** — stubbed; implement min/max aggregation per [CONTRACT_PUBLIC.md](CONTRACT_PUBLIC.md).
5. **Error handling** — appropriate **400**/**404**; no stack traces to clients.

**MUST** Document each fix in **`CHANGES.md`** .

**Note to candidates**: This assessment evaluates your design judgment; identify, document, and improve any code that does not follow established best practices.

---

## Phase B — Design Requirement

Read **[PHASE_B.md](PHASE_B.md)**. You design the REST contract, document it in `API.md`, implement it, and test it yourself.

There are no hidden acceptance tests for Phase B — your `API.md` is your contract. Resolve ambiguities in the requirement yourself and document the decisions you made in `APPROACH.md`. A reasonable resolution you can justify scores better than an ambiguity you left unaddressed.

---

## `APPROACH.md` Requirements

Generic filler hurts your score. Include **all** of:

1. **Structure** — layers and responsibilities, with package/class names.
2. **Validation & errors** — where enforced; cite handler classes.
3. **At least two trade-offs** — e.g. DTO vs entity, date handling, concurrency — with *why* you chose what you chose.
4. **One approach you rejected** — what you tried or considered and abandoned, and why.
5. **Phase B design** — how `API.md` maps to code; ambiguities you resolved and how.
6. **Testing** — what your tests cover that the public tests do not.
7. **Code references** — minimum three specific pointers like `` `TradeService.createTrade` (lines N–M) ``.

---

## `CHANGES.md` Requirements

Use the provided template - [CHANGES.md](CHANGES.md). For **each** starter defect you fixed:


### [Defect title]
- **Symptom:** [failing test name or observed behaviour]
- **Root cause:** [what was actually wrong in the code]
- **Fix:** [what you changed and why]
- **Files touched:** [list]


Also note anything you **left unchanged** from the starter and why.

---

## Build & Run

```bash
mvn clean test          # public Phase A suite + your tests
mvn spring-boot:run     # port 8000
```

The root URL (`http://localhost:8000/`) returns `StockTrade API`. Use `/trades` to access the trades endpoint.

For Azure DevOps, create a pipeline that uses the repository's `azure-pipelines.yml`. It runs on commits to `main`. For Azure Repos, add a Build validation branch policy on `main` to run it for pull requests.

## Containers

Run the API locally with Docker Compose:

```bash
docker compose up --build
```

The service is available at `http://localhost:8000`. It uses in-memory H2, so trades are lost when the container stops; Compose intentionally has no separate database or persistent data volume.

The Kubernetes manifests are in `k8s/`. Make the `stocktrade:dev` image available to your cluster (load it into a local cluster, or build and push it to a registry and update the manifest), then run:

```bash
kubectl apply -f k8s/
kubectl port-forward -n default service/stocktrade 8000:8000
```

Configure base path in `src/test/resources/application.properties` if needed:

```properties
assessment.api.base-path=
```

---

## Submission

- Push to **`main`** only (git hook enforced).
- No compiled artifacts in the repo.
- Incremental commit history is preferred. A single squashed commit is not an automatic fail, but it removes context that reviewers use to understand your process.

**After submission:** you will be contacted to schedule the mandatory live session (60–90 min). The live session will extend your Phase B with a new requirement — it will not re-test Phase A. Come prepared to walk through the decisions in your `APPROACH.md` and justify them verbally.

---

## Git Commit Documentation

Use concise, specific commit messages that describe the change. Prefer action-oriented wording and avoid vague messages.

**Good examples:**

```text
git commit -m "Add login feature"
git commit -m "Fix bug in payment validation"
git commit -m "Update user profile page design"
git commit -m "Implement search functionality"
```

**Avoid:**

```text
git commit -m "changes"
git commit -m "fix"
git commit -m "asdf"
```

The installed `commit-msg` hook rejects blank subjects and these three exact vague examples. Use a message that describes a specific change.

Keep commits focused so the history communicates how the work evolved.

---

## AI Tool Usage

AI tools are permitted. The assessment is designed so that judgment, diagnosis, and design decisions matter more than generated output. The live session is specifically structured to probe the decisions documented in your `APPROACH.md` — be prepared to justify every trade-off verbally.

### Acceptable use

- Project setup and scaffolding
- Boilerplate and configuration generation
- Code completion and formatting
- Test generation
- Documentation generation
- CI/CD and deployment configuration

### Not acceptable

- Generating the entire project or a complete implementation end-to-end
- Submitting AI-generated `CHANGES.md`, `APPROACH.md`, or `API.md` without genuine understanding of the content

### What this means in practice

Where AI was used, you are expected to understand and explain everything it produced. In the live session, reviewers will ask you to walk through your `CHANGES.md` diagnosis, defend design decisions in `APPROACH.md`, and extend your Phase B code directly.

The simplest test: if you cannot explain *why* a piece of code or design decision exists without looking at it again, do not include it.
