# Testing

## Running

```sh
mvn test                  # JUnit 5 and jqwik tests, with a JaCoCo report in target/site/jacoco/
java scripts/Check.java   # every gate, as CI and the factory run it
```

## Tests that exist

- `src/test/java/io/github/trysac/junit_llm_evals/EvalsTest.java`: example-based tests of `Evals`: contains, regex (including invalid pattern and length limit), max length (including negative limit and oversized input), JSON schema (valid, wrong type, malformed, non-object, unknown type), suite runner with a deliberate failure and threshold, missing fixture file, similarity values, replay, and report formatting and threshold errors.
- `src/test/java/io/github/trysac/junit_llm_evals/TextTest.java`: parameterized tests of `Text.normalize` trimming and lower-casing, rejection of blank input with its message, and rejection of null.
- `src/test/java/io/github/trysac/junit_llm_evals/TextPropertiesTest.java`: jqwik properties of `Text.normalize`: idempotence and absence of surrounding whitespace.

## Policy

- Line coverage of the library (measured by JaCoCo) must stay at or above 80 %; the gate fails below it.
- Tests assert returned values, thrown exceptions and their codes or messages.
- Tests are deterministic: no network, no live model, and fixtures are inline.

## Layout

Tests live in `src/test/java/` in the library's package. There is no `src/test/resources/` directory in the repository.
