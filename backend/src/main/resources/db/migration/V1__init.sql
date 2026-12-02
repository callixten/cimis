-- CIMIS - initial schema.
--
-- The source of truth for every table, index and constraint. Change it with a new V<n>
-- migration, never by editing this file once applied (Flyway checksums it).
--
-- Conventions (see CLAUDE.md):
--   * Every table carries the BaseEntity columns: id, version, state, created_at/updated_at,
--     created_by/updated_by. `state` is an archive flag only - business lifecycles live in
--     each table's own `status` column.
--   * Enums are varchar + CHECK, mapped EnumType.STRING. A new constant needs a migration.
--   * Teaching/calendar dates are `date` (Kigali business dates); instants are `timestamptz`.
--   * Progress is NEVER stored as a live figure. It is summed from VALIDATED teaching_record
--     rows on every read. progress_snapshot is a dated history copy for trend charts only.

-- =====================================================================================
-- Organisation: district > sector > school
-- =====================================================================================

CREATE TABLE district (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    code        varchar(16)  NOT NULL,
    name        varchar(100) NOT NULL,
    province    varchar(50)  NOT NULL,
    CONSTRAINT ck_district_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_district_code UNIQUE (code)
);

CREATE TABLE sector (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    district_id uuid         NOT NULL REFERENCES district (id) ON DELETE RESTRICT,
    code        varchar(16)  NOT NULL,
    name        varchar(100) NOT NULL,
    CONSTRAINT ck_sector_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_sector_code UNIQUE (code)
);
CREATE INDEX ix_sector_district ON sector (district_id);

CREATE TABLE school (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    sector_id   uuid         NOT NULL REFERENCES sector (id) ON DELETE RESTRICT,
    code        varchar(16)  NOT NULL,
    name        varchar(150) NOT NULL,
    CONSTRAINT ck_school_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_school_code UNIQUE (code)
);
CREATE INDEX ix_school_sector ON school (sector_id);

-- =====================================================================================
-- Users. The role fixes which scope column is filled (ck_app_user_scope), mirroring
-- EUserRole.getScopeLevel().
-- =====================================================================================

CREATE TABLE app_user (
    id                   uuid PRIMARY KEY,
    version              integer      NOT NULL DEFAULT 0,
    state                varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at           timestamptz  NOT NULL DEFAULT now(),
    updated_at           timestamptz  NOT NULL DEFAULT now(),
    created_by           uuid,
    updated_by           uuid,
    username             varchar(64)  NOT NULL,
    password_hash        varchar(72)  NOT NULL,
    full_name            varchar(150) NOT NULL,
    email                varchar(150),
    phone                varchar(20),
    role                 varchar(24)  NOT NULL,
    district_id          uuid REFERENCES district (id) ON DELETE RESTRICT,
    sector_id            uuid REFERENCES sector (id) ON DELETE RESTRICT,
    school_id            uuid REFERENCES school (id) ON DELETE RESTRICT,
    token_version        integer      NOT NULL DEFAULT 0,
    must_change_password boolean      NOT NULL DEFAULT true,
    failed_login_count   smallint     NOT NULL DEFAULT 0,
    locked_until         timestamptz,
    last_login_at        timestamptz,
    CONSTRAINT ck_app_user_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_app_user_role CHECK (role IN ('SYSTEM_ADMIN', 'NATIONAL_ADMIN', 'DISTRICT_ADMIN',
                                                 'SECTOR_ADMIN', 'HEAD_TEACHER', 'TEACHER')),
    CONSTRAINT ck_app_user_scope CHECK (
        (role IN ('SYSTEM_ADMIN', 'NATIONAL_ADMIN')
            AND district_id IS NULL AND sector_id IS NULL AND school_id IS NULL)
        OR (role = 'DISTRICT_ADMIN' AND district_id IS NOT NULL AND sector_id IS NULL AND school_id IS NULL)
        OR (role = 'SECTOR_ADMIN' AND sector_id IS NOT NULL AND school_id IS NULL)
        OR (role IN ('HEAD_TEACHER', 'TEACHER') AND school_id IS NOT NULL))
);
CREATE UNIQUE INDEX uq_app_user_username ON app_user (lower(username));
CREATE INDEX ix_app_user_school ON app_user (school_id);

-- =====================================================================================
-- Academic structure: years, terms, non-teaching breaks, grades, subjects, classes
-- =====================================================================================

