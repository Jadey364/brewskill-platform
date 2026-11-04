# Security

Deny unfinished endpoints; expose only GET /api/health in the baseline. Keep CSRF
enabled until an approved identity design replaces the policy coherently. Do not add
fake login, JWT issuance, role enums, default accounts or blanket permitAll.
Future services enforce roles AND enrollment/assignment/ownership. Private scores and
media require authorized access. Keep credentials in ignored environment configuration;
no secrets/private evidence in logs or Git. Validate media type/size and storage lifecycle
against UC-04 when implemented. Review secure cookies and TLS at deployment time.
