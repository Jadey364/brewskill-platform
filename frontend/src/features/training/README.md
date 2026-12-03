# Training module

Owner: Vo Nguyen Ngoc Bich (UC-03); required reviewer: Tran Nguyen Minh Cuong.
Owner-accepted S1-S4 implement real management List/Details/Create/Edit, shared
selectors/form, eligible assignments and self-only Barista programs. The backend
persists stable associations and atomic per-activation recipient notices. Edit
requires the loaded version, preserves drafts on conflict and confirms discard
before reload. Existing tokens/layouts/components/Back/read hooks are reused.

TrainingProgramsEntryPage owns feature routing and legacy redirects. Task screens,
delete/status/lifecycle, practice/evidence and assessment remain outside this scope.
The obsolete fixture file is intentionally deleted; active training screens use
real services. Authentication stays memory-only and requires sign-in after reload;
the bounded UC03 return path does not implement session restoration.

S5 final standalone verification and owner acceptance are recorded in
.agent/reports/uc03-s5-verification.md; exact publication scope and English PR draft
are in the adjacent reports. Latest-main UC04/05 integration, security disposition,
hosted CI, Cuong review and reviewed merge remain pending. UC03 is not DONE.
