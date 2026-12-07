# UC-08 - implementation trace and acceptance matrix

## Enhancement trace - 2026-12-07 (current)

Owner request a8382771 and explicit V16/shared-contract/provider approvals extend the
historical scope below. Owner: Vo Nguyen Ngoc Bich; reviewer: Tran Nguyen Minh Cuong
(pending). Unavailable academic Class/Sequence sources remain an alignment gate;
this is an implementation trace, not recovered academic messages.

| Requirement | Sequence / implementation responsibility | Meaningful verification |
|---|---|---|
| UC08.01 Directory | UsersPage -> directory facade/DAO -> safe UserAccountMapper; IdentityMapper.signInMethods; actual nullable login stamp in OnboardingServiceImpl | directorySortIsAllowlistedStableAndAuthenticationMetadataIsSafe; bounded page query regression |
| UC08.02 Statistics | existing statistics -> status aggregate + grouped roles under repeatable-read | directoryUsesStablePagesAndActualGlobalStatusCountsIncludingOnboarding |
| UC08.03 Search/filter/sort | URL filters -> bounded allowlisted stable Sort -> ID page -> batch accounts | existing wildcard/null/filter/pages tests; sort tie and bad property/direction tests; UI sorting/reset |
| UC08.04 Details/activity | existing details + fixed-target AuditLogsPage -> read-only audit facade | DTO exact allowlist/privacy/null-date tests; details/error/back/auth methods and activity UI |
| UC08.05 Change role | reason/version -> ordered locks/current actor -> four AccountRoleDependencies adapters -> singleton role/default -> flush -> audit | safeRoleChangeInvalidatesAuthorizationAndCannotBypassControlledRoles; dependencyGuardRejectsHistoricalReferencesWithoutChangingOtherBusinessData |
| UC08.06 Lock/unlock | existing generic locked transition now reasoned/audited | old bearer/context revocation, stale/duplicate/rollback/NOWAIT/concurrent writer tests; required reason/dialog/duplicate UI |
| UC08.07 Deactivate/reactivate | generic mutation -> INACTIVE/ACTIVE -> version + transactional audit | deactivationReactivationRevokesAccessAndRecordsImmutableFilteredHistory; actual sign-in rejection and UI restore |
| UC08.08 Manager review | existing approval facade -> current Admin/candidate/request -> recorded reason -> version/request decision -> audit | existing opposite-decision concurrency/onboarding regression; mandatory decision reason + audit integration; confirmation UI |
| UC08.09 Request history | same Manager Requests route, processed status filter -> existing stored reviewer/time/reason | decisionReasonsAreMandatoryAndProcessedHistoryIsRecordedWithoutReplayingReview; read-only history UI |
| UC08.10 Audit | facade ADMIN guard -> prepared bounded DAO filters -> immutable snapshots | audit persistence/filter/invalid time/read-only trigger tests; all-role denial; audit UI search/retry/no-history tests |

Shared scope is limited to SecurityConfig and existing route/navigation registration.
Other-member business paths contain read-only AccountRoleDependencies DAO/adapters;
no downstream writer/scoring/certification logic changes. Existing Training regression
consumers adopt mandatory reasons and migration tests include retained V15 -> V16.
All mutation failure paths must leave both identity state and audit unchanged. Local
checks do not establish hosted CI, Cuong approval, merged PR or official DONE.

## Historical 2026-11-27 trace (prior scope)

Date: 2026-11-27. Owner: Bich. Other-member reviewer: Cuong, pending.
Baseline: `1caa6cd6234414b8ff8dbc02a83258e6be68c514`.
[Plan](../../.agent/plans/uc08-manage-users-plan.md) / [API contract](../api/uc08-manage-users.md).
S0 approved by the project/UC-08 owner on 2026-11-27 (attachment 1c6eb3b6), including
plan/API/trace/shared file scope and a specific pre-coding coordination waiver.
Cuong has not reviewed the implementation; PR review/CI/merge remain later gates.
Local implementation/verification are complete; see the
[actual evidence](../../.agent/reports/uc08-manage-users-verification.md).
Owner attachment UC08-F01-F07 governs the scope; historical UC-08 pages16-17 are
adapted to Admin/read-only/lock-unlock. Embedded Class Diagram p18 was inspected.
Full external Sequence/Class sources remain inaccessible; no messages are invented.

## Implementation sequence/class responsibilities

