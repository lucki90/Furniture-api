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

class DrawerCooktopContractTest {
    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void customAndEqualLayoutsShouldProduceTheSameFinishedFronts(boolean varnished) throws Exception {
        ObjectNode request = drawers(varnished, 236, 236, 236);
        JsonNode custom = calculate(request);
        request.put("drawerLayoutType", "EQUAL");
        ((ObjectNode) request.path("drawerRequest")).remove("drawerFrontDetails");
        JsonNode equal = calculate(request);
        assertThat(front(custom)).isEqualTo(front(equal));
        assertThat(front(custom).path("sideX").asInt()).isEqualTo(varnished ? 236 : 234);
        assertThat(front(custom).path("quantity").asInt()).isEqualTo(3);
    }

    @ParameterizedTest
    @CsvSource({"600,600,600", "200,200,200", "235,236,236", "237,236,236"})
    void shouldRejectCustomHeightsThatDoNotFillTheCabinet(int a, int b, int c) throws Exception {
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(drawers(false, a, b, c))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldKeepCustomInsetUnsupported() throws Exception {
        ObjectNode request = drawers(false, 236, 236, 236);
        request.put("frontMountingType", "INSET");
        SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(request))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @CsvSource({"GAS,DRAWERS", "INDUCTION,DRAWERS", "GAS,TWO_DOORS", "INDUCTION,ONE_DOOR"})
    void floorWreathShouldChangeStructureAndPreserveVentilation(String cooktopType, String frontType) throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/base-cooktop/request_base_cooktop_gas_drawers_standard.json"));
        request.put("width", 600).put("cooktopType", cooktopType).put("cooktopFrontType", frontType)
                .put("bottomWreathOnFloor", false);
        JsonNode regular = calculate(request);
        request.put("bottomWreathOnFloor", true);
        JsonNode floor = calculate(request);
        assertThat(board(regular, "SIDE_NAME").path("sideX").asInt()).isEqualTo(718);
        assertThat(board(floor, "SIDE_NAME").path("sideX").asInt()).isEqualTo(700);
        assertThat(board(floor, "SIDE_NAME").path("veneerY").asInt()).isEqualTo(1);
        assertThat(board(regular, "WREATH_NAME").path("sideY").asInt()).isEqualTo(564);
        assertThat(board(floor, "WREATH_NAME").path("sideY").asInt()).isEqualTo(598);
        assertThat(board(floor, "WREATH_NAME").path("veneerX").asInt()).isEqualTo(2);
        assertThat(board(floor, "DRAWERS".equals(frontType) ? "FRONT_DRAWER_NAME" : "FRONT_NAME"))
                .isEqualTo(board(regular, "DRAWERS".equals(frontType) ? "FRONT_DRAWER_NAME" : "FRONT_NAME"));
        assertThat(board(floor, "TOP_WREATH_NAME")).isEqualTo(board(regular, "TOP_WREATH_NAME"));
        assertThat(board(floor, "HDF_NAME")).isEqualTo(board(regular, "HDF_NAME"));
        if ("GAS".equals(cooktopType)) {
            assertThat(board(floor, "HDF_NAME").isMissingNode()).isTrue();
        } else {
            assertThat(board(floor, "HDF_NAME").path("sideX").asInt()).isEqualTo(616);
        }
    }

    private static JsonNode front(JsonNode response) { return board(response, "FRONT_DRAWER_NAME"); }

    private static JsonNode board(JsonNode response, String name) {
        for (JsonNode board : response.path("boards")) {
            if (name.equals(board.path("boardName").asText())) return board;
        }
        return com.fasterxml.jackson.databind.node.MissingNode.getInstance();
    }

    private static ObjectNode drawers(boolean varnished, int... heights) throws Exception {
        ObjectNode request = (ObjectNode) MAPPER.readTree(SUPPORT.readFixture(
                "contracts/kitchen/add/base-drawers/request_base_with_drawers_five_custom_varnished_antaro.json"));
        request.put("width", 600).put("height", 720).put("varnishedFront", varnished);
        ((ObjectNode) request.path("materialRequest")).put("frontMaterial", varnished ? "MDF" : "CHIPBOARD");
        ObjectNode drawer = (ObjectNode) request.path("drawerRequest");
        drawer.put("drawerQuantity", heights.length);
        var details = drawer.putArray("drawerFrontDetails");
        for (int height : heights) details.addObject().put("height", height);
        return request;
    }

    private static JsonNode calculate(ObjectNode request) throws Exception {
        return MAPPER.readTree(SUPPORT.mockMvc().perform(post("/kitchen/add").contentType(MediaType.APPLICATION_JSON)
                .content(MAPPER.writeValueAsString(request))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
