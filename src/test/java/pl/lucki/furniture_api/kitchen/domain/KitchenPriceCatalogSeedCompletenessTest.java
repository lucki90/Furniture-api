package pl.lucki.furniture_api.kitchen.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Kitchen price catalog seed completeness")
class KitchenPriceCatalogSeedCompletenessTest {

    private static final Path CHANGELOG_DIR = Path.of("src", "main", "resources", "database", "changelog");

    @Test
    @DisplayName("should contain all required named kitchen price entries in Liquibase changelogs")
    void shouldContainAllRequiredNamedKitchenPriceEntries() throws IOException {
        String changelogText;
        try (var paths = Files.walk(CHANGELOG_DIR)) {
            changelogText = paths
                    .filter(Files::isRegularFile)
                    .map(this::readSafely)
                    .collect(Collectors.joining("\n"))
                    .toLowerCase(Locale.ROOT);
        }

        assertThat(KitchenPriceCatalogRequirements.requiredNamedEntries())
                .allSatisfy(entry -> assertThat(changelogText).contains(entry.toLowerCase(Locale.ROOT)));
    }

    private String readSafely(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read changelog file: " + path, exception);
        }
    }
}
