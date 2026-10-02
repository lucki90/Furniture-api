package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;

class BaseOvenValidationContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @ParameterizedTest
    @CsvSource({"STANDARD,710,25,50", "STANDARD,704,16,44", "STANDARD,704,18,44",
            "STANDARD,704,25,44", "COMPACT,600,25,85", "COMPACT,650,18,135"})
    void shouldCalculateBomAtValidOvenBoundaries(String ovenType, int height, int requestedThickness,
            int expectedBackHeight) throws Exception {
        String response = SUPPORT.mockMvc()
                .perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                        .content(request(ovenType, height, requestedThickness)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode boards = MAPPER.readTree(response).path("boards");
        assertThat(boards).filteredOn(board -> "HDF_NAME".equals(board.path("boardName").asText()))
                .singleElement().satisfies(board -> {
                    assertThat(board.path("quantity").asInt()).isEqualTo(1);
                    assertThat(board.path("sideX").asInt()).isEqualTo(expectedBackHeight);
                });
        assertThat(boards).filteredOn(board -> "TOP_WREATH_NAME".equals(board.path("boardName").asText()))
                .singleElement().satisfies(board -> {
                    assertThat(board.path("quantity").asInt()).isEqualTo(2);
                    assertThat(board.path("sideX").asInt()).isEqualTo(100);
                    assertThat(board.path("boardThickness").asInt()).isEqualTo(18);
                });
        assertThat(boards).filteredOn(board -> "WREATH_NAME".equals(board.path("boardName").asText()))
                .singleElement().satisfies(board -> assertThat(board.path("quantity").asInt()).isEqualTo(1));
    }

    @ParameterizedTest
    @CsvSource({"699,0", "699,16", "699,18", "699,25", "700,0", "700,16", "700,18", "700,25",
            "703,0", "703,16", "703,18", "703,25"})
    void shouldRejectStandardOvenBelow704MmRegardlessOfRequestedThickness(int height, int requestedThickness)
            throws Exception {
        SUPPORT.mockMvc()
                .perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                        .content(request("STANDARD", height, requestedThickness)))
                .andExpect(status().isBadRequest());
    }

    private static String request(String ovenType, int height, int requestedThickness) throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/base-oven/request_base_oven_standard_hinged_door.json"));
        request.put("height", height).put("ovenHeightType", ovenType);
        ((ObjectNode) request.path("materialRequest")).put("boxBoardThickness", requestedThickness);
        return MAPPER.writeValueAsString(request);
    }
}
