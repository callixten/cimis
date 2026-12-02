# Conventions — CIMIS

Rules for working in this repository. Where this file is silent, follow the surrounding code. The
conventions come from Ikimina (`../ikimina/CLAUDE.md`), adapted to curriculum tracking.

The short version: **progress is never stored, only validated records count, and scope comes from
the token.**

---

## 1. The progress rules

These are not style preferences. Breaking one produces a wrong percentage that nothing will catch.

- **Never store a progress figure.** Coverage, pace, the forecast and topic status are computed
  in `progress/service/ProgressService` and `prediction/service/*` on every read.
  `progress_snapshot` is a dated history copy for trend charts, never the current figure. If a
  roll-up gets slow, add a Caffeine cache or a materialised view with explicit eviction, never a
  column.
- **Only `status = 'VALIDATED'` teaching records count.** Every aggregate filters on it.
  `SUBMITTED` periods are shown separately as "awaiting validation".
- **A topic counts at most its `planned_periods`.** Over-teaching one topic never completes another.
- **Teaching records are evidence: append-only.** They are reviewed once and never edited or
  deleted. A wrong record is `REJECTED` with a reason, and the teacher records the lesson again.
  The CHECKs on `teaching_record` (review stamps, reviewer ≠ submitter) are tested in
  `ProgressWorkflowIT`.
- **Forecast rules live in `CompletionForecaster` and stay pure.** They are rule-based and
  explainable, per proposal section 9.2. Change a rule there and in `CompletionForecasterTest`
  together. The two knobs are `app.progress.pace-window-weeks` and `app.progress.at-risk-margin`.
- **Teaching time is teaching days.** Monday to Friday inside the term, minus `calendar_break`
  rows; five days make a week. Use `TeachingCalendar`. Never use calendar weeks.
- **Today comes from the injected `businessClock` (Africa/Kigali).** Never call `LocalDate.now()`
  without it and never use `now()` in SQL for a business date.

## 2. Schema changes

- **`V1__init.sql` is the source of truth.** Change the schema with a new `V<n>` migration. Never
  edit an applied one, and never change the schema by hand in psql.
- **`ddl-auto=validate` gives false confidence.** It checks tables, columns, types and
  nullability, but not CHECKs, defaults or partial-index predicates. Constraints get a test.
- **Enums are `varchar(24)` + CHECK and `@Enumerated(STRING)`.** A new constant needs a migration.
  Never use `EnumType.ORDINAL`.
- **`smallint` columns map to `Short`.** Hibernate's validate refuses `Integer` against `int2`.
- **Native-query projections return `Instant` for `timestamptz`.** `OffsetDateTime` fails at
  runtime with "Cannot project java.time.Instant".
- **`state` is not a status.** `BaseEntity.state` only archives a row. Lifecycles live in each
  table's `status`. Never expose `state` in a DTO.
- The demo seed is `db/seed/V900__seed_demo.sql` (dev and test only). Its header table states
  the figures the integration tests assert. Update both together.

## 3. Backend structure

```
rw/cimis/
  <module>/        organization, academic, curriculum, assignment, planning, document,
                   teaching, assessment, progress, prediction, analytics, notification, audit
    controller/    @RestController: thin, typed bodies, no business logic
    service/       concrete @Service classes (no interfaces, no impl/)
    repository/    Spring Data; native read models as interface projections
    domain/        JPA entities + E-prefixed enums
    dto/           records
    mapper/        static final classes
  common/          BaseEntity, config, exceptions, PageResponseDto, PageRequestUtils
  security/        JwtAuthFilter, RouteAuthorization, auth
```

- **Every new endpoint needs a rule in `RouteAuthorization`.** An unlisted path returns 403 for
  every authenticated caller, by design.
- **The route table decides which roles reach an endpoint. `OrgScopeService` decides which rows
  they see.** Any id naming a school, sector or district goes through it. Teacher endpoints take
  no teacher id: the teacher is `@CurrentUser`.
- **Lists are paginated** (`PageResponseDto`, `PageRequestUtils.clamped`), except lists bounded
  by construction (a teacher's assignments, one term's assessments), which say so in a comment.
- Throw the domain exceptions in `common/exception`, never a bare `RuntimeException`. Messages are
  read by teachers, so write what to do next.
- State-changing workflow steps write an `audit_record` (`AuditService`, which joins the caller's
  transaction).

## 4. Security (no Spring Security, as in Ikimina)

`JwtAuthFilter` owns algorithm pinning, expiry, revocation via `token_version`, failing closed
and security headers. `AuthSecurityIT` asserts each of these directly. Nothing else in the stack
would notice a regression, so never weaken that test to make a refactor pass. Changing a
password or role must bump `token_version` and call `TokenValidationService.invalidateAll()`.

## 5. Frontend

- **The UI is Ikimina's:** same `components/ui` primitives, sidebar/header/bottom-nav shell, and
  `Skeleton` / `Empty` / `ErrorState` states. The one deliberate difference is the brand colour:
  **dark green `#0b6e4f`** (from the PDF mockups) instead of Ikimina's navy. It is set once, in the
  `@theme` tokens in `globals.css` - use `brand` / `brand-hover` / `brand-light`, never a literal.
  The PDF mockups give each screen its content and its colour, not its layout.
- Server state is TanStack Query: keys in `hooks/rq/keys.ts`, one hook file per area. A mutation
  that can move a progress figure invalidates `teacher`, `records` and `notifications`.
- Forms use react-hook-form + Zod, and `SelectField` for selects.
- Toasts come from `sonner` (`<Toaster>` is mounted in `providers.tsx`).
- Status colours come only from `statusTone` and `progressTone`. Completed is green, At risk is
  amber, Behind is red.
- Keep files under 250 lines (an ESLint warning). Keep pages thin and split cards into siblings.
- Next 16: `proxy.ts`, not `middleware.ts`. Read `node_modules/next/dist/docs/` before using an API
  you have not used in this version.

## 6. Verifying a change

- Backend: `./mvnw clean test-compile`, then `./mvnw test`. An incremental `-o -q compile` can
  report success without compiling.
- Frontend: `pnpm typecheck && pnpm lint && pnpm build`.
