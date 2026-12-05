-- Demo catalogue of pathways and combinations (dev and test only).
-- Adds no syllabi and no classes, so none of the figures in V900's header table move.

-- Levels come from V6 (education_level): A-Level b0..04, TVET b0..05.
INSERT INTO pathway (id, code, name, level_id, sort_order) VALUES
    ('a1000000-0000-0000-0000-000000000001', 'GEN', 'General Education', 'b0000000-0000-0000-0000-000000000004', 1),
    ('a1000000-0000-0000-0000-000000000002', 'TTC', 'Teacher Training',  'b0000000-0000-0000-0000-000000000004', 2),
    ('a1000000-0000-0000-0000-000000000003', 'TVET', 'Technical and Vocational', 'b0000000-0000-0000-0000-000000000005', 3);

INSERT INTO combination (id, pathway_id, code, name) VALUES
    ('a2000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'MPC',
        'Mathematics, Physics, Computer Science'),
    ('a2000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000001', 'PCB',
        'Physics, Chemistry, Biology'),
    ('a2000000-0000-0000-0000-000000000003', 'a1000000-0000-0000-0000-000000000001', 'MEG',
        'Mathematics, Economics, Geography'),
    ('a2000000-0000-0000-0000-000000000004', 'a1000000-0000-0000-0000-000000000001', 'HEG',
        'History, Economics, Geography'),
    ('a2000000-0000-0000-0000-000000000005', 'a1000000-0000-0000-0000-000000000001', 'MCB',
        'Mathematics, Chemistry, Biology'),
    ('a2000000-0000-0000-0000-000000000006', 'a1000000-0000-0000-0000-000000000002', 'SSE',
        'Social Studies Education'),
    ('a2000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000003', 'SOD',
        'Software Development');
