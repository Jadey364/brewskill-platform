# BrewSkill project context

Web-Based Barista Training & Competency Assessment Platform. Actors: BARISTA,
TRAINER, MANAGER. Catalogue: UC-01 through UC-08 in `docs/requirements/use-cases`.
Training recommendations are part of UC-06 support, not a new catalogue item.

Competency Group → Skill → Assessment Criteria; training links competencies and
assigned Baristas; authorized practice evidence is assessed by Trainers; weighted
results drive gaps, recommendations and certification eligibility.

Status: technical scaffold only. No login, role model, domain API/schema, upload,
assessment, score calculation, analytics or certification is implemented.

Source report included at `docs/requirements/sources/POSE Report_Group 06.pdf`.
It was inspected; the embedded Class Diagram is available, while linked full
Class/Sequence sources need access and alignment. See `docs/design/README.md`.
Core stack: Java 17 / Boot 3.5.14, React 19 / Vite 8 / JS/JSX, PostgreSQL 17 / Flyway,
Docker Compose / Nginx. Modular monolith. No product AI infrastructure.

## Official two-member allocation

Responsibility source: [TEAM_ASSIGNMENTS](../docs/TEAM_ASSIGNMENTS.md).
Võ Nguyễn Ngọc Bích owns UC-01/02/03/08 end to end; Trần Nguyễn Minh Cường owns
UC-04/05/06/07 end to end, including both recommendation modules under UC-06.
Shared infrastructure/contract changes follow that document and the Git workflow.
All UCs remain TODO; technical/UI foundation evidence is tracked separately.
GitHub identity mapping and full Class/Sequence alignment remain pending.
