# CIMIS — Curriculum Implementation Management Information System

A web platform that tracks curriculum implementation in Rwandan schools:

1. Administrators configure the official curriculum and its version.
2. Academic calendars, terms, classes, subjects and teaching assignments are configured.
3. Teachers generate schemes of work and lesson plans from the curriculum.
4. Teachers record the lessons they actually taught.
5. A Head Teacher or DOS validates the records. Only validated records count.
6. The Progress Engine calculates syllabus coverage and compares it with the expected pace.
7. The Prediction Engine forecasts completion and flags delays (On Track / At Risk / Behind).
8. Dashboards and alerts help stakeholders act.

These are the eight steps of section 8 of the CIMIS proposal (the "To_David" document). The stack
is the same as Ikimina's (Spring Boot 3 + Next.js 16), and so are the UI, the auth model and the
conventions. See [TECH_STACK.md](TECH_STACK.md) and [CLAUDE.md](CLAUDE.md).

## What works in this skeleton

| Area | Status |
|---|---|
| Sign-in: JWT in an httpOnly cookie, six roles, organisational scope | Working |
| Full V1 schema (every entity in proposal section 7.1) | Working |
| Teacher dashboard: term progress, syllabus coverage, classes, alerts | Working, real figures |
| Syllabus Tracker: per class and subject, topics, forecast | Working, real figures |
| Record a lesson (step 4) and the Head Teacher validation queue (step 5) | Working |
| Schedule & Topics: unfinished topics by planned teaching week | Working |
| My Documents and Assessment Planner | Read-only lists |
| Notifications: in-app; rejections notify the teacher | Working. SMS/email is a logging stub |
| Document generation (DOCX/PDF), scheme-of-work editor, curriculum admin | Not yet |
| School, sector, district and national dashboards | Placeholder page |

## Prerequisites

- Java 21, PostgreSQL 16+ (developed on 18), Node 20+ and pnpm 11.

## First-time setup

```bash
# 1. Create the role and the two databases (cimis, cimis_test). Run it once.
psql -d postgres -v pw="'choose-a-password'" -f db/setup.sql

# 2. Backend configuration
cp backend/.env.example backend/.env
#    set SPRING_DATASOURCE_PASSWORD (the password above)
#    set APP_SECURITY_JWT_SECRET    (openssl rand -base64 48)

# 3. Frontend configuration and dependencies
cp frontend/.env.example frontend/.env.local
cd frontend && pnpm install && cd ..
```

## Running

```bash
pnpm dev:backend     # Spring Boot on :8095 (same as: cd backend && mvn spring-boot:run)
pnpm dev             # Next.js on :3200. Open http://localhost:3200
```

`spring-boot:run` always uses the `dev` profile (configured in `backend/pom.xml`), which applies
the demo seed and debug logging. The packaged jar ignores that setting; production sets
`SPRING_PROFILES_ACTIVE` itself.

### Demo logins (dev seed). Every password is `Cimis@2026`

| Username | Role | Scope |
|---|---|---|
| `uwimana.marie` | Teacher | GS Kacyiru: P5 A Maths, P5 A SET, S1 A Maths |
| `ht.kacyiru` | Head Teacher / DOS | GS Kacyiru (validates Marie's lessons) |
| `ht.nyamirambo` | Head Teacher / DOS | GS Nyamirambo (another school) |
| `kacyiru.seo` | Sector Administrator | Kacyiru sector |
| `gasabo.deo` | District Administrator | Gasabo district |
| `national` | National Administrator | National |
| `sysadmin` | System Administrator | National |

The seed is anchored to Term 1 2026/2027 (7 Sep – 18 Dec 2026, with a mid-term break from 26 to
30 Oct). After 18 Dec the dashboards show that term's final figures until Term 2 has records.

To reset the dev database to the seed, run `./db/reset-dev.sh` and restart the backend.

## Checks

```bash
pnpm test:backend    # JUnit: forecast rules, teaching calendar, security filter, workflow (needs local Postgres)
pnpm typecheck && pnpm lint && pnpm build
```

## Layout

```
backend/   Spring Boot 3.5 / Java 21: modular monolith, Flyway, hand-rolled JWT filter
frontend/  Next.js 16 App Router / React 19 / Tailwind 4 / TanStack Query
db/        setup.sql (role + databases), reset-dev.sh
```
