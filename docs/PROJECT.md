# Project record

## Objective

Let Java teams run prompt evals as JUnit 5 tests, with format and meaning assertions, recorded model answers, a per-suite pass-rate threshold and a reproducible report.

## Scope

- In scope: the public API documented in [README.md](../README.md): text assertions (contains, regex, max length), JSON top-level schema check, deterministic word-set similarity, recorded fixtures with replay, suite runner with pass-rate threshold, and report.
- Out of scope: a JUnit extension or annotations, live model calls, Spring AI integration, and Maven Central publishing (the POM and signing configuration are not part of the current code).

## Timeline

| Date | Event |
|---|---|
| 2026 | Repository created from the factory utility template. |

## Effort metrics

Measured values only; a value that has not been measured stays "pending measurement".

| Metric | Value |
|---|---|
| Tokens (input / output) | 110188 / 20377 |
| Hours (human) | pending measurement |
| Cost (USD) | 0.2002 |

## Factory run u1411 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-15 | generation | claude-sonnet-5-5 | yes | 969 | 3831 | 8412 | 0 | 0.0369 |
| 2026-12-15 | fix-1 | claude-sonnet-5-5 | yes | 4082 | 0 | 0 | 0 | 0.0041 |
| 2026-12-15 | fix-2 | claude-sonnet-5-5 | yes | 22 | 5639 | 26811 | 68454 | 0.0853 |
| 2026-12-15 | audit | claude-sonnet-5-5 | yes | 4 | 945 | 5355 | 1069 | 0.0155 |
| 2026-12-15 | fix-1 | claude-sonnet-5-5 | yes | 8 | 5304 | 14456 | 20901 | 0.0565 |
| 2026-12-15 | docs | claude-haiku-5-5 | yes | 14679 | 4658 | 0 | 0 | 0.0019 |

Total: $0.2002. Prices: Anthropic list prices. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-2 |
| Generation model | claude-sonnet-5-5 |
| Generation effort | low |
| Fix rounds | 1 |
| Elapsed (queue to ready) | 337.8 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 2 | format ok, lint failed |
