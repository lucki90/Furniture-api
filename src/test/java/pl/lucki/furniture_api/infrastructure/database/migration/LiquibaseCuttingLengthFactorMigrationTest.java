package pl.lucki.furniture_api.infrastructure.database.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

public class LiquibaseCuttingLengthFactorMigrationTest {

    private static final String FACTOR_QUERY =
            "SELECT value_decimal FROM sheet_config WHERE config_key = 'CUTTING_LENGTH_FACTOR'";

    @Test
    public void shouldUpgradeLegacyFactorAndPreserveCustomValue() throws Exception {
        LiquibaseMigrationTestSupport.withMigratedDatabase("liquibase_cutting_factor", connection -> {
            assertThat(queryForDecimal(connection, FACTOR_QUERY)).isEqualByComparingTo("1.0");

            simulateValueBeforeChangeset45(connection, "0.55");
            LiquibaseMigrationTestSupport.applyLiquibase(connection);
            assertThat(queryForDecimal(connection, FACTOR_QUERY)).isEqualByComparingTo("1.0");

            simulateValueBeforeChangeset45(connection, "0.75");
            LiquibaseMigrationTestSupport.applyLiquibase(connection);
            assertThat(queryForDecimal(connection, FACTOR_QUERY)).isEqualByComparingTo("0.75");
        });
    }

    private void simulateValueBeforeChangeset45(Connection connection, String value) throws Exception {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "DELETE FROM databasechangelog WHERE id = '45' AND author = 'furniture'");
            statement.executeUpdate(
                    "UPDATE sheet_config SET value_decimal = " + value
                            + " WHERE config_key = 'CUTTING_LENGTH_FACTOR'");
        }
    }

    private BigDecimal queryForDecimal(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getBigDecimal(1);
        }
    }
}
