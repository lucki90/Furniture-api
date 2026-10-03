package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

@DisplayName("POST /kitchen/project/calculate-all contract")
class KitchenProjectCalculateAllContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();

    @ParameterizedTest(name = "{0}")
    @MethodSource("projectContracts")
    void shouldMatchCalculateAllContract(String caseName, String requestFixture, String responseFixture)
            throws Exception {
        String actualResponse = SUPPORT.mockMvc()
                .perform(post("/kitchen/project/calculate-all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SUPPORT.readFixture(requestFixture)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        SUPPORT.assertResponseMatchesFixture(responseFixture, actualResponse);
    }

    @ParameterizedTest
    @EnumSource(OvenLowerSectionTypeEnum.class)
    @DisplayName("BASE_OVEN keeps its countertop and has two top strips in the project BOM")
    void shouldKeepOvenCountertopAndReplaceFullTopWreathInBom(OvenLowerSectionTypeEnum lowerSection)
            throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = mapper.readTree(SUPPORT.readFixture(
                "contracts/kitchen/project-calculate-all/request_single_wall_mixed_base_upper_agd.json"));
        ((ObjectNode) cabinetById(request.path("walls").get(0), "main-oven"))
                .put("ovenLowerSectionType", lowerSection.name());

        String actualResponse = SUPPORT.mockMvc()
                .perform(post("/kitchen/project/calculate-all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        JsonNode wall = mapper.readTree(actualResponse).path("walls").get(0);
        JsonNode baselineWall = mapper.readTree(SUPPORT.readFixture(
                "contracts/kitchen/project-calculate-all/response_single_wall_mixed_base_upper_agd.json"))
                .path("walls").get(0);
        JsonNode oven = cabinetById(wall, "main-oven");
        JsonNode countertop = wall.path("countertop");

        assertThat(countertop.path("enabled").asBoolean()).isTrue();
        assertThat(countertop.path("segmentCount").asInt()).isEqualTo(1);
        JsonNode segment = countertop.path("segments").get(0);
        assertThat(segment.path("positionX").asInt()).isLessThanOrEqualTo(oven.path("positionX").asInt());
        assertThat(segment.path("positionX").asInt() + segment.path("lengthMm").asInt())
                .isGreaterThanOrEqualTo(oven.path("positionX").asInt() + oven.path("width").asInt());
        assertThat(countertop).isEqualTo(baselineWall.path("countertop"));

        assertThat(oven.path("boards"))
                .filteredOn(board -> "TOP_WREATH_NAME".equals(board.path("boardName").asText()))
                .singleElement()
                .satisfies(board -> {
                    assertThat(board.path("quantity").asInt()).isEqualTo(2);
                    assertThat(board.path("sideX").asInt()).isEqualTo(100);
                    assertThat(board.path("sideY").asInt()).isEqualTo(564);
                });
        // Full top and bottom wreaths share WREATH_NAME and would merge into quantity 2.
        assertThat(oven.path("boards"))
                .filteredOn(board -> "WREATH_NAME".equals(board.path("boardName").asText()))
                .singleElement()
                .satisfies(board -> assertThat(board.path("quantity").asInt()).isEqualTo(1));

        for (JsonNode cabinet : wall.path("cabinets")) {
            String cabinetId = cabinet.path("cabinetId").asText();
            if (!"main-oven".equals(cabinetId)) {
                assertThat(cabinet).as("unchanged cabinet %s", cabinetId)
                        .isEqualTo(cabinetById(baselineWall, cabinetId));
            }
        }
    }

    private static JsonNode cabinetById(JsonNode wall, String cabinetId) {
        return StreamSupport.stream(wall.path("cabinets").spliterator(), false)
                .filter(cabinet -> cabinetId.equals(cabinet.path("cabinetId").asText()))
                .findFirst()
                .orElseThrow();
    }

    @Test
    @DisplayName("l_shape_cross_wall_overlap — kolizja szafek w narożniku zwraca błąd domenowy")
    void shouldRejectCrossWallOverlap() throws Exception {
        String actualResponse = SUPPORT.mockMvc()
                .perform(post("/kitchen/project/calculate-all")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SUPPORT.readFixture(
                                "contracts/kitchen/project-calculate-all/request_l_shape_cross_wall_overlap.json")))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        SUPPORT.assertErrorResponseMatchesFixture(
                "contracts/kitchen/project-calculate-all/response_l_shape_cross_wall_overlap.json", actualResponse);
    }

    private static Stream<Arguments> projectContracts() {
        return Stream.of(
                Arguments.of(
                        "l_shape_basic",
                        "contracts/kitchen/project-calculate-all/request_l_shape_basic.json",
                        "contracts/kitchen/project-calculate-all/response_l_shape_basic.json"),
                Arguments.of(
                        "single_wall_mixed_base_upper_agd",
                        "contracts/kitchen/project-calculate-all/request_single_wall_mixed_base_upper_agd.json",
                        "contracts/kitchen/project-calculate-all/response_single_wall_mixed_base_upper_agd.json"),
                Arguments.of(
                        "l_shape_with_corner_cabinets",
                        "contracts/kitchen/project-calculate-all/request_l_shape_with_corner_cabinets.json",
                        "contracts/kitchen/project-calculate-all/response_l_shape_with_corner_cabinets.json"),
                Arguments.of(
                        "island_two_sided_appliances_warnings",
                        "contracts/kitchen/project-calculate-all/request_island_two_sided_appliances_warnings.json",
                        "contracts/kitchen/project-calculate-all/response_island_two_sided_appliances_warnings.json"),
                Arguments.of(
                        "l_shape_corner_warnings",
                        "contracts/kitchen/project-calculate-all/request_l_shape_corner_warnings.json",
                        "contracts/kitchen/project-calculate-all/response_l_shape_corner_warnings.json"),
                Arguments.of(
                        "u_shape_right_corner",
                        "contracts/kitchen/project-calculate-all/request_u_shape_right_corner.json",
                        "contracts/kitchen/project-calculate-all/response_u_shape_right_corner.json"),
                Arguments.of(
                        "single_wall_with_tall_oven",
                        "contracts/kitchen/project-calculate-all/request_single_wall_with_tall_oven.json",
                        "contracts/kitchen/project-calculate-all/response_single_wall_with_tall_oven.json"));
    }
}
