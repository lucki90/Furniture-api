package pl.lucki.furniture_api.kitchen.api.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;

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
                        "contracts/kitchen/project-calculate-all/response_u_shape_right_corner.json"));
    }
}
