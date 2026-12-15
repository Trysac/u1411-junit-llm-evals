# Stack

## Used

| Tool | Why |
|---|---|
| Java 21 (LTS) | `maven.compiler.release` 21; records, pattern matching and switch expressions are used in the code. |
| Maven | The standard Java build; plugins pinned in `pom.xml`. |
| google-java-format (Spotless) | One canonical layout, run from Maven. |
| javac `-Xlint:all` + Error Prone | Compiler warnings and bug patterns as errors. |
| JUnit 5 + jqwik | Example-based and property-based tests on the JUnit Platform. |
| JaCoCo | Line coverage of the library; the gate reads its CSV report. |
| Semgrep CE + OSV-Scanner | Factory rules; OSV advisories over Maven artifacts and `pom.xml`. |
| gitleaks | Secret scanning locally and in CI. |
| GitHub Actions + Dependabot | CI wrapper over the local gates; weekly dependency updates. |

## Discarded

| Tool | Why not |
|---|---|
| Gradle | Maven's declarative `pom.xml` is simpler to keep factory-owned. |
| Checkstyle / SpotBugs | google-java-format fixes layout and Error Prone covers bug patterns at compile time. |
| OWASP dependency-check | Needs the NVD database; OSV covers Maven advisories. |
| Shell scripts for gates | Not portable to Windows; the gates are a Java program in `scripts/Check.java`. |
