-- =====================================================================================
-- V5: education levels, pathways and combinations.
--
-- Administrators (national or system) own the catalogue: pathways per level (General
-- Education, TVET, TTC...) and the combinations or trades under each (MPC, HEG, SOD...).
-- A school offers some of them; an A-Level or TVET class follows exactly one. A syllabus is
-- either common to its grade (combination_id NULL) or belongs to one combination, so a class
-- studies its grade's common courses plus those of its combination.
-- =====================================================================================

-- Grades can now also be Nursery or TVET. The level (Nursery, Primary, O-Level, A-Level, TVET)
-- is derived from the band in code (ELevelBand.level()), never stored twice.
ALTER TABLE grade DROP CONSTRAINT ck_grade_level_band;
ALTER TABLE grade ADD CONSTRAINT ck_grade_level_band
    CHECK (level_band IN ('NURSERY', 'P1_P3', 'P4_P6', 'S1_S3', 'S4_S6', 'TVET'));

CREATE TABLE pathway (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    code        varchar(16)  NOT NULL,
    name        varchar(100) NOT NULL,
    level       varchar(24)  NOT NULL,
    sort_order  smallint     NOT NULL DEFAULT 0,
    CONSTRAINT ck_pathway_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_pathway_level CHECK (level IN ('NURSERY', 'PRIMARY', 'O_LEVEL', 'A_LEVEL', 'TVET')),
    CONSTRAINT uq_pathway_code UNIQUE (code)
);

CREATE TABLE combination (
    id          uuid PRIMARY KEY,
    version     integer      NOT NULL DEFAULT 0,
    state       varchar(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    created_by  uuid,
    updated_by  uuid,
    pathway_id  uuid         NOT NULL REFERENCES pathway (id) ON DELETE RESTRICT,
    code        varchar(16)  NOT NULL,
    name        varchar(150) NOT NULL,
    CONSTRAINT ck_combination_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_combination_code UNIQUE (code)
);
CREATE INDEX ix_combination_pathway ON combination (pathway_id);

-- The combinations a school offers. Dropping one archives the row; it is never deleted.
CREATE TABLE school_combination (
    id              uuid PRIMARY KEY,
    version         integer     NOT NULL DEFAULT 0,
    state           varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    created_by      uuid,
    updated_by      uuid,
    school_id       uuid        NOT NULL REFERENCES school (id) ON DELETE RESTRICT,
    combination_id  uuid        NOT NULL REFERENCES combination (id) ON DELETE RESTRICT,
    CONSTRAINT ck_school_combination_state CHECK (state IN ('ACTIVE', 'INACTIVE'))
);
CREATE UNIQUE INDEX uq_school_combination ON school_combination (school_id, combination_id)
    WHERE state = 'ACTIVE';

-- A syllabus is common to its grade (NULL) or belongs to one combination.
ALTER TABLE syllabus ADD COLUMN combination_id uuid REFERENCES combination (id) ON DELETE RESTRICT;
ALTER TABLE syllabus DROP CONSTRAINT uq_syllabus;
CREATE UNIQUE INDEX uq_syllabus_common ON syllabus (curriculum_version_id, grade_id, subject_id)
    WHERE combination_id IS NULL;
CREATE UNIQUE INDEX uq_syllabus_combination ON syllabus (curriculum_version_id, grade_id, subject_id, combination_id)
    WHERE combination_id IS NOT NULL;

-- An A-Level or TVET class follows one combination; the service enforces when it is required.
ALTER TABLE class_group ADD COLUMN combination_id uuid REFERENCES combination (id) ON DELETE RESTRICT;