CREATE TABLE academic_year (
    id          uuid PRIMARY KEY,
    version     integer     NOT NULL DEFAULT 0,
    state       varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    name        varchar(20) NOT NULL,
    start_date  date        NOT NULL,
    end_date    date        NOT NULL,
    CONSTRAINT ck_academic_year_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_academic_year_dates CHECK (end_date > start_date),
    CONSTRAINT uq_academic_year_name UNIQUE (name)
);

CREATE TABLE term (
    id               uuid PRIMARY KEY,
    version          integer     NOT NULL DEFAULT 0,
    state            varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    created_by       uuid,
    updated_by       uuid,
    academic_year_id uuid        NOT NULL REFERENCES academic_year (id) ON DELETE RESTRICT,
    term_no          smallint    NOT NULL,
    name             varchar(40) NOT NULL,
    start_date       date        NOT NULL,
    end_date         date        NOT NULL,
    CONSTRAINT ck_term_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_term_no CHECK (term_no BETWEEN 1 AND 3),
    CONSTRAINT ck_term_dates CHECK (end_date > start_date),
    CONSTRAINT uq_term UNIQUE (academic_year_id, term_no)
);

-- Mid-term breaks, public holidays, exam weeks: days inside a term with no teaching. The
-- teaching calendar (TeachingCalendar) skips them when counting weeks elapsed/remaining.
CREATE TABLE calendar_break (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    term_id     uuid         NOT NULL REFERENCES term (id) ON DELETE RESTRICT,
    name        varchar(100) NOT NULL,
    start_date  date         NOT NULL,
    end_date    date         NOT NULL,
    CONSTRAINT ck_calendar_break_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_calendar_break_dates CHECK (end_date >= start_date)
);
CREATE INDEX ix_calendar_break_term ON calendar_break (term_id);

-- P1..P6, S1..S6. level_band drives the P1-P3 / P4-P6 / S1-S3 / S4-S6 filters.
CREATE TABLE grade (
    id          uuid PRIMARY KEY,
    version     integer     NOT NULL DEFAULT 0,
    state       varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    code        varchar(8)  NOT NULL,
    name        varchar(40) NOT NULL,
    level_band  varchar(24) NOT NULL,
    sort_order  smallint    NOT NULL,
    CONSTRAINT ck_grade_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_grade_level_band CHECK (level_band IN ('P1_P3', 'P4_P6', 'S1_S3', 'S4_S6')),
    CONSTRAINT uq_grade_code UNIQUE (code)
);

CREATE TABLE subject (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    code        varchar(16)  NOT NULL,
    name        varchar(100) NOT NULL,
    CONSTRAINT ck_subject_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_subject_code UNIQUE (code)
);

-- A stream of learners in one school, grade and year: "P5 A".
CREATE TABLE class_group (
    id               uuid PRIMARY KEY,
    version          integer     NOT NULL DEFAULT 0,
    state            varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now(),
    created_by       uuid,
    updated_by       uuid,
    school_id        uuid        NOT NULL REFERENCES school (id) ON DELETE RESTRICT,
    academic_year_id uuid        NOT NULL REFERENCES academic_year (id) ON DELETE RESTRICT,
    grade_id         uuid        NOT NULL REFERENCES grade (id) ON DELETE RESTRICT,
    name             varchar(40) NOT NULL,
    CONSTRAINT ck_class_group_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_class_group UNIQUE (school_id, academic_year_id, name)
);

-- =====================================================================================
-- Official curriculum: version > syllabus (grade x subject) > unit > topic > outcome
-- =====================================================================================

CREATE TABLE curriculum_version (
    id             uuid PRIMARY KEY,
    version        integer      NOT NULL DEFAULT 0,
    state          varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at     timestamptz  NOT NULL DEFAULT now(),
    updated_at     timestamptz  NOT NULL DEFAULT now(),
    created_by     uuid,
    updated_by     uuid,
    code           varchar(24)  NOT NULL,
    name           varchar(150) NOT NULL,
    effective_from date         NOT NULL,
    status         varchar(24)  NOT NULL,
    CONSTRAINT ck_curriculum_version_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_curriculum_version_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'RETIRED')),
    CONSTRAINT uq_curriculum_version_code UNIQUE (code)
);

