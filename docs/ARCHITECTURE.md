# Architecture

## Purpose

`io.github.trysac:junit-llm-evals` is a small, dependency-free Java library providing assertion functions, recorded-fixture replay, a pass-rate threshold and a deterministic report for prompt evals written as JUnit 5 tests.

## Shape

```text
caller code --> package io.github.trysac.junit_llm_evals (src/main/java)
                    |
                    +-- Evals: static assertions, fixtures, suite runner, report
                    +-- Text: normalize helper
                    +-- EvalException, BlankInputException: errors
                    +-- Json (package-private): bounded JSON parser for jsonSchema
```

- **Public API**: the public classes `Evals`, `Text`, `EvalException` and `BlankInputException`.
- **Errors**: invalid input throws `EvalException` (with a stable code) or `BlankInputException`; null arguments throw `NullPointerException`. The library never prints or exits.
- **Side effects**: `Evals.loadFixtures` reads one properties file; no other I/O. Regex results are cached in a static concurrent map.

## Quality contract

`scripts/Check.java` defines the gates; see [TESTING.md](TESTING.md).

## Decisions

Architecture decisions are recorded in [decisions/](decisions/) as numbered ADRs.
