# Development setup

Use JDK 17 (not a newer major: Maven Enforcer deliberately matches CI), Node 22.12+
on the 22 line or 24+, npm, Git, Docker Desktop/Linux containers and Compose v2.20+.

```powershell
cd D:\HocTap\SE\brewskill-platform
.\scripts\Initialize-LocalEnvironment.ps1
docker compose config --quiet
docker compose -p brewskill up -d --build
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```

Gateway: http://localhost:8080. The database and backend are also available on
loopback ports 5440 and 8085. No frontend host port is required. Local port overrides
live in `.env`. If a port is occupied, change it before startup; never stop another
project's services to free it.

If the full Compose stack is running, stop it with `docker compose -p brewskill down` first; the database volume is retained. For native Java/React development, start only PostgreSQL through Compose:

```powershell
docker compose -p brewskill up -d postgres
.\scripts\Start-Backend.ps1
# Separate terminal:
cd frontend
npm ci
npm run dev
```

Vite: http://localhost:5173. Its `/api` proxy targets port 8085. Set `JAVA_HOME`
to your JDK 17 location if Maven selects another Java. The backend launcher maps
root `.env` values; direct Maven run commands require DB_PASSWORD, DB_NAME,
DB_USERNAME and DB_PORT in the process environment. On Linux/macOS, export those
values privately and use `./mvnw spring-boot:run` and `npm run dev`.

`.env.example` has no usable password. The PowerShell initializer generates one
privately and preserves all existing settings. Changing the password on an already
initialized PostgreSQL volume does not rotate its database credentials; coordinate
an explicit database credential change. Do not delete volumes to solve this.

`docker compose -p brewskill down` stops this stack and preserves data.
Use `docker compose -p brewskill logs backend` to diagnose startup, with care to
avoid sharing secrets. Wait for Docker to report healthy services. A database
failure produces HTTP 503 at health. Unfinished API routes intentionally return
401/403; this is not a login implementation.

Git: use `chore/project-foundation` or `feature/uc-XX-description`, focused commits,
and the PR template. No remote or initial commit is required by this scaffold.
Maven Wrapper executable permission is tracked; `.cmd` files use CRLF on checkout.
