-- =============================================================================================
-- V4: what a Head Teacher / DOS manages inside a school an administrator created.
--
--   * school profile: contacts, ownership, levels offered, motto; logo in school_logo
--   * app_user.position: Head Teacher, DOS or Teacher within the school
--   * student + student_enrollment: the roster, one class per student per academic year
-- =============================================================================================

-- ------------------------------------------------------------------ school profile
ALTER TABLE school
    ADD COLUMN phone          varchar(20),
    ADD COLUMN email          varchar(150),
    ADD COLUMN po_box         varchar(40),
    ADD COLUMN motto          varchar(200),
    ADD COLUMN ownership      varchar(24),
    ADD COLUMN offers_nursery boolean NOT NULL DEFAULT false,
    ADD COLUMN offers_primary boolean NOT NULL DEFAULT false,
    ADD COLUMN offers_o_level boolean NOT NULL DEFAULT false,
    ADD COLUMN offers_a_level boolean NOT NULL DEFAULT false,
    ADD COLUMN offers_tvet    boolean NOT NULL DEFAULT false,
    ADD CONSTRAINT ck_school_ownership CHECK (ownership IN ('PUBLIC', 'GOVERNMENT_AIDED', 'PRIVATE'));

-- Kept in the database until the system has file storage: one small image per school.
CREATE TABLE school_logo (
    school_id    uuid PRIMARY KEY REFERENCES school (id) ON DELETE CASCADE,
    content_type varchar(24) NOT NULL,
    size_bytes   integer     NOT NULL,
    data         bytea       NOT NULL,
    updated_at   timestamptz NOT NULL DEFAULT now(),
    updated_by   uuid,
    CONSTRAINT ck_school_logo_type CHECK (content_type IN ('image/png', 'image/jpeg')),
    CONSTRAINT ck_school_logo_size CHECK (size_bytes > 0 AND size_bytes <= 524288)
);

-- ------------------------------------------------------------------ staff position
-- DOS shares the HEAD_TEACHER role (it validates lessons too); the position tells them apart.
ALTER TABLE app_user
    ADD COLUMN position varchar(24),
    ADD CONSTRAINT ck_app_user_position CHECK (position IN ('HEAD_TEACHER', 'DOS', 'TEACHER')),
    ADD CONSTRAINT ck_app_user_position_role CHECK (
        position IS NULL
        OR (position IN ('HEAD_TEACHER', 'DOS') AND role = 'HEAD_TEACHER')
        OR (position = 'TEACHER' AND role = 'TEACHER'));

UPDATE app_user SET position = role WHERE role IN ('HEAD_TEACHER', 'TEACHER');

-- ------------------------------------------------------------------ students
CREATE TABLE student (
    id             uuid PRIMARY KEY,
    version        integer      NOT NULL DEFAULT 0,
    state          varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at     timestamptz  NOT NULL DEFAULT now(),
    updated_at     timestamptz  NOT NULL DEFAULT now(),
    created_by     uuid,
    updated_by     uuid,
    school_id      uuid         NOT NULL REFERENCES school (id) ON DELETE RESTRICT,
    student_code   varchar(20)  NOT NULL,
    full_name      varchar(150) NOT NULL,
    sex            varchar(1)   NOT NULL,
    date_of_birth  date,
    guardian_phone varchar(20),
    CONSTRAINT ck_student_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_student_sex CHECK (sex IN ('M', 'F')),
    CONSTRAINT uq_student_code UNIQUE (school_id, student_code)
);

CREATE INDEX ix_student_school ON student (school_id);

-- A move to another class archives the old row, so history stays.
CREATE TABLE student_enrollment (
    id               uuid PRIMARY KEY,
    version          integer     NOT NULL DEFAULT 0,
    state            varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    created_by       uuid,
    updated_by       uuid,
    student_id       uuid        NOT NULL REFERENCES student (id) ON DELETE RESTRICT,
    class_group_id   uuid        NOT NULL REFERENCES class_group (id) ON DELETE RESTRICT,
    academic_year_id uuid        NOT NULL REFERENCES academic_year (id) ON DELETE RESTRICT,
    CONSTRAINT ck_student_enrollment_state CHECK (state IN ('ACTIVE', 'INACTIVE'))
);

CREATE UNIQUE INDEX uq_enrollment_student_year ON student_enrollment (student_id, academic_year_id)
    WHERE state = 'ACTIVE';
CREATE INDEX ix_enrollment_class ON student_enrollment (class_group_id) WHERE state = 'ACTIVE';
