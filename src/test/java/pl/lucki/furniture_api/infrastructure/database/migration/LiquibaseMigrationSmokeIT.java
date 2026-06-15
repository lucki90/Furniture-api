package pl.lucki.furniture_api.infrastructure.database.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LiquibaseMigrationSmokeIT extends AbstractLiquibaseMigrationIT {

    private static MigrationDatabaseTarget databaseTarget;

    @BeforeAll
    static void migrate() throws Exception {
        databaseTarget = startDatabase("liquibase_smoke");
        applyLiquibase(databaseTarget);
    }

    @AfterAll
    static void cleanup() {
        closeQuietly(databaseTarget);
    }

    @Test
    void shouldApplyFullLiquibaseChangelogOnCleanDatabase() throws Exception {
        try (Connection connection = openConnection(databaseTarget)) {
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM databasechangelog"))
                    .isGreaterThan(0L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '40' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM component_variant"))
                    .isGreaterThan(0L);
        }
    }

    private long queryForLong(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getLong(1);
        }
    }
}