-- The syllabus of one subject in one grade, under one curriculum version.
CREATE TABLE syllabus (
    id                    uuid PRIMARY KEY,
    version               integer     NOT NULL DEFAULT 0,
    state                 varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at            timestamptz NOT NULL DEFAULT now(),
    updated_at            timestamptz NOT NULL DEFAULT now(),
    created_by            uuid,
    updated_by            uuid,
    curriculum_version_id uuid        NOT NULL REFERENCES curriculum_version (id) ON DELETE RESTRICT,
    grade_id              uuid        NOT NULL REFERENCES grade (id) ON DELETE RESTRICT,
    subject_id            uuid        NOT NULL REFERENCES subject (id) ON DELETE RESTRICT,
    periods_per_week      smallint    NOT NULL,
    CONSTRAINT ck_syllabus_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_syllabus_periods_per_week CHECK (periods_per_week BETWEEN 1 AND 20),
    CONSTRAINT uq_syllabus UNIQUE (curriculum_version_id, grade_id, subject_id)
);

CREATE TABLE curriculum_unit (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    syllabus_id uuid         NOT NULL REFERENCES syllabus (id) ON DELETE RESTRICT,
    unit_no     smallint     NOT NULL,
    title       varchar(200) NOT NULL,
    key_competence varchar(500),
    CONSTRAINT ck_curriculum_unit_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_curriculum_unit UNIQUE (syllabus_id, unit_no)
);

-- planned_periods is the denominator of every completion figure.
-- planned_term_no places the topic in the year, so a term's progress counts only its topics.
CREATE TABLE topic (
    id              uuid PRIMARY KEY,
    version         integer      NOT NULL DEFAULT 0,
    state           varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at      timestamptz  NOT NULL DEFAULT now(),
    updated_at      timestamptz  NOT NULL DEFAULT now(),
    created_by      uuid,
    updated_by      uuid,
    unit_id         uuid         NOT NULL REFERENCES curriculum_unit (id) ON DELETE RESTRICT,
    topic_no        smallint     NOT NULL,
    title           varchar(200) NOT NULL,
    planned_periods smallint     NOT NULL,
    planned_term_no smallint     NOT NULL,
    CONSTRAINT ck_topic_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_topic_planned_periods CHECK (planned_periods > 0),
    CONSTRAINT ck_topic_planned_term CHECK (planned_term_no BETWEEN 1 AND 3),
    CONSTRAINT uq_topic UNIQUE (unit_id, topic_no)
);

CREATE TABLE learning_outcome (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    topic_id    uuid         NOT NULL REFERENCES topic (id) ON DELETE RESTRICT,
    seq_no      smallint     NOT NULL,
    kind        varchar(24)  NOT NULL,
    description varchar(500) NOT NULL,
    CONSTRAINT ck_learning_outcome_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_learning_outcome_kind CHECK (kind IN ('KNOWLEDGE', 'SKILL', 'ATTITUDE')),
    CONSTRAINT uq_learning_outcome UNIQUE (topic_id, seq_no)
);

-- =====================================================================================
-- Teaching assignment: who teaches which syllabus to which class
-- =====================================================================================

CREATE TABLE teaching_assignment (
    id              uuid PRIMARY KEY,
    version         integer     NOT NULL DEFAULT 0,
    state           varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    created_by      uuid,
    updated_by      uuid,
    teacher_user_id uuid        NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    class_group_id  uuid        NOT NULL REFERENCES class_group (id) ON DELETE RESTRICT,
    syllabus_id     uuid        NOT NULL REFERENCES syllabus (id) ON DELETE RESTRICT,
    CONSTRAINT ck_teaching_assignment_state CHECK (state IN ('ACTIVE', 'INACTIVE'))
);
-- One active teacher per class and subject; a handover archives the old row.
CREATE UNIQUE INDEX uq_assignment_class_syllabus ON teaching_assignment (class_group_id, syllabus_id)
    WHERE state = 'ACTIVE';
CREATE INDEX ix_assignment_teacher ON teaching_assignment (teacher_user_id);

-- =====================================================================================
-- Planning: schemes of work and planned lessons (Planning Engine)
-- =====================================================================================

CREATE TABLE scheme_of_work (
    id            uuid PRIMARY KEY,
    version       integer     NOT NULL DEFAULT 0,
    state         varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at    timestamptz NOT NULL DEFAULT now(),
    updated_at    timestamptz NOT NULL DEFAULT now(),
    created_by    uuid,
    updated_by    uuid,
    assignment_id uuid        NOT NULL REFERENCES teaching_assignment (id) ON DELETE RESTRICT,
    term_id       uuid        NOT NULL REFERENCES term (id) ON DELETE RESTRICT,
    status        varchar(24) NOT NULL,
    CONSTRAINT ck_scheme_of_work_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_scheme_of_work_status CHECK (status IN ('DRAFT', 'FINAL')),
    CONSTRAINT uq_scheme_of_work UNIQUE (assignment_id, term_id)
);

