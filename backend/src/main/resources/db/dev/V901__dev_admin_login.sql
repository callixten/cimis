-- Local development only: a System Administrator login of admin / admin for manual testing.
--
-- Loaded by the dev profile alone (db/dev is on no other Flyway path), so the test suite's
-- account counts and production never see it. The password is deliberately weak and is not
-- forced to change; never add this location to another profile.
INSERT INTO app_user (id, username, password_hash, full_name, role, district_id, sector_id, school_id,
                      must_change_password)
VALUES ('40000000-0000-0000-0000-0000000000ad', 'admin',
        '$2a$12$pZ9F8w1S93awkUj53IQBXOxfrbxv7yHcwNHXsdaBiZ8i0xwFFx9qG',
        'Default Administrator', 'SYSTEM_ADMIN', NULL, NULL, NULL, false)
ON CONFLICT DO NOTHING;
