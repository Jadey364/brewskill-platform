# Testing And Quality Gates

Run backend Maven verify (Java 17), frontend npm ci/lint/test:run/build and Compose
config validation. Integrated changes also need real PostgreSQL/gateway health and
affected UI/API evidence. Do not disable tests, invent pass counts or hide failures.
Test main, alternate, exception, validation, role/assignment and persistence behavior
appropriate to the slice. H2 tests do not prove PostgreSQL-specific migration behavior.
Record commands, environments, outcomes, limitations and trace source.
