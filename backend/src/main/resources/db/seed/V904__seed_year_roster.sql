-- Demo academic-year status and staff roster (dev and test only).
-- V7 runs before the demo seed on a clean database, so the demo year starts PLANNED with an
-- empty roster; this makes 2026/2027 current and puts the demo staff on it. Idempotent: on a
-- database where V7 already backfilled both, it changes nothing. No figure in V900 moves.

UPDATE academic_year SET status = 'CLOSED'
WHERE status = 'CURRENT' AND id <> '50000000-0000-0000-0000-000000000001';

UPDATE academic_year SET status = 'CURRENT' WHERE id = '50000000-0000-0000-0000-000000000001';

INSERT INTO school_staff_year (id, school_id, user_id, academic_year_id)
SELECT gen_random_uuid(), u.school_id, u.id, '50000000-0000-0000-0000-000000000001'
FROM app_user u
WHERE u.school_id IS NOT NULL
  AND u.position IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM school_staff_year r
                  WHERE r.user_id = u.id
                    AND r.academic_year_id = '50000000-0000-0000-0000-000000000001'
                    AND r.state = 'ACTIVE');
