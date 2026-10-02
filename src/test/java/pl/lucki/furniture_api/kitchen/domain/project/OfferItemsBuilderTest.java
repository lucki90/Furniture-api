package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.document.pdf.OfferCabinetItem;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

@DisplayName("OfferItemsBuilder — wiersze oferty poza szafkami")
class OfferItemsBuilderTest {

    @Test
    @DisplayName("każdy rodzaj dodatku ma polską nazwę z nazwą ściany, a łączenie blatów bez ściany")
    void extraNamesForEveryKind() {
        List<ProjectExtraCostItem> extras = new ArrayList<>(List.of(
                extra(ExtraCostKind.COUNTERTOP, WallTypeEnum.MAIN),
                extra(ExtraCostKind.PLINTH, WallTypeEnum.LEFT),
                extra(ExtraCostKind.FILLER_PANELS, WallTypeEnum.RIGHT),
                extra(ExtraCostKind.ENCLOSURES, WallTypeEnum.CORNER_LEFT),
                extra(ExtraCostKind.UPPER_FILLER, WallTypeEnum.ISLAND),
                extra(ExtraCostKind.CORNER_COUNTERTOP_JOINT, null)));
        KitchenProjectEntity project = KitchenProjectEntity.builder().extraCostItems(extras).build();
        PricingBreakdownResponse breakdown = PricingBreakdownResponse.builder()
                .boardsTotal(new BigDecimal("720.00"))
                .componentsTotal(BigDecimal.ZERO)
                .jobsTotal(BigDecimal.ZERO)
                .build();

        List<OfferCabinetItem> items = OfferItemsBuilder.build(project, breakdown);

        assertThat(items).extracting(OfferCabinetItem::displayName).containsExactly(
                "Blat — ściana główna",
                "Cokół — ściana lewa",
                "Blendy — ściana prawa",
                "Obudowy boczne — narożnik lewy",
                "Blenda górna — wyspa",
                "Łączenie blatów w narożniku");
        assertThat(items).allSatisfy(item -> {
            assertThat(item.zone()).isEqualTo(OfferItemsBuilder.EXTRAS_ZONE);
            assertThat(item.unit()).isEqualTo("kpl.");
            assertThat(item.unitPrice()).isEqualByComparingTo("120.00");
        });
    }

    private static ProjectExtraCostItem extra(ExtraCostKind kind, WallTypeEnum wallType) {
        return new ProjectExtraCostItem(kind, wallType, new BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
