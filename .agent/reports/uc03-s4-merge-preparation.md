# UC03 / UC05 merge preparation

2026-12-03. Owner confirms Cuong moved UC05 V10 to V11 and requests compatible
ordering. This is a read-only preview and review proposal, not a performed merge,
branch, commit, PR, Cuong approval or integrated test result.

Base/local HEAD/main: cd6722984701ec0e9d19811122d54d8dff85a517.
UC05 inspected commit: b27c229c66d9b77f2b6494a44bac4f3dd80b4643.
Actual local uncommitted files are used as ours. Six intersecting changed paths
were compared with `git merge-file -p` on copies in ignored work; LF normalized
according to .gitattributes. Raw Windows line endings initially produced an extra
false task-register conflict; the normalized results below are authoritative.
No repository file, index or Git history was mutated by the preview.

| Shared file | Normalized preview | Proposed resolution |
|---|---|---|
| .agent/TASKS.md | Clean text merge | Preserve both UC task/evidence sets; neither UC becomes DONE |
| common/config/SecurityConfig.java | Clean text merge | Retain narrow S4 PUT and Cuong's authorized practice/assessment matchers only when those modules integrate; verify deny-by-default/privacy again |
| competency/dao/SkillRepository.java | Clean text merge | Keep both owner methods; run provider/consumer locking tests on the combined base |
| db/migration/README.md | One conflict region | Preserve UC03 history and current V10 evidence, add Cuong's practice/assessment section under physical V11; do not rewrite SQL/history |
| competency/CompetencyIntegrationTest.java | One conflict region | Keep current `version IS NOT NULL AND version::integer < 8` predicate; upstream CAST syntax is equivalent for numeric versions; retain the migration test |
| frontend/src/app/routes.jsx | Two conflict regions | Keep TrainingProgramsEntryPage and Cuong PracticePage/AssessmentPage imports/dispatch, plus existing users/competency/certification/auth boundaries |

Concrete candidate full files for all six paths are prepared under ignored
`work/uc03-s4/merge-preview/resolved/`, preserving both routing branches and leaving
zero conflict markers. `work/uc03-s4/merge-preview.json` records the exact source
commits, normalized counts and candidate hashes. These candidates are review material
only and have not been applied/compiled/run as an integrated application. Refresh the
preview against actual committed heads before any future authorized merge; later
changes can introduce additional conflicts. Do not replace the source wholesale or
enable consumer endpoints before their implementation is integrated/reviewed.

Migration order: unchanged UC03 V10 -> Cuong V11 -> actually reserved auth migration
(V12 is still only a candidate). Canonical DB remains V1-V10. No source filename
collision remains between observed UC03/UC05 migrations. Check each shared applied
history before renumbering an unapplied migration; never rename/edit applied SQL,
copy Cuong SQL into this UC03 branch, fabricate V11, repair/reset or use out-of-order.

After authorized integration: combined Java17 verify/frontend checks/Compose,
fresh and preserved-data V10->V11 upgrade, real UC04/05 provider/reference locking,
scope, UI routing and atomic-notice acceptance are mandatory. Cuong's explicit review
and owner acceptance remain required. Existing S4-only tests do not certify this merge.
