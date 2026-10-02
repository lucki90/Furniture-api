package pl.lucki.furniture_api.infrastructure.persistence.converter;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.domain.project.ExtraCostKind;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectExtraCostItem;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("ProjectExtraCostItemsConverter — pozycje ceny poza szafkami w JSON")
class ProjectExtraCostItemsConverterTest {

    private final ProjectExtraCostItemsConverter converter = new ProjectExtraCostItemsConverter();

    @Test
    @DisplayName("zapis i odczyt zachowują rodzaj, ścianę i koszty kategorii")
    void roundTrip() {
        List<ProjectExtraCostItem> items = List.of(
                new ProjectExtraCostItem(ExtraCostKind.COUNTERTOP, WallTypeEnum.MAIN,
                        new BigDecimal("300.00"), new BigDecimal("20.00"), new BigDecimal("40.00")),
                new ProjectExtraCostItem(ExtraCostKind.CORNER_COUNTERTOP_JOINT, null,
                        BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("150.00")));

        String json = converter.convertToDatabaseColumn(items);

        assertThat(converter.convertToEntityAttribute(json)).isEqualTo(items);
    }

    @Test
    @DisplayName("pusta lista to NULL, a NULL (projekt sprzed pola) i nieczytelny JSON to pusta lista")
    void emptyLegacyAndUnreadable() {
        assertThat(converter.convertToDatabaseColumn(List.of())).isNull();
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isEmpty();
        assertThat(converter.convertToEntityAttribute("  ")).isEmpty();
        assertThat(converter.convertToEntityAttribute("{not json")).isEmpty();
    }
}
