-- =====================================================================================
-- V7: academic-year lifecycle and the per-year staff roster.
--
-- A year is PLANNED (being prepared by an administrator, not selectable), CURRENT (the one
-- everyone works in; at most one) or CLOSED (an earlier year; still selectable and editable).
-- An administrator opens the next year, which closes the previous current one.
-- =====================================================================================

ALTER TABLE academic_year
    ADD COLUMN status varchar(24) NOT NULL DEFAULT 'PLANNED',
    ADD CONSTRAINT ck_academic_year_status CHECK (status IN ('PLANNED', 'CURRENT', 'CLOSED'));

CREATE UNIQUE INDEX uq_academic_year_current ON academic_year ((true)) WHERE status = 'CURRENT';

-- Backfill by start date only (no business date in SQL): the newest year is current, the
-- earlier ones are closed.
UPDATE academic_year SET status = 'CLOSED';
UPDATE academic_year SET status = 'CURRENT'
WHERE id = (SELECT id FROM academic_year WHERE state = 'ACTIVE' ORDER BY start_date DESC LIMIT 1);

-- Who works at a school in a given year. Accounts stay; a year's roster lists who is on staff.
-- Leaving a year archives the row; it is never deleted.
CREATE TABLE school_staff_year (
    id               uuid PRIMARY KEY,
    version          integer     NOT NULL DEFAULT 0,
    state            varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    created_by       uuid,
    updated_by       uuid,
    school_id        uuid        NOT NULL REFERENCES school (id) ON DELETE RESTRICT,
    user_id          uuid        NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    academic_year_id uuid        NOT NULL REFERENCES academic_year (id) ON DELETE RESTRICT,
    CONSTRAINT ck_school_staff_year_state CHECK (state IN ('ACTIVE', 'INACTIVE'))
);

CREATE UNIQUE INDEX uq_school_staff_year ON school_staff_year (user_id, academic_year_id)
    WHERE state = 'ACTIVE';
CREATE INDEX ix_school_staff_year_school ON school_staff_year (school_id, academic_year_id)
    WHERE state = 'ACTIVE';

-- Everyone on a school's staff today is on the current year's roster.
INSERT INTO school_staff_year (id, school_id, user_id, academic_year_id)
SELECT gen_random_uuid(), u.school_id, u.id, y.id
FROM app_user u
CROSS JOIN academic_year y
WHERE y.status = 'CURRENT'
  AND u.school_id IS NOT NULL
  AND u.position IS NOT NULL;
