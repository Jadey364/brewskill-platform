# Design boundary

Root package `edu.hcmute.brewskill`; modules identity, competency, training, practice,
assessment, analytics, recommendation, certification and technical common.
Business flow: Controller → Service interface/facade → ServiceImpl → Domain/DAO → DB.
Future module layers: controller, service, service/impl, dto, entity, dao, mapper, domain.
Create Java types only when an approved feature requires them.

React app/router and shared layout/API infrastructure are runnable. Feature directories
are documented boundaries; no business routes are wired. No invented ERD or migrations.
Read `docs/design/README.md` for inspected sources and unresolved role, lifecycle,
weight/threshold, assignment and sequence alignment. Keep conceptual diagrams separate
from approved physical DDL and observed implementation evidence.

## Frontend design system

Follow `docs/design/UI_DESIGN_SYSTEM.md` for all frontend work unless the owner approves
a design change. Tokens live in frontend/src/styles/tokens.css. Use the single
components/ui primitive library and app/layouts PublicLayout/DashboardLayout. `/ui`
and `/ui/dashboard` are public UI demonstrations, not business or identity features.
