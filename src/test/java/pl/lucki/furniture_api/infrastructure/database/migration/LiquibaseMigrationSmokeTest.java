package pl.lucki.furniture_api.infrastructure.database.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

public class LiquibaseMigrationSmokeTest {

    @Test
    public void shouldApplyFullLiquibaseChangelogOnCleanDatabase() throws Exception {
        LiquibaseMigrationTestSupport.withMigratedDatabase("liquibase_smoke", connection -> {
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM databasechangelog"))
                    .isGreaterThan(0L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '40' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '41' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '45' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '47' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM databasechangelog WHERE id = '50' AND author = 'furniture'"))
                    .isEqualTo(1L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM information_schema.columns "
                            + "WHERE table_schema = 'public' AND table_name = 'user_settings' "
                            + "AND column_name = 'default_support_width_reduction_mm'"))
                    .isZero();
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM component_variant"))
                    .isGreaterThan(0L);
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM material_preset WHERE is_active = true"))
                    .isGreaterThanOrEqualTo(3L);
        });
    }

    private long queryForLong(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getLong(1);
        }
    }
}
