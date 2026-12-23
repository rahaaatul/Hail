# AGENTS.md

## Tooling

- Gradle wrapper 9.9.3, Java 21 toolchain; no system Gradle.
- Versions in `gradle/libs.versions.toml`; a few test deps inline in `app/build.gradle.kts`.
- Unit tests: JUnit4, MockK, Robolectric.
- Format: spotless/ktlint over `src/**/*.kt`, line length 200.
- Static analysis: detekt (`config/detekt.yml`, `config/detekt-baseline.xml`).
- Husky: pre-commit actionlint + spotlessCheck (ratchet HEAD); pre-push detekt.
- CI `.github/actions/code-check`: detekt → spotlessCheck → `test koverVerify`.
- Local checks only: `spotlessApply`, `spotlessCheck`, `detekt` (always `--no-daemon`). Never run tests, builds, or compiles locally (low-RAM machine) — CI runs the full verification after push.
- Only you may run Gradle; subagents are prohibited from running it.
- You are prohibited from coding; only subagents may code.

## Style

- `spotlessApply` before/after every coding task; `spotlessCheck` with the same ratchet base as CI (`-PspotlessRatchetFrom=<PR base>`; HEAD for local non-PR).
- `detekt` before committing; fix every new finding; never regenerate the baseline to hide findings.
- Zero new suppressions: no `@Suppress`, `@file:Suppress`, `// detekt`, `detekt:`, `spotless:off`/`on`, ktlint disable/ignore, `.editorconfig` relaxation or baseline entry. Existing entries may only shrink; if absolutely necessary and no better fix exists, document why and add a reduction task. Target zero.

## Commits

- Conventional Commits header + IMRaD/5W1H body (`.gitmessage`).
- Header: `<type>(<scope>): <what>`, imperative, ≤ 72 chars (hard limit 100), lowercase after the colon, no period. Types: feat, fix, docs, style, refactor, perf, test, build, ci, chore, revert, wip.
- Paragraph 1 Why; paragraph 2 How/Where/When/Which/Who; footer `Closes #<id>` (GitHub issues/PRs only — never Trello card IDs), `BREAKING CHANGE:`, `Reviewed-by:`.
- Attribution: no `Co-authored-by:` lines and no references to Buffy, Codebuff, Kilo, or 🤖 anywhere in commits. Authors and committers must be only `Rahatul Ghazi` and `dependabot[bot]`.
- PR branches: never amend; every fix is a new commit. Amend only on a local non-PR branch. At finish rewrite since `git merge-base dev <branch>`; you force-push with `--force-with-lease` after consent.

## Pull requests

- Use the matching template; fill every section; tick only checks actually run.
- `gh pr create --base <target> --head <branch> --body-file <filled-template>`.
- Never merge without explicit consent; merge only after history rewrite and green CI. When asking the user to merge, explain the options in plain English with trade-offs and a recommendation (Noob Mode decision support).

## Non-obvious

- Version code: `VERSION_CODE=` in `versionCode.properties`.
- `version` in `gradle.properties` is the release name, rewritten by `.github/scripts/prepare-release.sh`.
- Room `AppMetadataDatabase` v8, `exportSchema = false`, no destructive fallback: bump and add a `Migration` in `AppMetaCache.kt`.
- `settings.proto`: new fields `optional` with fresh tags; never reuse/remove tags.
- Debug applicationId `rgx.yuki.debug`, version suffix `-g<commit>`.
- `noCompress += "dex"` required for privileged install.
- Release signing reads `signing.properties`; fallback debug keystore.

## Patterns

- Tests in `app/src/test/kotlin/<same package>`; `YukiApp.setAppForTest(...)`; `unmockkAll()` in `@After`.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Current graph: 3175 nodes · 7633 edges · 232 communities, built from commit `1e4d7cc2`. Keep it fresh with `graphify update .` after code changes (AST-only, no API cost).

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
