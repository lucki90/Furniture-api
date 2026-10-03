package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

class FridgeCascadeValidationContractTest {
    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @ParameterizedTest
    @ValueSource(ints = {1200, 1178})
    void shouldRejectUpperSectionsLeavingAnUpperFridgeFrontBelow100Mm(int upperSectionsHeight) throws Exception {
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(fridgeRequest(upperSectionsHeight, false))))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({"1177,false,98,711", "1177,true,100,713", "1000,false,275,711", "0,false,1275,711"})
    void shouldKeepValidFridgeFrontGeometryInBom(int upperSectionsHeight, boolean varnished,
            int upperBoardHeight, int lowerBoardHeight) throws Exception {
        JsonNode response = calculate(fridgeRequest(upperSectionsHeight, varnished));
        assertThat(response.path("boards"))
                .filteredOn(board -> "FRONT_NAME".equals(board.path("boardName").asText()))
                .extracting(board -> board.path("sideX").asInt())
                .containsExactlyInAnyOrder(upperBoardHeight, lowerBoardHeight);
    }

    @Test
    void shouldKeepOneDoorFridgeWithUpperSectionsValid() throws Exception {
        ObjectNode request = fridgeRequest(1200, false);
        request.put("fridgeSectionType", "ONE_DOOR").put("lowerFrontHeightMm", 0);
        assertThat(calculate(request).path("boards"))
                .filteredOn(board -> "FRONT_NAME".equals(board.path("boardName").asText()))
                .singleElement();
    }

    @ParameterizedTest
    @CsvSource({"300,400", "400,400", "250,300", "400,560"})
    void shouldCalculateCascadeWithShallowerOrEqualLowerSegment(int lowerDepth, int upperDepth) throws Exception {
        JsonNode response = calculate(cascadeRequest(lowerDepth, upperDepth));
        assertThat(response.path("boards")).isNotEmpty();
    }

    @ParameterizedTest
    @CsvSource({"400,300", "350,320"})
    void shouldRejectCascadeWithDeeperLowerSegment(int lowerDepth, int upperDepth) throws Exception {
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(cascadeRequest(lowerDepth, upperDepth))))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"missingUpper", "duplicateIndex", "lowerTooDeep"})
    void shouldRejectCascadeWithoutTwoValidSegmentRoles(String defect) throws Exception {
        ObjectNode request = cascadeRequest(300, 500);
        var segments = (com.fasterxml.jackson.databind.node.ArrayNode) request.path("cascadeSegments");
        if ("missingUpper".equals(defect)) {
            segments.remove(1);
        } else if ("duplicateIndex".equals(defect)) {
            ((ObjectNode) segments.get(1)).put("orderIndex", 0);
        } else {
            ((ObjectNode) segments.get(0)).put("depth", 401);
        }
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

    @Test
    void shouldIgnoreDisabledSinkApronHeight() throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/base-sink/request_base_sink_two_doors_apron_standard.json"));
        request.put("sinkApronEnabled", false).put("sinkApronHeightMm", 10);
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(request))).andExpect(status().isOk());
    }

    private static ObjectNode fridgeRequest(int upperSectionsHeight, boolean varnished) throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/base-fridge/request_base_fridge_with_upper_open_section.json"));
        request.put("height", 2000).put("varnishedFront", varnished);
        ((ObjectNode) request.path("materialRequest")).put("frontMaterial", varnished ? "MDF" : "CHIPBOARD");
        var sections = request.putArray("segments");
        if (upperSectionsHeight > 0) {
            for (int height : new int[]{upperSectionsHeight / 2, upperSectionsHeight - upperSectionsHeight / 2}) {
                sections.addObject().put("segmentType", "OPEN_SHELF").put("height", height)
                        .put("frontType", "OPEN").put("shelfQuantity", 0);
            }
        }
        return request;
    }

    private static ObjectNode cascadeRequest(int lowerDepth, int upperDepth) throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/upper-cascade/request_upper_cascade_segmented_standard.json"));
        request.put("depth", upperDepth);
        ((ObjectNode) request.path("cascadeSegments").get(0)).put("depth", lowerDepth);
        ((ObjectNode) request.path("cascadeSegments").get(1)).put("depth", upperDepth);
        return request;
    }

    private static JsonNode calculate(ObjectNode request) throws Exception {
        String response = SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(request))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return MAPPER.readTree(response);
    }
}
