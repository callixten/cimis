-- V4 backfills app_user.position, but on a fresh database the demo users (V900) arrive after it.
-- Give them the same position their role implies. Dev and test only.
UPDATE app_user SET position = role WHERE position IS NULL AND role IN ('HEAD_TEACHER', 'TEACHER');
