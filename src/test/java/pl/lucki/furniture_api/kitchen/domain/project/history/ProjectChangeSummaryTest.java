package pl.lucki.furniture_api.kitchen.domain.project.history;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.BASE_ONE_DOOR;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.BASE_WITH_DRAWERS;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.UPPER_ONE_DOOR;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;

/**
 * Podsumowanie zapisu projektu z dwóch wersji (przypadek H2 planu Fazy 19) i zmienione pola wyceny.
 */
@DisplayName("ProjectChangeSummary")
class ProjectChangeSummaryTest {

    private static ProjectSnapshot snapshot(KitchenProjectEntity project) {
        return ProjectSnapshotMapper.toSnapshot(project);
    }

    @Test
    @DisplayName("H2: +1 szafka z szufladami i zmiana klienta — liczby, typy, cena i pola")
    void addedCabinetAndClientChange() {
        ProjectSnapshot before = snapshot(ProjectHistoryFixtures.project(1, "Kowalski",
                BASE_ONE_DOOR, BASE_ONE_DOOR, UPPER_ONE_DOOR));
        ProjectSnapshot after = snapshot(ProjectHistoryFixtures.project(2, "Nowak",
                BASE_ONE_DOOR, BASE_ONE_DOOR, UPPER_ONE_DOOR, BASE_WITH_DRAWERS));

        ProjectEventSummary summary = ProjectChangeSummary.between(before, after);

        assertThat(summary.cabinetsBefore()).isEqualTo(3);
        assertThat(summary.cabinetsAfter()).isEqualTo(4);
        assertThat(summary.addedByType()).isEqualTo(Map.of("BASE_WITH_DRAWERS", 1));
        assertThat(summary.removedByType()).isNull();
        assertThat(summary.totalCostBefore()).isEqualByComparingTo("300");
        assertThat(summary.totalCostAfter()).isEqualByComparingTo("400");
        assertThat(summary.changedFields()).containsExactly("clientName");
    }

    @Test
    @DisplayName("ta sama liczba szafek, inna szerokość — zmiana „szafki”; usunięta szafka liczona według typu")
    void changedAndRemovedCabinets() {
        KitchenProjectEntity before = ProjectHistoryFixtures.project(1, null, BASE_ONE_DOOR, UPPER_ONE_DOOR);
        KitchenProjectEntity resized = ProjectHistoryFixtures.project(2, null, BASE_ONE_DOOR, UPPER_ONE_DOOR);
        resized.getWalls().iterator().next().getCabinetPlacements().iterator().next().setWidthMm(800);
        KitchenProjectEntity removed = ProjectHistoryFixtures.project(3, null, BASE_ONE_DOOR);

        ProjectEventSummary resizeSummary = ProjectChangeSummary.between(snapshot(before), snapshot(resized));
        ProjectEventSummary removeSummary = ProjectChangeSummary.between(snapshot(resized), snapshot(removed));

        assertThat(resizeSummary.changedFields()).containsExactly("cabinets");
        assertThat(removeSummary.removedByType()).isEqualTo(Map.of("UPPER_ONE_DOOR", 1));
        assertThat(removeSummary.changedFields()).isEmpty();
    }

    @Test
    @DisplayName("zapis bez zmian treści — brak zmienionych pól; sam koszt szafek nie jest zmianą treści")
    void unchangedContent() {
        KitchenProjectEntity before = ProjectHistoryFixtures.project(1, "Kowalski", BASE_ONE_DOOR);
        KitchenProjectEntity repriced = ProjectHistoryFixtures.project(2, "Kowalski", BASE_ONE_DOOR);
        repriced.getWalls().iterator().next().getCabinetPlacements().iterator().next()
                .setTotalCost(BigDecimal.valueOf(120));

        assertThat(ProjectChangeSummary.between(snapshot(before), snapshot(repriced)).changedFields()).isEmpty();
    }

    @Test
    @DisplayName("utworzenie — stan po utworzeniu")
    void created() {
        ProjectEventSummary summary = ProjectChangeSummary.created(
                snapshot(ProjectHistoryFixtures.project(1, null, BASE_ONE_DOOR, BASE_WITH_DRAWERS)));

        assertThat(summary.wallsAfter()).isEqualTo(1);
        assertThat(summary.cabinetsAfter()).isEqualTo(2);
        assertThat(summary.totalCostAfter()).isEqualByComparingTo("200");
        assertThat(summary.cabinetsBefore()).isNull();
    }

    @Test
    @DisplayName("H4: pola wyceny — kwoty bez względu na skalę, puste notatki jak brak")
    void pricingFields() {
        assertThat(ProjectChangeSummary.changedPricingFields(
                new BigDecimal("5.0"), new BigDecimal("5.00"), null, null, "", null)).isEmpty();
        assertThat(ProjectChangeSummary.changedPricingFields(
                BigDecimal.ZERO, new BigDecimal("10"), null, new BigDecimal("9000"), null, "Montaż w cenie"))
                .containsExactly("discountPct", "manualPriceOverride", "offerNotes");
    }
}
