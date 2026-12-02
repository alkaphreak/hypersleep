# AGENTS.md — Hypersleep

> AI agent instructions for Hypersleep. Maintainer: Alkaphreak (Stephane Robin).
> Based on the Marstech-Configs AGENTS.md standard (MARSTECH-643).

---

## Stack

- **Language**: Kotlin 2.5 / Java 25 (Eclipse Temurin)
- **Framework**: none, plain library (Kotlin stdlib only)
- **Build**: Maven
- **Testing**: JUnit 5 through `kotlin-test-junit5`
- **Coverage**: JaCoCo report on `verify` (`target/site/jacoco/`), analysed by SonarCloud
  (`alkaphreak_hypersleep`) in CI on `main` and same-repo PRs (`SONAR_TOKEN` secret)

_Reference full preferences: `llm/shared/development-preferences.md` in Marstech-Configs._

---

## Codebase Map

```
hypersleep/
├── src/main/kotlin/fr/marstech/hypersleep/
│   └── LocalDateExtensions.kt      # workingDaysBetween, monthsBetween, weeksBetween, DateSlice
├── src/test/kotlin/fr/marstech/hypersleep/
│   └── LocalDateExtensionsTest.kt  # random ranges checked against a day-by-day count
└── pom.xml
```

**Rules of the API**:

- Every range includes both ends; an end before the start gives `0` or an empty sequence.
- Do not add what the JDK or Kotlin stdlib already does (`minOf`, `LocalDate.datesUntil`,
  `atStartOfDay(zone).toInstant()`): the README lists them instead.
- `workingDaysBetween` stays constant time in the range length; any change keeps the
  random-range test against the naive count green.

**Architecture decisions**: `docs/adr/` (MADR, copy `0000-template.md`).

---

## AI Exclusions

Respect `.aiignore`. Never auto-scan `private/`, `archive/`, `.local/`.

---

## Terminal Commands

- Always use **absolute paths**; shell is zsh on macOS
- Build and test: `mvn -B verify -f /Users/marstechadmin/IdeaProjects/hypersleep/pom.xml`
  (coverage summary: `target/site/jacoco/jacoco.csv`)
- No AI attribution in commits or PRs (no `Co-Authored-By` trailer, no "Generated with" line)

---

## External Integrations

- **YouTrack**: `https://marstech.myjetbrains.com/youtrack`, project MLS
- **GitHub**: `https://github.com/alkaphreak/hypersleep` (public)
- **SonarCloud**: `https://sonarcloud.io/project/overview?id=alkaphreak_hypersleep`

---

## Related Tickets

- [MLS-162](https://marstech.myjetbrains.com/youtrack/issue/MLS-162) — Kotlin date manipulation extensions for LocalDate

---

_Last updated: 2026-11-03 by Alkaphreak — repository created_
