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
- Debug applicationId `com.aistra.hail.debug`, version suffix `-g<commit>`.
- `noCompress += "dex"` required for privileged install.
- Release signing reads `signing.properties`; fallback debug keystore.

## Patterns

- Tests in `app/src/test/kotlin/<same package>`; `HailApp.setAppForTest(...)`; `unmockkAll()` in `@After`.