CREATE TABLE planned_lesson (
    id                uuid PRIMARY KEY,
    version           integer      NOT NULL DEFAULT 0,
    state             varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at        timestamptz  NOT NULL DEFAULT now(),
    updated_at        timestamptz  NOT NULL DEFAULT now(),
    created_by        uuid,
    updated_by        uuid,
    scheme_of_work_id uuid         NOT NULL REFERENCES scheme_of_work (id) ON DELETE RESTRICT,
    topic_id          uuid         NOT NULL REFERENCES topic (id) ON DELETE RESTRICT,
    week_no           smallint     NOT NULL,
    periods           smallint     NOT NULL,
    title             varchar(200) NOT NULL,
    CONSTRAINT ck_planned_lesson_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_planned_lesson_week CHECK (week_no BETWEEN 1 AND 20),
    CONSTRAINT ck_planned_lesson_periods CHECK (periods > 0)
);
CREATE INDEX ix_planned_lesson_scheme ON planned_lesson (scheme_of_work_id);

-- =====================================================================================
-- Pedagogical documents (Document Generation Engine output)
-- =====================================================================================

CREATE TABLE pedagogical_document (
    id            uuid PRIMARY KEY,
    version       integer      NOT NULL DEFAULT 0,
    state         varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_at    timestamptz  NOT NULL DEFAULT now(),
    created_by    uuid,
    updated_by    uuid,
    owner_user_id uuid         NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    assignment_id uuid REFERENCES teaching_assignment (id) ON DELETE RESTRICT,
    doc_type      varchar(24)  NOT NULL,
    title         varchar(200) NOT NULL,
    status        varchar(24)  NOT NULL,
    storage_key   varchar(300),
    CONSTRAINT ck_pedagogical_document_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_pedagogical_document_type CHECK (doc_type IN ('LESSON_PLAN', 'UNIT_PLAN', 'SCHEME_OF_WORK',
                                                                'ASSESSMENT', 'TEACHING_NOTES')),
    CONSTRAINT ck_pedagogical_document_status CHECK (status IN ('DRAFT', 'FINAL'))
);
CREATE INDEX ix_pedagogical_document_owner ON pedagogical_document (owner_user_id);

-- =====================================================================================
-- Teaching records: what was actually taught. Append-only evidence.
--
-- Only VALIDATED rows count towards progress. A record is never edited after review and
-- never deleted; a wrong record is REJECTED with a reason and the teacher records again.
-- =====================================================================================

CREATE TABLE teaching_record (
    id                   uuid PRIMARY KEY,
    version              integer       NOT NULL DEFAULT 0,
    state                varchar(24)   NOT NULL DEFAULT 'ACTIVE',
    created_at           timestamptz   NOT NULL DEFAULT now(),
    updated_at           timestamptz   NOT NULL DEFAULT now(),
    created_by           uuid,
    updated_by           uuid,
    assignment_id        uuid          NOT NULL REFERENCES teaching_assignment (id) ON DELETE RESTRICT,
    topic_id             uuid          NOT NULL REFERENCES topic (id) ON DELETE RESTRICT,
    taught_on            date          NOT NULL,
    periods              smallint      NOT NULL,
    content_covered      varchar(1000) NOT NULL,
    remarks              varchar(1000),
    status               varchar(24)   NOT NULL,
    submitted_by_user_id uuid          NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    reviewed_at          timestamptz,
    reviewed_by_user_id  uuid REFERENCES app_user (id) ON DELETE RESTRICT,
    rejection_reason     varchar(500),
    CONSTRAINT ck_teaching_record_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_teaching_record_status CHECK (status IN ('SUBMITTED', 'VALIDATED', 'REJECTED')),
    CONSTRAINT ck_teaching_record_periods CHECK (periods BETWEEN 1 AND 10),
    -- Review stamps are present exactly when the record has been reviewed.
    CONSTRAINT ck_teaching_record_review CHECK (
        (status = 'SUBMITTED' AND reviewed_at IS NULL AND reviewed_by_user_id IS NULL)
        OR (status IN ('VALIDATED', 'REJECTED') AND reviewed_at IS NOT NULL AND reviewed_by_user_id IS NOT NULL)),
    CONSTRAINT ck_teaching_record_rejection CHECK ((status = 'REJECTED') = (rejection_reason IS NOT NULL)),
    -- Nobody validates their own teaching.
    CONSTRAINT ck_teaching_record_reviewer CHECK (reviewed_by_user_id IS NULL
                                                  OR reviewed_by_user_id <> submitted_by_user_id)
);
CREATE INDEX ix_teaching_record_assignment ON teaching_record (assignment_id, status, taught_on);
CREATE INDEX ix_teaching_record_pending ON teaching_record (assignment_id) WHERE status = 'SUBMITTED';