| Requirement/flow | Proposed responsibility and code | Meaningful tests/evidence | Status |
|---|---|---|---|
| F01 list and global counts | UsersPage -> UserManagementController.directory/statistics -> UserManagementServiceImpl -> UserRepository.findDirectoryIds/findDirectoryAccounts/accountStatistics; UserAccountMapper | PostgreSQL mixed-status/onboarding data; page boundaries/counts/order; bounded SQL count; UI loading/empty/error | MATCH |
| F02-F03 search/combined filters/reset | UserManagementServiceImpl.directory/filter, escaped predicates and bounded page read; UsersPage.apply/changePage | Name/username/email, literal wildcards, null identity fields, role+status+search, reset including unsubmitted drafts/page changes/late responses | MATCH |
| F04 read-only details | UserDetailsPage -> controller/service.details -> UserAccountMapper.account | Existing/missing/malformed ID; null legacy date/no-role; exact safe DTO fields; back/error/retry; no edit/create/delete/role actions | MATCH |
| F05 lock main flow | AccountStatusDialog -> controller.lock -> service.changeStatus -> ordered row locks -> actor/target/version checks -> User.changeStatus -> flush | Persisted ACTIVE->LOCKED, new version, refreshed account/counts, confirmation/cancel/duplicate/error | MATCH |
| F06 unlock main flow | controller.unlock -> same facade transaction with LOCKED precondition | Persisted LOCKED->ACTIVE, unchanged roles/onboarding/approval, fresh sign-in succeeds; old JWT/context remains rejected | MATCH |
| Self-lock/invalid/concurrent transitions | service.changeStatus/adminIdentity/validateAdmin and atomic NOWAIT write | Own lock409; INACTIVE409; repeated lock/unlock409; stale version409; competing writers exactly one success; rollback; two Admin lock order and compatibility with actor-first approval | MATCH |
| Role/state/privacy | Narrow SecurityConfig GET/POST matchers, existing JWT converter, service actor checks, ModuleAccess/navigation | Each BARISTA/TRAINER/MANAGER/anonymous denied; invalid/revoked Admin; existing expired-JWT regression; strict mutation body; no secrets; Admin remains denied business APIs | MATCH |
| F07 existing Manager Requests | Existing ManagerRequestsPage/controller/ManagerApprovalService unchanged | Existing6 approval tests; pending lock -> approval409; unlock preserves pending; fresh approval required; actual UI approval | MATCH: no source changes required |
| Existing shell/design | WorkspaceLayout/DashboardLayout, UI primitives/tokens, only route/nav registration | Desktop/tablet/mobile screenshots; dialog keyboard/focus; no overflow; global/layout diffs absent | MATCH |
| UC-01/UC-02 regressions | Existing suites plus updated obsolete UC-08 route/security expectations | Maven 119 tests; npm 96 tests/lint/build; real read-only Trainer competency/Profile smoke on 8080 | MATCH |

The intended write sequence is HTTP authentication -> facade identity -> ordered
actor/target scalar locks -> reload -> actor/version and target existence/state/
version/self validation -> aggregate changeStatus -> saveAndFlush -> safe DTO ->
commit -> UI success and data reload. No controller-to-entity/DAO/ServiceImpl coupling.

Backend test source:
[UserManagementIntegrationTest](../../backend/src/test/java/edu/hcmute/brewskill/identity/UserManagementIntegrationTest.java).
F01 maps to `directoryUsesStablePagesAndActualGlobalStatusCountsIncludingOnboarding`
and `directoryRoleLoadingStaysBoundedByPageRatherThanUserCount`;
F02-F03 to `searchAndFiltersCombineAndTreatWildcardsLiterally` and
`malformedDirectoryQueriesReturnValidationErrors`; F04 to
`detailsExposeOnlyAllowedFieldsAndSupportNullableLegacyInformation`;
F05-F06 to `lockUnlockPersistsAndOldBearerRemainsRevokedAfterUnlock`,
`selfLockInactiveAndStaleTransitionsAreRejectedWithoutChanges`, strict DTO/denial,
two concurrent-writer tests and rollback; F07 to
`pendingManagerLockUnlockInvalidatesContextWithoutBypassingApproval` plus the
unchanged ManagerApprovalIntegrationTest. Frontend 15 tests are in
[users.test.jsx](../../frontend/src/features/users/users.test.jsx), with existing
route/auth/competency tests retained. Actual command outcomes and seven screenshots
are linked from the verification report; mocks alone are not runtime evidence.

Final lock-order compatibility maps to
`actorLockContentionRollsBackWithoutWaitingForApprovalLockOrder`: a later-ID Admin
is held by another transaction, UC-08 returns 409 and rolls back, and existing Manager
approval then succeeds. Service-level translation preserves the controller boundary;
final ArchUnit passes. A supplemental browser response override verifies the valid
200-character unbroken-name layout at 390px/320px without editing stored accounts.

## Acceptance checklist

- [x] Existing `feature/uc08-manage-users` branch retained; no branch created/replaced.
- [x] Remote fetched; HEAD equals latest inspected origin/main, including UC-01/UC-02 merges.
- [x] Repository rules/current code/UC-02 workflow inspected; S0 proposal prepared.
- [x] Required shared-contract/scope agreement or explicit UC-08 owner waiver recorded.
- [x] Admin can list/search/filter/reset/page through actual accounts and accurate statistics.
- [x] Admin can view safe read-only details and nullable/zero-role/legacy fields correctly.
- [x] Eligible lock/unlock persists with version/concurrency/self-lock protections.
- [x] Old bearer/restricted contexts cannot regain access after lock/unlock.
- [x] Non-Admin/anonymous/direct API access is denied; Admin gains no business permissions.
- [x] All loading/empty/no-match/error/cancel/disabled/success states verified.
- [x] Existing Manager approval, UC-01 and UC-02 regressions pass.
- [x] Existing shell/design/global styles are preserved and real browser evidence reviewed.
- [x] Full required Maven/npm/Compose/integration checks pass with observed evidence.
- [x] English API/trace/docs/evidence complete and final diff scope reviewed.
- [ ] Applicable hosted CI, explicit other-member PR approval and authorized merge observed.

Baseline ancestry and documentation checks do not establish runtime acceptance.
