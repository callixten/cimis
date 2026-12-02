-- CIMIS - one-time database bootstrap.
--
-- Run once, as a local superuser, BEFORE starting the backend:
--     psql -d postgres -v pw="'<password>'" -f db/setup.sql
--
-- Everything inside the databases is owned by Flyway migrations under
-- backend/src/main/resources/db/migration. This file only creates the role and the databases.
-- The password must match SPRING_DATASOURCE_PASSWORD in backend/.env.

CREATE ROLE cimis LOGIN PASSWORD :pw;

CREATE DATABASE cimis OWNER cimis ENCODING 'UTF8';
-- Integration tests rebuild this one before every test (flyway clean + migrate).
CREATE DATABASE cimis_test OWNER cimis ENCODING 'UTF8';

-- Store instants in UTC regardless of the server's locale. Teaching dates are `date` columns.
ALTER DATABASE cimis SET TimeZone = 'UTC';
ALTER DATABASE cimis_test SET TimeZone = 'UTC';
