# Design sources and pending alignment

Current owner-approved UC02 extension: [competency workspace design](uc02-competency-workspace.md).
It records the actual implementation sequence, provider/read-only consumer contracts,
V13 and current scoring discrepancies without rewriting original academic sources.

The [report PDF](../requirements/sources/POSE%20Report_Group%2006.pdf) was read in
full and its embedded page-18 Class Diagram visually inspected. No final physical
schema or sequence messages have been inferred from unavailable sources.

| Artifact | Source and observed status |
|---|---|
| Use Case Diagram | Report page 7; embedded source available |
| Class Diagram | Report page 18; embedded image available and inspected |
| Full-resolution Class Diagram | [Report link](https://drive.google.com/file/d/1tCkY6lSokNbFrb2wXONbQIS_tHV9hS-S/view?usp=sharing); fetch unavailable in this environment |
| Sequence Diagrams | [Report link](https://drive.google.com/file/d/1omcIZqNuM1O6mNA9z6b3NzLy4qW4VWpH/view?usp=sharing); contents unavailable in this environment |
| Physical ERD | Not supplied; pending design review |

Observed Class Diagram names: User, TrainingProgram, CompetencyGroup, Skill,
AssessmentCriteria, PracticeEvidence, Assessment, CriterionScore and Certificate.
The image lists BARISTA/TRAINER/MANAGER roles, ACTIVE/INACTIVE/LOCKED user states,
and PENDING/ASSESSED evidence states. These are source observations, not generated
Java entities or proof that the conceptual diagram is ready for SQL mapping.

Resolve these items in an approved feature plan before persistence or API design:

- UC-01 describes multiple roles and persistent login; the image shows a singular
  role attribute. Decide session, role selection, remember-me and account provisioning.
- UC-04/05 describe drafts; the image's evidence enum lists only PENDING/ASSESSED.
  Align evidence/assessment lifecycle and submission invariants.
- BR-03 requires weighted calculations; confirm weight ownership, scales, aggregation,
  rounding, target versioning and assessment history from the full design.
- Model enrollment, Trainer assignments, secure object storage references and access
  scope explicitly; do not assume a user list is a sufficient authorization model.
- UC-05 mentions background recalculation and notification. Transaction consistency,
  delivery semantics and operational mechanism remain to be designed; no queue added.
- Certification thresholds and the approved sequence paths remain pending alignment.

Track decisions with requirement → UC → sequence/class → code → tests → evidence.

## UI foundation

[BrewSkill UI Design System](UI_DESIGN_SYSTEM.md) defines the implemented tokens,
typography, spacing, layouts, responsive behavior, components and accessibility
conventions. It governs future frontend work without changing business design status.