-- =====================================================================================
-- Assessments planned for a term (Assessment Planner)
-- =====================================================================================

CREATE TABLE assessment_plan (
    id              uuid PRIMARY KEY,
    version         integer      NOT NULL DEFAULT 0,
    state           varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at      timestamptz  NOT NULL DEFAULT now(),
    updated_at      timestamptz  NOT NULL DEFAULT now(),
    created_by      uuid,
    updated_by      uuid,
    school_id       uuid         NOT NULL REFERENCES school (id) ON DELETE RESTRICT,
    term_id         uuid         NOT NULL REFERENCES term (id) ON DELETE RESTRICT,
    -- NULL means every class / every subject in the school.
    class_group_id  uuid REFERENCES class_group (id) ON DELETE RESTRICT,
    subject_id      uuid REFERENCES subject (id) ON DELETE RESTRICT,
    kind            varchar(24)  NOT NULL,
    title           varchar(200) NOT NULL,
    scheduled_on    date         NOT NULL,
    preparation_pct smallint     NOT NULL DEFAULT 0,
    CONSTRAINT ck_assessment_plan_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_assessment_plan_kind CHECK (kind IN ('FORMATIVE', 'MID_TERM', 'PRACTICAL', 'END_OF_TERM')),
    CONSTRAINT ck_assessment_plan_preparation CHECK (preparation_pct BETWEEN 0 AND 100)
);
CREATE INDEX ix_assessment_plan_school_term ON assessment_plan (school_id, term_id);

-- =====================================================================================
-- Progress history (trend charts). Never read as the current figure.
-- =====================================================================================

CREATE TABLE progress_snapshot (
    id                uuid PRIMARY KEY,
    version           integer     NOT NULL DEFAULT 0,
    state             varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    created_by        uuid,
    updated_by        uuid,
    assignment_id     uuid        NOT NULL REFERENCES teaching_assignment (id) ON DELETE RESTRICT,
    term_id           uuid        NOT NULL REFERENCES term (id) ON DELETE RESTRICT,
    taken_on          date        NOT NULL,
    planned_periods   integer     NOT NULL,
    completed_periods integer     NOT NULL,
    status            varchar(24) NOT NULL,
    CONSTRAINT ck_progress_snapshot_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_progress_snapshot_status CHECK (status IN ('ON_TRACK', 'AT_RISK', 'BEHIND')),
    CONSTRAINT uq_progress_snapshot UNIQUE (assignment_id, taken_on)
);

-- =====================================================================================
-- Notifications (in-app; SMS/email go through ExternalNotifier)
-- =====================================================================================

CREATE TABLE notification (
    id                uuid PRIMARY KEY,
    version           integer       NOT NULL DEFAULT 0,
    state             varchar(24)   NOT NULL DEFAULT 'ACTIVE',
    created_at        timestamptz   NOT NULL DEFAULT now(),
    updated_at        timestamptz   NOT NULL DEFAULT now(),
    created_by        uuid,
    updated_by        uuid,
    recipient_user_id uuid          NOT NULL REFERENCES app_user (id) ON DELETE RESTRICT,
    severity          varchar(24)   NOT NULL,
    title             varchar(150)  NOT NULL,
    body              varchar(1000) NOT NULL,
    link_path         varchar(300),
    read_at           timestamptz,
    CONSTRAINT ck_notification_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_notification_severity CHECK (severity IN ('URGENT', 'WARNING', 'INFO', 'SUCCESS'))
);
CREATE INDEX ix_notification_recipient ON notification (recipient_user_id, created_at DESC);

-- =====================================================================================
-- Audit trail. Append-only; not a BaseEntity (never updated, never archived).
-- =====================================================================================

CREATE TABLE audit_record (
    id            uuid PRIMARY KEY,
    occurred_at   timestamptz   NOT NULL DEFAULT now(),
    actor_user_id uuid,
    action        varchar(48)   NOT NULL,
    entity_type   varchar(48)   NOT NULL,
    entity_id     uuid,
    detail        varchar(1000)
);
CREATE INDEX ix_audit_record_entity ON audit_record (entity_type, entity_id);
