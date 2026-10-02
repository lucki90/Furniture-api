package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.domain.project.ExtraCostKind;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCostBreakdown;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectExtraCostItem;

/**
 * Cena projektu w kategoriach na danych kontraktowych {@code calculate-all}: suma kategorii musi równać się
 * {@code totalProjectCost}, czyli temu, co użytkownik widzi w zakładce kosztów.
 */
@DisplayName("ProjectCostBreakdown — zgodność z kalkulacją projektu")
class ProjectCostBreakdownContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();
    private static final String DIR = "contracts/kitchen/project-calculate-all/";

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private MultiWallCalculateResponse calculate(String requestFixture) throws IOException {
        MultiWallCalculateRequest request = objectMapper.readValue(
                SUPPORT.readFixture(DIR + requestFixture), MultiWallCalculateRequest.class);
        return SUPPORT.projectService().calculateMultiWall(request);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "request_l_shape_basic.json",
            "request_single_wall_mixed_base_upper_agd.json",
            "request_l_shape_with_corner_cabinets.json",
            "request_island_two_sided_appliances_warnings.json",
            "request_l_shape_corner_warnings.json",
            "request_u_shape_right_corner.json"})
    @DisplayName("suma kategorii = totalProjectCost")
    void categoriesSumToProjectTotal(String requestFixture) throws IOException {
        MultiWallCalculateResponse response = calculate(requestFixture);

        ProjectCostBreakdown breakdown = ProjectCostBreakdown.from(response);

        assertThat(breakdown.total()).isEqualByComparingTo(response.getTotalProjectCost());
    }

    @Test
    @DisplayName("narożnik L z połączonymi blatami: blaty, cokoły i łączenie blatów to pozycje poza szafkami")
    void lShapeHasWallExtrasAndCornerJoint() throws IOException {
        ProjectCostBreakdown breakdown = ProjectCostBreakdown.from(calculate("request_l_shape_with_corner_cabinets.json"));

        assertThat(breakdown.extraItems())
                .extracting(ProjectExtraCostItem::kind)
                .contains(ExtraCostKind.COUNTERTOP, ExtraCostKind.PLINTH, ExtraCostKind.CORNER_COUNTERTOP_JOINT);
        assertThat(breakdown.extraItems()).allSatisfy(item -> assertThat(item.total()).isPositive());
    }
}
