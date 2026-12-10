# BrewSkill

From practice to proficiency.

**Web-Based Barista Training & Competency Assessment Platform**

HCM-UTE Group 06 · Competency-based training, practical evidence submission, performance assessment, competency analytics, training recommendations, and certification management.

## Quick start

On Windows, start Docker Desktop in Linux container mode and open PowerShell 7.2 or later. Git, Docker Desktop, and PowerShell are required to start the application.

```powershell
git clone https://github.com/Jadey364/brewskill-platform.git
cd brewskill-platform

.\scripts\Initialize-LocalEnvironment.ps1
.\scripts\Initialize-Authentication.ps1

docker compose -p brewskill up -d --build
```

Open [localhost:8080](http://localhost:8080/).

Check application status and backend readiness:

```powershell
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```

Stop the application:

```powershell
docker compose -p brewskill down
```

Stopping the application preserves database records and uploaded files. For environment configuration, port conflicts, or existing databases, see the [development setup guide](docs/development/SETUP.md).

## Demo accounts

Sign in at [/login](http://localhost:8080/login). Use these credentials for local demonstrations only.

| Role | Username | Password |
|---|---|---|
| Manager | `phuong123` | `123456789` |
| Trainer | `dat123` | `123456789` |
| Trainer | `ha123` | `123456789` |
| Trainer | `tuan123` | `123456789` |
| Barista | `an123` | `123456789` |
| Barista | `khoa123` | `123456789` |
| Barista | `giang123` | `123456789` |
| Barista | `ngoc123` | `123456789` |
| Administrator | `admin123` | `admin123456` |

**Recommended demo accounts:**

- **Manager (`phuong123`):** Training program management, competency models, Barista progress, and certifications.
- **Trainer (`dat123`):** Practice evidence review, performance assessment, and competency evaluation.
- **Barista (`an123`):** Completed training, competency results, and issued certificates.
- **Barista (`khoa123`):** Skill gaps and training recommendations.
- **Barista (`giang123`):** Active training programs and practice evidence submissions.
- **Barista (`ngoc123`):** Training progress and pending video evidence.
- **Administrator (`admin123`):** User management, Manager role requests, and audit logs.

The prepared demo dataset includes 7 competency groups, 21 skills, 63 assessment criteria, 7 training programs, 50 practice evidence records, 37 assessments, and 6 issued certificates.

## User roles

Sign in at [/login](http://localhost:8080/login) or create an account at [/register](http://localhost:8080/register).

| Role | Main functions |
|---|---|
| Barista | Access assigned training programs, submit practice evidence, view competency results, and receive training recommendations. |
| Trainer | Manage competency models and training programs, assess practical performance, monitor Barista progress, and issue certificates. |
| Manager | Coordinate training programs, assign Trainers and Baristas, monitor competency development, and manage certifications. |
| Administrator | Manage user accounts, account access, role assignments, Manager approval requests, and audit logs. |

New users select a role during onboarding. Manager accounts require Administrator approval before accessing the Manager workspace.

For a fresh database, follow the [local Administrator provisioning guide](docs/development/LOCAL_ADMIN_PROFILE.md).

## Explore BrewSkill

**Barista workspace:** Assigned Training Programs · Practice Evidence · Competency Analytics · Training Recommendations.

**Trainer workspace:** Competency Models · Training Programs · Pending Assessments · Barista Progress · Certifications.

**Manager workspace:** Competency Models · Training Management · Barista Progress · Certifications.

**Administrator workspace:** User Management · Manager Role Requests · Audit Logs.

### Recommended demo workflow

1. Create competency groups, skills, and assessment criteria.
2. Create a training program and assign a Trainer and Baristas.
3. Sign in as a Barista and submit practice evidence.
4. Sign in as a Trainer and assess the submitted evidence.
5. Review competency scores, skill gaps, and training recommendations.
6. Issue a certificate to an eligible Barista.

## Google sign-in and email services

Google sign-in requires separate OAuth provider configuration. Email verification and password recovery require SMTP configuration.

For local email testing, configure Mailpit:

```powershell
.\scripts\Initialize-AccountSecurity.ps1 -LocalMailpit
docker compose --profile dev-mail -p brewskill up -d --build
```

Open the local email inbox at [localhost:8025](http://localhost:8025/).

See [.env.example](.env.example), [Google authentication](docs/api/uc01-google.md), and [account security setup](docs/development/UC01_ACCOUNT_SECURITY.md) for configuration details.

Keep your local `.env`, authentication keys, and service credentials private.

## Technology stack

- **Frontend:** React 19, React Router 7, JavaScript, Vite 8.
- **Backend:** Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA.
- **Database:** PostgreSQL 17, Flyway.
- **Authentication:** JWT, Google OAuth 2.0, role-based access control.
- **Deployment:** Docker Compose, Nginx.
- **Testing and CI:** JUnit 5, Mockito, Testcontainers, Vitest, GitHub Actions.

## Developer checks

Requires Java 17, Node.js 22.12+ (22.x) or Node.js 24+, npm, and Docker.

```powershell
cd frontend
npm ci
npm run check

cd ..\backend
.\mvnw.cmd verify
```

Backend integration tests require Docker for PostgreSQL Testcontainers.

[Requirements](docs/requirements/README.md) · [API contracts](docs/api/README.md) · [Architecture](docs/architecture/README.md) · [UI Design System](docs/design/UI_DESIGN_SYSTEM.md) · [Development Setup](docs/development/SETUP.md)

## Team

**HCMC University of Technology and Engineering (HCM-UTE)**

Faculty of Advanced Education · Project on Software Engineering · Group 06

**Lecturer:** Assoc. Prof. Dr. Hoang Van Dung

| Student ID | Full Name | Responsibilities |
|---|---|---|
| 23110004 | Võ Nguyễn Ngọc Bích | UC-01, UC-02, UC-03, UC-08 |
| 21110737 | Trần Nguyễn Minh Cường | UC-04, UC-05, UC-06, UC-07 |

Developed for academic purposes as part of the Project on Software Engineering course.
These accounts and records are available in the prepared Group 06 local demo database. They are not automatically created when starting the application with a fresh database.

For demo data preparation and account details, see the [local demo guide](docs/demo/LOCAL_DEMO_GUIDE.md).
