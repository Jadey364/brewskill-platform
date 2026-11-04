# Architecture And Patterns

Feature packages and modular-monolith facades are required. Controllers own HTTP,
validation and DTOs; service implementations orchestrate transactions and scope;
domain owns invariants/scoring; DAOs own queries; mappers only convert. Cross-module
access uses service interfaces. No module persistence leaks, circular dependencies,
premature infrastructure or empty business classes. Flyway owns schema evolution.
Use the inspected report design; unresolved conceptual details are not physical DDL.

Frontend features must follow `docs/design/UI_DESIGN_SYSTEM.md` unless explicitly
approved otherwise. Reuse centralized semantic tokens, components/ui and app/layouts;
do not add duplicate primitives or hardcoded color styling in feature directories.
