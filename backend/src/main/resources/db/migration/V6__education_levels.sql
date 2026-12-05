-- =====================================================================================
-- V6: education levels become data that administrators maintain.
--
-- Until now the five levels were a fixed list in code, and a school's "levels offered" were
-- five boolean columns. Levels now live in education_level; grades and pathways point at one,
-- and a school's offer is the school_level join table. Whether a level's classes follow a
-- combination is the level's has_combinations flag.
-- =====================================================================================

CREATE TABLE education_level (
    id                uuid PRIMARY KEY,
    version           integer     NOT NULL DEFAULT 0,
    state             varchar(24) NOT NULL DEFAULT 'ACTIVE',
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now(),
    created_by        uuid,
    updated_by        uuid,
    code              varchar(16) NOT NULL,
    name              varchar(60) NOT NULL,
    sort_order        smallint    NOT NULL DEFAULT 0,
    has_combinations  boolean     NOT NULL DEFAULT false,
    CONSTRAINT ck_education_level_state CHECK (state IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT uq_education_level_code UNIQUE (code)
);

-- The national levels (real data, not demo seed).
INSERT INTO education_level (id, code, name, sort_order, has_combinations) VALUES
    ('b0000000-0000-0000-0000-000000000001', 'NURSERY', 'Nursery', 1, false),
    ('b0000000-0000-0000-0000-000000000002', 'PRIMARY', 'Primary', 2, false),
    ('b0000000-0000-0000-0000-000000000003', 'O_LEVEL', 'O-Level', 3, false),
    ('b0000000-0000-0000-0000-000000000004', 'A_LEVEL', 'A-Level', 4, true),
    ('b0000000-0000-0000-0000-000000000005', 'TVET',    'TVET',    5, true);

-- Grades: the level is now stored; level_band stays for the tracker filters.
ALTER TABLE grade ADD COLUMN level_id uuid REFERENCES education_level (id) ON DELETE RESTRICT;
UPDATE grade g SET level_id = l.id
FROM education_level l
WHERE l.code = CASE g.level_band
                   WHEN 'NURSERY' THEN 'NURSERY'
                   WHEN 'P1_P3' THEN 'PRIMARY'
                   WHEN 'P4_P6' THEN 'PRIMARY'
                   WHEN 'S1_S3' THEN 'O_LEVEL'
                   WHEN 'S4_S6' THEN 'A_LEVEL'
                   WHEN 'TVET' THEN 'TVET'
               END;
ALTER TABLE grade ALTER COLUMN level_id SET NOT NULL;
CREATE INDEX ix_grade_level ON grade (level_id);

-- Pathways point at a level row instead of a level name.
ALTER TABLE pathway ADD COLUMN level_id uuid REFERENCES education_level (id) ON DELETE RESTRICT;
UPDATE pathway p SET level_id = l.id FROM education_level l WHERE l.code = p.level;
ALTER TABLE pathway ALTER COLUMN level_id SET NOT NULL;
ALTER TABLE pathway DROP CONSTRAINT ck_pathway_level;
ALTER TABLE pathway DROP COLUMN level;
CREATE INDEX ix_pathway_level ON pathway (level_id);

-- The levels a school offers.
CREATE TABLE school_level (
    school_id  uuid NOT NULL REFERENCES school (id) ON DELETE CASCADE,
    level_id   uuid NOT NULL REFERENCES education_level (id) ON DELETE RESTRICT,
    PRIMARY KEY (school_id, level_id)
);
INSERT INTO school_level (school_id, level_id)
SELECT s.id, l.id FROM school s JOIN education_level l ON
       (l.code = 'NURSERY' AND s.offers_nursery)
    OR (l.code = 'PRIMARY' AND s.offers_primary)
    OR (l.code = 'O_LEVEL' AND s.offers_o_level)
    OR (l.code = 'A_LEVEL' AND s.offers_a_level)
    OR (l.code = 'TVET' AND s.offers_tvet);
ALTER TABLE school DROP COLUMN offers_nursery;
ALTER TABLE school DROP COLUMN offers_primary;
ALTER TABLE school DROP COLUMN offers_o_level;
ALTER TABLE school DROP COLUMN offers_a_level;
ALTER TABLE school DROP COLUMN offers_tvet;
