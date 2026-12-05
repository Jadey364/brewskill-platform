# UC02 enhancement trace

Date2026-12-05; owner Vo Nguyen Ngoc Bich; reviewer Tran Nguyen Minh Cuong pending.
Baseline main eb34ff7d04e3aee196446dbc9a1fad600083d93a.
Sources: FR02/UC02 report9-10, conceptual class18, current owner E01-E11 attachment
and V13/read-only reader authorization. External full Sequence/Class alignment pending.
Implementation sequences are recorded in [design](../design/uc02-competency-workspace.md).

| Requirement / responsibility | Implementation | Verification |
|---|---|---|
| E01 navigation/context/selection | competency/library.js; CompetencyModelsPage; workspace snapshot | enhancement.test.jsx search/effective-status/scale/date tests; page tests; real gateway acceptance |
| E02 effective lifecycle/history | CompetencyServiceImpl.changeGroupStatus/changeSkillStatus; TrainingSkillCatalog provider query; V13 | CompetencyWorkspaceIntegrationTest.lifecyclePreservesChildStateAndHistoricalReferences; usage dependency test |
| E03 safe destructive flow | service.deleteGroup/deleteSkill, existing FKs, confirmation dialogs | deleteRequiresAnEmptyGroupAndCurrentVersion; usageCountsOnlySafeAggregatesAndBlocksReferences; existing reference/concurrency tests |
| E04 privacy/batch usage | training CompetencyUsageCatalog; practice CompetencyEvidenceUsage; assessment CompetencyAssessmentUsage, own DAOs; service.usage | usageCountsOnlySafeAggregatesAndBlocksReferences (distinct across criteria, no private fields) |
| E05 descriptions reused | existing Criterion description, SkillDialog, mapper, copySkill | guidesDescriptionsOrderAndCopiesAreIndependent; existing CRUD persistence tests |
| E06 guide semantics | RubricValidation, RubricBand, criterion JSONB, RubricEditor | RubricValidationTest both scales/gaps/overlaps/bounds; rejectsDuplicateDefinitionsAndInvalidGuidesWithoutPartialWrites; frontend guide validation |
| E07 independent Skill copy | service.duplicateSkill/copySkill | guidesDescriptionsOrderAndCopiesAreIndependent; protectedRubricsStayImmutableButIndependentCopiesRemainEditable |
| E08 atomic deep Group copy | service.duplicateGroup, active-only children | guidesDescriptionsOrderAndCopiesAreIndependent; failedDeepCopyRollsBackEveryNewDefinition |
| E09 stable ordering | SkillDialog Move Up/Down -> list position; existing ordered entity | guidesDescriptionsOrderAndCopiesAreIndependent; frontend stable-ID/order test; existing roundtrip/concurrency tests |
| E10 authoritative validation | existing domain plus duplicate/guide/version checks; pending forms/dirty guards | existing CompetencyIntegrationTest; new invalid/authorization tests; frontend retry/pending/dirty tests |
| E11 existing design system | token CSS, UI primitives, contextual native details, summary counters | frontend lint/build/tests and real browser evidence, with limitations in report |
| Security/current-account boundary | existing security + service/facade current identity, no shared policy edit | unauthorizedRolesCannotReachAnyNewOperation; anonymousAndRevokedAccountsCannotMutate; existing role tests |
| Migration/data preservation | owner-reserved forward V13, immutable V1-V12 | v12UpgradePreservesLegacyRowsAndMigrationChecksums; fresh PostgreSQL context; restore-verified canonical backup |
| Locked scoring decisions | no calculation changes; guides descriptive | source diff restriction; discrepancy documented, no downstream acceptance claimed |

Actual commands/counts/status and runtime evidence belong in the
[verification report](../../.agent/reports/uc02-enhancement-verification.md).
Planning/test mappings do not establish reviewer approval, hosted CI or whole UC DONE.
