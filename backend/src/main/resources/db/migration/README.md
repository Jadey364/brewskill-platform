# Database migrations

No business schema or seed data is approved at foundation stage.
Flyway is enabled and creates only its own schema history table on a fresh database.
After reviewing the report Class Diagram and relational design, add the first
approved `V1__description.sql`. Use append-only versioned migrations after sharing.
Never use Hibernate schema updates or Flyway clean to change a shared database.
