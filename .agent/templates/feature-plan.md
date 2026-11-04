# UC-XX Feature plan

Task ID(s) / status (TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE) / date:
Approved UC name and [official allocation](../../docs/TEAM_ASSIGNMENTS.md):
Responsible member (complete vertical slice):
Other-member PR reviewer:
Feature branch / proposed PR scope (do not invent a PR or approval):

## Approved sources and scope
Requirement IDs, report pages, Class/Sequence source/version, acceptance criteria,
actors, main/alternate/exception flows and explicit exclusions. Record missing design
or conflicts before implementation; do not invent endpoints/methods or policy.

## Ownership and affected files
Frontend pages/hooks/API; controller/DTO; public facade; implementation/domain;
DAO/entity/mapper; migrations; tests; shared configuration; docs/evidence.

| Path/layer | Primary owner | Planned change | Cross-owner authorization / evidence | Reviewer |
|---|---|---|---|---|

Explicit authorization is required before editing the other member's business module.
Identify shared POM/package/config/router/API/CSS/Compose changes. No unrelated UC edits.

## Cross-module agreement
Provider and consumer members/modules; source requirement; approved contract/DTO;
role/assignment/enrollment scope; failures/compatibility; review/decision evidence.
Both members agree before dependent code. Prefer owner-authored provider changes.
Identify mock-only preparation and the later real-integration acceptance gate.

## Security and data
Account state, roles, BR-01 enrollment, BR-02 Trainer scope, privacy/media, validation,
BR-03 hierarchy/configured weights, transactions and concurrency as relevant.
Migration author follows UC ownership; record coordinated version reservation and
applied/shared status. Never edit applied/shared history. Record justified no-migration cases.

## Verification, traceability and completion
Success/alternate/exception, boundary, role/assignment-denial, persistence and UI states;
commands and expected evidence locations; sequence/class-to-code and API updates;
screenshots where applicable; other-member review and merged PR evidence.
Use the official UC DoD. Planning or mocks alone do not establish DONE.
