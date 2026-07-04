package pl.lucki.furniture_api.kitchen.api.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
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
                .getContentAsString();

        SUPPORT.assertResponseMatchesFixture(responseFixture, actualResponse);
    }

    private static Stream<Arguments> projectContracts() {
        return Stream.of(Arguments.of(
                "l_shape_basic",
                "contracts/kitchen/project-calculate-all/request_l_shape_basic.json",
                "contracts/kitchen/project-calculate-all/response_l_shape_basic.json"));
    }
}
