#!/usr/bin/env bash
#
# Wipes the development database and lets Flyway rebuild it (schema + demo seed) on the next
# backend start. Only for local development; it refuses any database not named cimis*.
#
#   ./db/reset-dev.sh
#   pnpm dev:backend
set -euo pipefail

DB="${DB:-cimis}"
if [[ "${DB}" != "cimis"* ]]; then
    echo "Refusing to reset a database not named cimis*: ${DB}" >&2
    exit 1
fi

echo "Dropping and recreating schema 'public' in database '${DB}'..."
psql -d "${DB}" -v ON_ERROR_STOP=1 <<'SQL'
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO cimis;
ALTER SCHEMA public OWNER TO cimis;
SQL

echo "Done. Start the backend to reapply migrations."
