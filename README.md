# junit-llm-evals

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![CI](https://github.com/Trysac/u1411-junit-llm-evals/actions/workflows/ci.yml/badge.svg)](https://github.com/Trysac/u1411-junit-llm-evals/actions/workflows/ci.yml)

Prompt evals as JUnit 5 tests: semantic and format assertions, recorded fixtures, per-suite thresholds and a report, usable with Spring AI

## Problem

Java teams test prompts by hand or not at all. This library lets prompt evals run as ordinary JUnit 5 tests, with assertions for format and meaning, recorded model answers, a pass-rate threshold per suite and a report. The current code provides the assertion, fixture and report functions only; it has no JUnit extension, no annotations and no Spring AI integration.

## Install

Maven coordinates `io.github.trysac:junit-llm-evals`. Until it is published to Maven Central, build it from a release tag with `mvn install`, then declare:

```xml
<dependency>
  <groupId>io.github.trysac</groupId>
  <artifactId>junit-llm-evals</artifactId>
  <version>0.1.0</version>
</dependency>
```

Requires Java 21 or newer. No dependencies outside the standard library.

## Usage

```java
import io.github.trysac.junit_llm_evals.Evals;
import java.util.Map;

String answer = Evals.replay(Map.of("c1", "hello world"), "c1");
boolean ok = Evals.contains(answer, "world"); // true
String report = Evals.report(Map.of("c1", true), 0.8); // "c1: pass\npass-rate: 1.00"
```

## Public API

- `Evals.contains(answer, needle)`: substring test.
- `Evals.matches(answer, regex)`: regex find; regex longer than 500 characters throws `bad_regex`; matching aborts with `regex_timeout` after 2 seconds.
- `Evals.maxLength(answer, max)`: length test; negative `max` throws `bad_limit`.
- `Evals.jsonSchema(answer, schema)`: checks that the answer is JSON whose top-level object has each named field with type `string`, `number`, `boolean`, `array` or `object`; unknown type throws `bad_schema`.
- `Evals.similarity(a, b)`: deterministic Jaccard similarity of lower-cased word sets, in [0, 1].
- `Evals.loadFixtures(path)`: reads a properties file (case id = answer); I/O failure throws `fixture_io`.
- `Evals.replay(fixtures, caseId)`: returns the recorded answer; never calls a model; a missing case throws `missing_fixture`.
- `Evals.runSuite(checks, fixtures, threshold)`: replays each case, applies its predicate and returns the report.
- `Evals.report(results, threshold)`: sorted `id: pass|fail` lines and `pass-rate: X.XX`; below the threshold throws `below_threshold`; threshold outside 0..1 throws `bad_threshold`.
- `Evals.MAX_TEXT`: 100000 characters; longer input throws `too_large`.
- `Text.normalize(input)`: trims and lower-cases; blank input throws `BlankInputException`; null throws `NullPointerException`.
- Errors: `EvalException` (a subclass of `IllegalArgumentException`) carries the stable string code returned by `code()`.

## Why not Spring AI evaluators

Spring AI ships its own evaluation support. This library does not depend on Spring AI at runtime and only provides plain functions usable from any JUnit 5 test.

## Security

See [docs/SECURITY.md](docs/SECURITY.md) for the threat model and limits.

## Documentation

- [Architecture](docs/ARCHITECTURE.md) and [decisions](docs/decisions/)
- [Testing](docs/TESTING.md) and [security](docs/SECURITY.md)
- [Project record](docs/PROJECT.md) and [stack](docs/STACK.md)
- [Changelog](CHANGELOG.md) and [contributing guide](CONTRIBUTING.md)

## License

[MIT](LICENSE) (c) 2026 Miguel Gomez
