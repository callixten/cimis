package rw.cimis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the empty {@code cimis_test} database on first use, so a fresh machine needs no manual
 * psql step. It signs in with the app's own login from .env (or the environment), through the
 * always-present {@code postgres} maintenance database. Flyway then builds the schema in it.
 *
 * <p>If the login may not create databases, the tests fail with that message and the database
 * has to be created once by an administrator, as application-test.properties describes.
 */
final class TestDatabase {

    static final String NAME = "cimis_test";

    private TestDatabase() {
    }

    static void createIfMissing() {
        String user = setting("SPRING_DATASOURCE_USERNAME", "cimis");
        String password = setting("SPRING_DATASOURCE_PASSWORD", "");
        String url = "jdbc:postgresql://localhost:5432/postgres";
        try (Connection c = DriverManager.getConnection(url, user, password)) {
            try (PreparedStatement q = c.prepareStatement("SELECT 1 FROM pg_database WHERE datname = ?")) {
                q.setString(1, NAME);
                try (ResultSet rs = q.executeQuery()) {
                    if (rs.next()) {
                        return;
                    }
                }
            }
            try (Statement s = c.createStatement()) {
                // NAME is a constant, never user input.
                s.execute("CREATE DATABASE " + NAME);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create the " + NAME + " database as '" + user
                    + "'. Create it once by hand: psql -U postgres -c \"CREATE DATABASE " + NAME + ";\"", e);
        }
    }

    /** An environment variable wins over .env, which CimisApplication.loadDotenv put in system properties. */
    private static String setting(String key, String fallback) {
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return System.getProperty(key, fallback);
    }
}
