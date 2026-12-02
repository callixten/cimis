# CIMIS — Tech Stack

CIMIS uses the same stack as Ikimina (`../ikimina/TECH_STACK.md`). This file records what was
copied, what was changed for curriculum tracking, and the risks that come with it.

## Architecture

The proposal (section 5) calls for a **modular monolith with layered design**. That is one
Spring Boot application with one package per business capability: organization, academic,
curriculum, assignment, planning, document, teaching, assessment, progress, prediction,
analytics, notification and audit, plus `security` and `common`. Each module has
controller → service → repository → domain layers. Modules call each other's services, never each
other's tables, apart from read-only native queries that join for display.

## Backend

| Layer | Choice |
|---|---|
| Language / runtime | Java 21, Maven wrapper |
| Framework | Spring Boot 3.5.14: Web MVC, Data JPA, Validation |
| Embedded server | Tomcat pinned to 10.1.55 (CVE pins carried over from Ikimina) |
| Database | PostgreSQL (driver 42.7.11), Hibernate, HikariCP |
| Schema | Flyway, `ddl-auto=validate`; demo seed in `db/seed` (dev and test only) |
| Auth | JWT (jjwt 0.12.6) in an httpOnly SameSite=Strict cookie, verified by a plain servlet filter; route table by role; bcrypt cost 12; lockout after 5 failures; revocation by `token_version` |
| Caching | Caffeine (token checks only) |
| Documents | Thymeleaf + openhtmltopdf for PDF; fastexcel for XLSX. DOCX needs Apache POI when the Document Generation Engine is built |
| Config | `.env` via dotenv-java; real environment variables win |
| Testing | JUnit 5 + AssertJ; integration tests against local PostgreSQL (`cimis_test`), not H2 |

## Frontend

| Layer | Choice |
|---|---|
| Build | TypeScript 5, Next.js 16.3.2 App Router |
| UI | React 19.2, Tailwind CSS 4 (`@theme`), Ikimina's shadcn-style primitives over Radix, lucide icons; brand colour dark green `#0b6e4f` (Ikimina uses navy) |
| Server state | TanStack Query 5 + axios (`withCredentials`, `/api` rewritten to the backend) |
| Forms | react-hook-form 7 + Zod 4 |
| Misc | sonner toasts, date-fns |

## Changes from Ikimina

| Ikimina | CIMIS | Why |
|---|---|---|
| Roles are data (`app_role`) with a permission enum | Six fixed roles (`EUserRole`); the route table checks the role | The proposal fixes six roles (section 10). Roles as data can come back if a ministry wants custom roles |
| `GroupScopeService`: one group per user | `OrgScopeService`: national / district / sector / school scope, from token claims | National hierarchy |
| OTP sign-in, SMS gateway, MoMo payments, file proofs | Removed | Not in the proposal. Notifications go through an `ExternalNotifier` seam that only logs for now |
| Money rules (append-only, reversals) | Same idea for teaching records: append-only, reviewed once, rejected with a reason | Records are evidence, the way money rows are |

## Risks to revisit

- **Hand-rolled auth at national scale.** It was kept to match Ikimina, as requested. It is safe
  while `AuthSecurityIT` stays green, but the role and scope model is larger than Ikimina's. If
  SSO with SDMS or another identity provider (OIDC) is needed, that is the point to move to
  Spring Security.
- **Users and schools duplicate SDMS.** CIMIS has its own `school` and `app_user` tables. In
  production they should be synced from SDMS (school codes, staff, class groups) rather than
  typed in twice.
- **National roll-ups.** Per-assignment computation is fine for a teacher or a school. For
  district and national dashboards, aggregate in SQL or schedule `progress_snapshot` rows; never
  store a live percentage.
