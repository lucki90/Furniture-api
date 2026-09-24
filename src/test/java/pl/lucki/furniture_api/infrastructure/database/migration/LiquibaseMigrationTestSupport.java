package pl.lucki.furniture_api.infrastructure.database.migration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.opentest4j.TestAbortedException;
import org.testcontainers.containers.PostgreSQLContainer;

final class LiquibaseMigrationTestSupport {

    private static final String CHANGELOG_PATH = "database/liquibase-changeLog.xml";
    private static final String DEFAULT_LOCAL_ADMIN_URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String DEFAULT_LOCAL_TARGET_URL = "jdbc:postgresql://localhost:5432/furnitio_db-migration";
    // Local-dev fallbacks for the db-migration-local profile only. No real secret: this targets a
    // throwaway, resettable migration database on the developer's own machine. Override per environment
    // via system properties (-Ddb.migration.local.username / -Ddb.migration.local.password) or env vars
    // (DB_MIGRATION_LOCAL_USERNAME / DB_MIGRATION_LOCAL_PASSWORD) so nothing sensitive lives in the build.
    private static final String DEFAULT_LOCAL_USERNAME = "postgres";
    private static final String DEFAULT_LOCAL_PASSWORD = "root";

    private LiquibaseMigrationTestSupport() {
    }

    static MigrationDatabaseTarget startDatabase(String containerDatabaseName) {
        if (Boolean.getBoolean("db.migration.local.enabled")) {
            return startLocalDatabase();
        }

        try {
            PostgreSQLContainer<?> container = new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName(containerDatabaseName)
                    .withUsername("test")
                    .withPassword("test");
            container.start();
            return new MigrationDatabaseTarget(container, container.getJdbcUrl(), container.getUsername(),
                    container.getPassword());
        } catch (RuntimeException ex) {
            throw new TestAbortedException("Docker/Testcontainers unavailable for db-migration profile", ex);
        }
    }

    static Connection openConnection(MigrationDatabaseTarget databaseTarget) throws SQLException {
        return DriverManager.getConnection(
                databaseTarget.jdbcUrl(),
                databaseTarget.username(),
                databaseTarget.password());
    }

    static void withMigratedDatabase(String databaseName, MigrationAssertion assertion) throws Exception {
        MigrationDatabaseTarget databaseTarget = null;
        try {
            databaseTarget = startDatabase(databaseName);
            applyLiquibase(databaseTarget);
            try (Connection connection = openConnection(databaseTarget)) {
                assertion.verify(connection);
            }
        } finally {
            closeQuietly(databaseTarget);
        }
    }

    static void applyLiquibase(MigrationDatabaseTarget databaseTarget)
            throws SQLException, LiquibaseException {
        try (Connection connection = openConnection(databaseTarget)) {
            applyLiquibase(connection);
        }
    }

    static void applyLiquibase(Connection connection) throws LiquibaseException {
        Database database = DatabaseFactory.getInstance()
                .findCorrectDatabaseImplementation(new JdbcConnection(connection));
        Liquibase liquibase = new Liquibase(
                CHANGELOG_PATH,
                new ClassLoaderResourceAccessor(LiquibaseMigrationTestSupport.class.getClassLoader()),
                database);
        liquibase.update(new Contexts(), new LabelExpression());
    }

    static void closeQuietly(MigrationDatabaseTarget databaseTarget) {
        if (databaseTarget == null) {
            return;
        }
        try {
            databaseTarget.close();
        } catch (Exception ignored) {
            // best-effort cleanup for local/container test DBs
        }
    }

    private static MigrationDatabaseTarget startLocalDatabase() {
        String adminUrl = resolveLocalSetting(
                "db.migration.local.admin.url", "DB_MIGRATION_LOCAL_ADMIN_URL", DEFAULT_LOCAL_ADMIN_URL);
        String targetUrl = resolveLocalSetting(
                "db.migration.local.url", "DB_MIGRATION_LOCAL_URL", DEFAULT_LOCAL_TARGET_URL);
        String username = resolveLocalSetting(
                "db.migration.local.username", "DB_MIGRATION_LOCAL_USERNAME", DEFAULT_LOCAL_USERNAME);
        String password = resolveLocalSetting(
                "db.migration.local.password", "DB_MIGRATION_LOCAL_PASSWORD", DEFAULT_LOCAL_PASSWORD);

        try {
            ensureDatabaseExists(adminUrl, targetUrl, username, password);
            resetPublicSchema(targetUrl, username, password);
            return new MigrationDatabaseTarget(null, targetUrl, username, password);
        } catch (SQLException ex) {
            throw new TestAbortedException("Local PostgreSQL unavailable for db-migration-local profile", ex);
        }
    }

    /**
     * Resolves a db-migration-local setting with priority: JVM system property, then environment variable, then a
     * documented local-dev fallback. Unresolved Maven placeholders (e.g. a literal {@code ${...}}) and blank values are
     * treated as "not provided" so the fallback still applies.
     */
    private static String resolveLocalSetting(String systemPropertyKey, String envKey, String fallback) {
        String fromSystemProperty = System.getProperty(systemPropertyKey);
        if (isUsable(fromSystemProperty)) {
            return fromSystemProperty;
        }
        String fromEnv = System.getenv(envKey);
        if (isUsable(fromEnv)) {
            return fromEnv;
        }
        return fallback;
    }

    private static boolean isUsable(String value) {
        return value != null && !value.isBlank() && !value.contains("${");
    }

    private static void ensureDatabaseExists(String adminUrl, String targetUrl, String username, String password)
            throws SQLException {
        String databaseName = extractDatabaseName(targetUrl);
        try (Connection adminConnection = DriverManager.getConnection(adminUrl, username, password);
                PreparedStatement query = adminConnection.prepareStatement(
                        "SELECT 1 FROM pg_database WHERE datname = ?")) {
            query.setString(1, databaseName);
            try (ResultSet resultSet = query.executeQuery()) {
                if (resultSet.next()) {
                    return;
                }
            }

            try (Statement statement = adminConnection.createStatement()) {
                statement.execute("CREATE DATABASE \"" + databaseName.replace("\"", "\"\"") + "\"");
            }
        }
    }

    private static void resetPublicSchema(String targetUrl, String username, String password) throws SQLException {
        try (Connection connection = DriverManager.getConnection(targetUrl, username, password);
                Statement statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA IF EXISTS public CASCADE");
            statement.execute("CREATE SCHEMA public");
            statement.execute("GRANT ALL ON SCHEMA public TO CURRENT_USER");
            statement.execute("GRANT ALL ON SCHEMA public TO public");
        }
    }

    private static String extractDatabaseName(String jdbcUrl) {
        int slashIndex = jdbcUrl.lastIndexOf('/');
        if (slashIndex < 0 || slashIndex == jdbcUrl.length() - 1) {
            throw new IllegalArgumentException("Cannot extract database name from JDBC URL: " + jdbcUrl);
        }

        String tail = jdbcUrl.substring(slashIndex + 1);
        int queryIndex = tail.indexOf('?');
        return queryIndex >= 0 ? tail.substring(0, queryIndex) : tail;
    }

    record MigrationDatabaseTarget(
            PostgreSQLContainer<?> container,
            String jdbcUrl,
            String username,
            String password) implements AutoCloseable {

        @Override
        public void close() {
            if (container != null) {
                container.stop();
            }
        }
    }

    @FunctionalInterface
    interface MigrationAssertion {
        void verify(Connection connection) throws Exception;
    }
}
