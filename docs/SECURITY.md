# Security notes

## Threat model

`io.github.trysac:junit-llm-evals` is a pure library without network access. Its only I/O is reading a fixture properties file in `Evals.loadFixtures`.

Defended:

- **Oversized input**: text longer than `Evals.MAX_TEXT` (100000 characters) throws `too_large`; regex patterns longer than 500 characters throw `bad_regex`.
- **Regular expression cost**: matching runs through a deadline-checking character sequence and aborts with `regex_timeout` after 2 seconds. This limits catastrophic backtracking only while the regex engine reads characters; it is not a hard CPU bound.
- **Deep or malformed JSON**: the bounded parser rejects nesting deeper than 32 levels and malformed input with `bad_json`, and `jsonSchema` then returns false.
- **Unsafe deserialization**: none; JSON is parsed by a small internal parser and no `ObjectInputStream` is used.

Not defended:

- The library does not authenticate or sanitize fixture files; `loadFixtures` trusts the file it is given.
- The JSON parser accepts number and literal tokens loosely and does not validate full JSON grammar; `jsonSchema` checks only the top-level object's fields and types.
- The regex timeout is advisory and cannot interrupt a single long engine step.
- Regex results are cached without an eviction bound, so many distinct patterns grow memory.

## Supply chain

The library has no runtime dependencies. Build plugins are pinned in `pom.xml`, and the factory gates run OSV-Scanner and `gitleaks`.

To report a vulnerability, see [SECURITY.md](../SECURITY.md).
