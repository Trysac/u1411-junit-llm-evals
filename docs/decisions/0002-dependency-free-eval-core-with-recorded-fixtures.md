# Dependency-free eval core with recorded fixtures

Status: accepted (generated, pending human review)

## Context

Prompt evals must be deterministic and offline, and the allowed dependency list is empty.

## Decision

Implement assertions, Jaccard word-set similarity, fixture replay that fails on a missing case and a sorted report using only the JDK.

## Consequences

Reports are reproducible. JUnit extension, JSON schema and Spring AI adapters remain to be added once dependencies are allowed.
