package pl.lucki.furniture_api.kitchen.api.contract;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;

@DisplayName("POST /kitchen/add validation contract")
class KitchenAddCabinetValidationContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseOneDoorValidationContracts")
    void shouldMatchBaseOneDoorValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseDrawersValidationContracts")
    void shouldMatchBaseDrawersValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseTwoDoorValidationContracts")
    void shouldMatchBaseTwoDoorValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseOpenValidationContracts")
    void shouldMatchBaseOpenValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseSinkValidationContracts")
    void shouldMatchBaseSinkValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseDishwasherValidationContracts")
    void shouldMatchBaseDishwasherValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseOvenValidationContracts")
    void shouldMatchBaseOvenValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseFridgeValidationContracts")
    void shouldMatchBaseFridgeValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseCargoValidationContracts")
    void shouldMatchBaseCargoValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseCooktopValidationContracts")
    void shouldMatchBaseCooktopValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseDishwasherFreestandingValidationContracts")
    void shouldMatchBaseDishwasherFreestandingValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseOvenFreestandingValidationContracts")
    void shouldMatchBaseOvenFreestandingValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("baseFridgeFreestandingValidationContracts")
    void shouldMatchBaseFridgeFreestandingValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pantryPassageValidationContracts")
    void shouldMatchPantryPassageValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cornerCabinetValidationContracts")
    void shouldMatchCornerCabinetValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("tallCabinetValidationContracts")
    void shouldMatchTallCabinetValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperOneDoorValidationContracts")
    void shouldMatchUpperOneDoorValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperLiftUpValidationContracts")
    void shouldMatchUpperLiftUpValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperTwoDoorValidationContracts")
    void shouldMatchUpperTwoDoorValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperOpenShelfValidationContracts")
    void shouldMatchUpperOpenShelfValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperCascadeValidationContracts")
    void shouldMatchUpperCascadeValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperHoodValidationContracts")
    void shouldMatchUpperHoodValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("upperDrainerValidationContracts")
    void shouldMatchUpperDrainerValidationErrorContract(
            String caseName,
            String requestFixture,
            String responseFixture) throws Exception {
        assertBadRequestMatchesFixture(requestFixture, responseFixture);
    }

    private static void assertBadRequestMatchesFixture(String requestFixture, String responseFixture)
            throws Exception {
        String actualResponse = SUPPORT.mockMvc()
                .perform(post("/kitchen/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SUPPORT.readFixture(requestFixture)))
                .andExpect(status().isBadRequest())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        SUPPORT.assertErrorResponseMatchesFixture(responseFixture, actualResponse);
    }

    private static Stream<Arguments> baseOneDoorValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_one_door_height_too_low",
                        "contracts/kitchen/add/base-one-door/invalid/request_base_one_door_height_too_low.json",
                        "contracts/kitchen/add/base-one-door/invalid/response_base_one_door_height_too_low.json"),
                Arguments.of(
                        "base_one_door_width_too_high",
                        "contracts/kitchen/add/base-one-door/invalid/request_base_one_door_width_too_high.json",
                        "contracts/kitchen/add/base-one-door/invalid/response_base_one_door_width_too_high.json"),
                Arguments.of(
                        "base_one_door_depth_too_low",
                        "contracts/kitchen/add/base-one-door/invalid/request_base_one_door_depth_too_low.json",
                        "contracts/kitchen/add/base-one-door/invalid/response_base_one_door_depth_too_low.json"),
                Arguments.of(
                        "base_one_door_shelf_quantity_too_high",
                        "contracts/kitchen/add/base-one-door/invalid/request_base_one_door_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/base-one-door/invalid/response_base_one_door_shelf_quantity_too_high.json"),
                Arguments.of(
                        "base_one_door_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-one-door/invalid/request_base_one_door_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-one-door/invalid/response_base_one_door_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> baseDrawersValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_with_drawers_height_too_low",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_height_too_low.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_height_too_low.json"),
                Arguments.of(
                        "base_with_drawers_drawer_request_missing",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_drawer_request_missing.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_drawer_request_missing.json"),
                Arguments.of(
                        "base_with_drawers_drawer_model_missing",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_drawer_model_missing.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_drawer_model_missing.json"),
                Arguments.of(
                        "base_with_drawers_drawer_quantity_too_low",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_drawer_quantity_too_low.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_drawer_quantity_too_low.json"),
                Arguments.of(
                        "base_with_drawers_drawer_quantity_too_high",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_drawer_quantity_too_high.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_drawer_quantity_too_high.json"),
                Arguments.of(
                        "base_with_drawers_custom_details_missing",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_custom_details_missing.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_custom_details_missing.json"),
                Arguments.of(
                        "base_with_drawers_custom_details_count_mismatch",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_custom_details_count_mismatch.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_custom_details_count_mismatch.json"),
                Arguments.of(
                        "base_with_drawers_custom_front_height_too_low",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_custom_front_height_too_low.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_custom_front_height_too_low.json"),
                Arguments.of(
                        "base_with_drawers_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-drawers/invalid/request_base_with_drawers_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-drawers/invalid/response_base_with_drawers_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> baseTwoDoorValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_two_door_height_too_low",
                        "contracts/kitchen/add/base-two-door/invalid/request_base_two_door_height_too_low.json",
                        "contracts/kitchen/add/base-two-door/invalid/response_base_two_door_height_too_low.json"),
                Arguments.of(
                        "base_two_door_width_too_low",
                        "contracts/kitchen/add/base-two-door/invalid/request_base_two_door_width_too_low.json",
                        "contracts/kitchen/add/base-two-door/invalid/response_base_two_door_width_too_low.json"),
                Arguments.of(
                        "base_two_door_depth_too_high",
                        "contracts/kitchen/add/base-two-door/invalid/request_base_two_door_depth_too_high.json",
                        "contracts/kitchen/add/base-two-door/invalid/response_base_two_door_depth_too_high.json"),
                Arguments.of(
                        "base_two_door_shelf_quantity_too_high",
                        "contracts/kitchen/add/base-two-door/invalid/request_base_two_door_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/base-two-door/invalid/response_base_two_door_shelf_quantity_too_high.json"),
                Arguments.of(
                        "base_two_door_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-two-door/invalid/request_base_two_door_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-two-door/invalid/response_base_two_door_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> baseOpenValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_open_height_too_high",
                        "contracts/kitchen/add/base-open/invalid/request_base_open_height_too_high.json",
                        "contracts/kitchen/add/base-open/invalid/response_base_open_height_too_high.json"),
                Arguments.of(
                        "base_open_width_too_low",
                        "contracts/kitchen/add/base-open/invalid/request_base_open_width_too_low.json",
                        "contracts/kitchen/add/base-open/invalid/response_base_open_width_too_low.json"),
                Arguments.of(
                        "base_open_depth_too_high",
                        "contracts/kitchen/add/base-open/invalid/request_base_open_depth_too_high.json",
                        "contracts/kitchen/add/base-open/invalid/response_base_open_depth_too_high.json"),
                Arguments.of(
                        "base_open_shelf_quantity_too_high",
                        "contracts/kitchen/add/base-open/invalid/request_base_open_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/base-open/invalid/response_base_open_shelf_quantity_too_high.json"));
    }

    private static Stream<Arguments> baseSinkValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_sink_height_too_low",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_height_too_low.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_height_too_low.json"),
                Arguments.of(
                        "base_sink_one_door_width_too_high",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_one_door_width_too_high.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_one_door_width_too_high.json"),
                Arguments.of(
                        "base_sink_two_doors_width_too_low",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_two_doors_width_too_low.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_two_doors_width_too_low.json"),
                Arguments.of(
                        "base_sink_drawer_width_too_high",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_drawer_width_too_high.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_drawer_width_too_high.json"),
                Arguments.of(
                        "base_sink_apron_height_too_low",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_apron_height_too_low.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_apron_height_too_low.json"),
                Arguments.of(
                        "base_sink_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-sink/invalid/request_base_sink_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-sink/invalid/response_base_sink_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> baseDishwasherValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_dishwasher_height_too_low",
                        "contracts/kitchen/add/base-dishwasher/invalid/request_base_dishwasher_height_too_low.json",
                        "contracts/kitchen/add/base-dishwasher/invalid/response_base_dishwasher_height_too_low.json"),
                Arguments.of(
                        "base_dishwasher_height_too_high",
                        "contracts/kitchen/add/base-dishwasher/invalid/request_base_dishwasher_height_too_high.json",
                        "contracts/kitchen/add/base-dishwasher/invalid/response_base_dishwasher_height_too_high.json"),
                Arguments.of(
                        "base_dishwasher_width_invalid",
                        "contracts/kitchen/add/base-dishwasher/invalid/request_base_dishwasher_width_invalid.json",
                        "contracts/kitchen/add/base-dishwasher/invalid/response_base_dishwasher_width_invalid.json"),
                Arguments.of(
                        "base_dishwasher_depth_too_high",
                        "contracts/kitchen/add/base-dishwasher/invalid/request_base_dishwasher_depth_too_high.json",
                        "contracts/kitchen/add/base-dishwasher/invalid/response_base_dishwasher_depth_too_high.json"));
    }

    private static Stream<Arguments> baseOvenValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_oven_width_too_low",
                        "contracts/kitchen/add/base-oven/invalid/request_base_oven_width_too_low.json",
                        "contracts/kitchen/add/base-oven/invalid/response_base_oven_width_too_low.json"),
                Arguments.of(
                        "base_oven_depth_too_high",
                        "contracts/kitchen/add/base-oven/invalid/request_base_oven_depth_too_high.json",
                        "contracts/kitchen/add/base-oven/invalid/response_base_oven_depth_too_high.json"),
                Arguments.of(
                        "base_oven_apron_height_too_low",
                        "contracts/kitchen/add/base-oven/invalid/request_base_oven_apron_height_too_low.json",
                        "contracts/kitchen/add/base-oven/invalid/response_base_oven_apron_height_too_low.json"),
                Arguments.of(
                        "base_oven_standard_slot_lower_section_too_low",
                        "contracts/kitchen/add/base-oven/invalid/request_base_oven_standard_slot_lower_section_too_low.json",
                        "contracts/kitchen/add/base-oven/invalid/response_base_oven_standard_slot_lower_section_too_low.json"),
                Arguments.of(
                        "base_oven_low_drawer_model_missing",
                        "contracts/kitchen/add/base-oven/invalid/request_base_oven_low_drawer_model_missing.json",
                        "contracts/kitchen/add/base-oven/invalid/response_base_oven_low_drawer_model_missing.json"));
    }

    private static Stream<Arguments> baseFridgeValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_fridge_width_too_low",
                        "contracts/kitchen/add/base-fridge/invalid/request_base_fridge_width_too_low.json",
                        "contracts/kitchen/add/base-fridge/invalid/response_base_fridge_width_too_low.json"),
                Arguments.of(
                        "base_fridge_height_too_low",
                        "contracts/kitchen/add/base-fridge/invalid/request_base_fridge_height_too_low.json",
                        "contracts/kitchen/add/base-fridge/invalid/response_base_fridge_height_too_low.json"),
                Arguments.of(
                        "base_fridge_depth_too_low",
                        "contracts/kitchen/add/base-fridge/invalid/request_base_fridge_depth_too_low.json",
                        "contracts/kitchen/add/base-fridge/invalid/response_base_fridge_depth_too_low.json"),
                Arguments.of(
                        "base_fridge_two_doors_lower_front_too_low",
                        "contracts/kitchen/add/base-fridge/invalid/request_base_fridge_two_doors_lower_front_too_low.json",
                        "contracts/kitchen/add/base-fridge/invalid/response_base_fridge_two_doors_lower_front_too_low.json"),
                Arguments.of(
                        "base_fridge_two_doors_lower_front_too_high",
                        "contracts/kitchen/add/base-fridge/invalid/request_base_fridge_two_doors_lower_front_too_high.json",
                        "contracts/kitchen/add/base-fridge/invalid/response_base_fridge_two_doors_lower_front_too_high.json"));
    }

    private static Stream<Arguments> baseCargoValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_cargo_mechanism_brand_missing",
                        "contracts/kitchen/add/base-cargo/invalid/request_base_cargo_mechanism_brand_missing.json",
                        "contracts/kitchen/add/base-cargo/invalid/response_base_cargo_mechanism_brand_missing.json"),
                Arguments.of(
                        "base_cargo_mechanism_depth_too_low",
                        "contracts/kitchen/add/base-cargo/invalid/request_base_cargo_mechanism_depth_too_low.json",
                        "contracts/kitchen/add/base-cargo/invalid/response_base_cargo_mechanism_depth_too_low.json"),
                Arguments.of(
                        "base_cargo_drawers_model_missing",
                        "contracts/kitchen/add/base-cargo/invalid/request_base_cargo_drawers_model_missing.json",
                        "contracts/kitchen/add/base-cargo/invalid/response_base_cargo_drawers_model_missing.json"),
                Arguments.of(
                        "base_cargo_drawer_quantity_too_high",
                        "contracts/kitchen/add/base-cargo/invalid/request_base_cargo_drawer_quantity_too_high.json",
                        "contracts/kitchen/add/base-cargo/invalid/response_base_cargo_drawer_quantity_too_high.json"));
    }

    private static Stream<Arguments> baseCooktopValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_cooktop_width_too_low",
                        "contracts/kitchen/add/base-cooktop/invalid/request_base_cooktop_width_too_low.json",
                        "contracts/kitchen/add/base-cooktop/invalid/response_base_cooktop_width_too_low.json"),
                Arguments.of(
                        "base_cooktop_drawers_quantity_too_low",
                        "contracts/kitchen/add/base-cooktop/invalid/request_base_cooktop_drawers_quantity_too_low.json",
                        "contracts/kitchen/add/base-cooktop/invalid/response_base_cooktop_drawers_quantity_too_low.json"),
                Arguments.of(
                        "base_cooktop_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-cooktop/invalid/request_base_cooktop_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-cooktop/invalid/response_base_cooktop_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> baseDishwasherFreestandingValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_dishwasher_freestanding_height_too_low",
                        "contracts/kitchen/add/base-dishwasher-freestanding/invalid/request_base_dishwasher_freestanding_height_too_low.json",
                        "contracts/kitchen/add/base-dishwasher-freestanding/invalid/response_base_dishwasher_freestanding_height_too_low.json"),
                Arguments.of(
                        "base_dishwasher_freestanding_width_too_high",
                        "contracts/kitchen/add/base-dishwasher-freestanding/invalid/request_base_dishwasher_freestanding_width_too_high.json",
                        "contracts/kitchen/add/base-dishwasher-freestanding/invalid/response_base_dishwasher_freestanding_width_too_high.json"));
    }

    private static Stream<Arguments> baseOvenFreestandingValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_oven_freestanding_height_too_low",
                        "contracts/kitchen/add/base-oven-freestanding/invalid/request_base_oven_freestanding_height_too_low.json",
                        "contracts/kitchen/add/base-oven-freestanding/invalid/response_base_oven_freestanding_height_too_low.json"),
                Arguments.of(
                        "base_oven_freestanding_width_too_low",
                        "contracts/kitchen/add/base-oven-freestanding/invalid/request_base_oven_freestanding_width_too_low.json",
                        "contracts/kitchen/add/base-oven-freestanding/invalid/response_base_oven_freestanding_width_too_low.json"));
    }

    private static Stream<Arguments> baseFridgeFreestandingValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "base_fridge_freestanding_height_too_low",
                        "contracts/kitchen/add/base-fridge-freestanding/invalid/request_base_fridge_freestanding_height_too_low.json",
                        "contracts/kitchen/add/base-fridge-freestanding/invalid/response_base_fridge_freestanding_height_too_low.json"),
                Arguments.of(
                        "base_fridge_freestanding_width_too_high",
                        "contracts/kitchen/add/base-fridge-freestanding/invalid/request_base_fridge_freestanding_width_too_high.json",
                        "contracts/kitchen/add/base-fridge-freestanding/invalid/response_base_fridge_freestanding_width_too_high.json"));
    }

    private static Stream<Arguments> pantryPassageValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "pantry_passage_attached_plinth_height_missing",
                        "contracts/kitchen/add/pantry-passage/invalid/request_pantry_passage_attached_plinth_height_missing.json",
                        "contracts/kitchen/add/pantry-passage/invalid/response_pantry_passage_attached_plinth_height_missing.json"),
                Arguments.of(
                        "pantry_passage_single_door_too_wide",
                        "contracts/kitchen/add/pantry-passage/invalid/request_pantry_passage_single_door_too_wide.json",
                        "contracts/kitchen/add/pantry-passage/invalid/response_pantry_passage_single_door_too_wide.json"),
                Arguments.of(
                        "pantry_passage_depth_invalid",
                        "contracts/kitchen/add/pantry-passage/invalid/request_pantry_passage_depth_invalid.json",
                        "contracts/kitchen/add/pantry-passage/invalid/response_pantry_passage_depth_invalid.json"));
    }

    private static Stream<Arguments> cornerCabinetValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "corner_cabinet_l_shape_corner_request_missing",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_corner_request_missing.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_corner_request_missing.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_mechanism_missing",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_mechanism_missing.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_mechanism_missing.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_width_a_too_low",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_width_a_too_low.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_width_a_too_low.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_width_b_too_high",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_width_b_too_high.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_width_b_too_high.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_shelf_quantity_too_high",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_shelf_quantity_too_high.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_varnished_front_wrong_material",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/request_corner_cabinet_l_shape_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/base-corner-L-shape/invalid/response_corner_cabinet_l_shape_varnished_front_wrong_material.json"),
                Arguments.of(
                        "corner_cabinet_upper_l_shape_carousel_360_not_allowed",
                        "contracts/kitchen/add/upper-corner-L-shape/invalid/request_corner_cabinet_upper_l_shape_carousel_360_not_allowed.json",
                        "contracts/kitchen/add/upper-corner-L-shape/invalid/response_corner_cabinet_upper_l_shape_carousel_360_not_allowed.json"),
                Arguments.of(
                        "corner_cabinet_upper_l_shape_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-corner-L-shape/invalid/request_corner_cabinet_upper_l_shape_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-corner-L-shape/invalid/response_corner_cabinet_upper_l_shape_shelf_quantity_too_high.json"),
                Arguments.of(
                        "corner_cabinet_blind_width_a_too_low",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_blind_width_a_too_low.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_blind_width_a_too_low.json"),
                Arguments.of(
                        "corner_cabinet_blind_front_uchylny_missing",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_blind_front_uchylny_missing.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_blind_front_uchylny_missing.json"),
                Arguments.of(
                        "corner_cabinet_blind_shelf_quantity_too_high",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_blind_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_blind_shelf_quantity_too_high.json"),
                Arguments.of(
                        "corner_cabinet_blind_panel_visible_too_narrow_for_screwed_handle",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_blind_panel_visible_too_narrow_for_screwed_handle.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_blind_panel_visible_too_narrow_for_screwed_handle.json"),
                Arguments.of(
                        "corner_cabinet_upper_blind_depth_wrong",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_upper_blind_depth_wrong.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_upper_blind_depth_wrong.json"),
                Arguments.of(
                        "corner_cabinet_upper_magic_comfort_not_allowed",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_upper_magic_comfort_not_allowed.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_upper_magic_comfort_not_allowed.json"),
                Arguments.of(
                        "corner_cabinet_magic_comfort_line_400_not_allowed",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_magic_comfort_line_400_not_allowed.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_magic_comfort_line_400_not_allowed.json"),
                Arguments.of(
                        "corner_cabinet_magic_comfort_angle_too_high",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_magic_comfort_angle_too_high.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_magic_comfort_angle_too_high.json"),
                Arguments.of(
                        "corner_cabinet_magic_standard_angle_too_high",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_magic_standard_angle_too_high.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_magic_standard_angle_too_high.json"),
                Arguments.of(
                        "corner_cabinet_magic_standard_front_too_narrow_for_line_550",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_magic_standard_front_too_narrow_for_line_550.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_magic_standard_front_too_narrow_for_line_550.json"),
                Arguments.of(
                        "corner_cabinet_le_mans_angle_too_low",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_le_mans_angle_too_low.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_le_mans_angle_too_low.json"),
                Arguments.of(
                        "corner_cabinet_le_mans_front_thickness_too_high",
                        "contracts/kitchen/add/base-corner-blind/invalid/request_corner_cabinet_le_mans_front_thickness_too_high.json",
                        "contracts/kitchen/add/base-corner-blind/invalid/response_corner_cabinet_le_mans_front_thickness_too_high.json"));
    }

    private static Stream<Arguments> tallCabinetValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "tall_cabinet_no_segments",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_no_segments.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_no_segments.json"),
                Arguments.of(
                        "tall_cabinet_segment_height_sum_mismatch",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_segment_height_sum_mismatch.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_segment_height_sum_mismatch.json"),
                Arguments.of(
                        "tall_cabinet_drawer_segment_missing_drawer_request",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_drawer_segment_missing_drawer_request.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_drawer_segment_missing_drawer_request.json"),
                Arguments.of(
                        "tall_cabinet_drawer_quantity_too_high",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_drawer_quantity_too_high.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_drawer_quantity_too_high.json"),
                Arguments.of(
                        "tall_cabinet_appliance_shelf_quantity_not_zero",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_appliance_shelf_quantity_not_zero.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_appliance_shelf_quantity_not_zero.json"),
                Arguments.of(
                        "tall_cabinet_varnished_front_wrong_material",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_varnished_front_wrong_material.json"),
                // Przypadki T3, T4, T8 planu słupka (_docs/plan-slupek.md)
                Arguments.of(
                        "tall_cabinet_oven_niche_too_low",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_oven_niche_too_low.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_oven_niche_too_low.json"),
                Arguments.of(
                        "tall_cabinet_oven_niche_too_narrow",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_oven_niche_too_narrow.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_oven_niche_too_narrow.json"),
                Arguments.of(
                        "tall_cabinet_dishwasher_niche_too_narrow",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_dishwasher_niche_too_narrow.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_dishwasher_niche_too_narrow.json"),
                Arguments.of(
                        "tall_cabinet_single_door_too_wide",
                        "contracts/kitchen/add/tall/invalid/request_tall_cabinet_single_door_too_wide.json",
                        "contracts/kitchen/add/tall/invalid/response_tall_cabinet_single_door_too_wide.json"));
    }

    private static Stream<Arguments> upperOneDoorValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_one_door_height_too_low",
                        "contracts/kitchen/add/upper-one-door/invalid/request_upper_one_door_height_too_low.json",
                        "contracts/kitchen/add/upper-one-door/invalid/response_upper_one_door_height_too_low.json"),
                Arguments.of(
                        "upper_one_door_width_too_high",
                        "contracts/kitchen/add/upper-one-door/invalid/request_upper_one_door_width_too_high.json",
                        "contracts/kitchen/add/upper-one-door/invalid/response_upper_one_door_width_too_high.json"),
                Arguments.of(
                        "upper_one_door_depth_too_low",
                        "contracts/kitchen/add/upper-one-door/invalid/request_upper_one_door_depth_too_low.json",
                        "contracts/kitchen/add/upper-one-door/invalid/response_upper_one_door_depth_too_low.json"),
                Arguments.of(
                        "upper_one_door_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-one-door/invalid/request_upper_one_door_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-one-door/invalid/response_upper_one_door_shelf_quantity_too_high.json"),
                Arguments.of(
                        "upper_one_door_varnished_front_wrong_material",
                        "contracts/kitchen/add/upper-one-door/invalid/request_upper_one_door_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/upper-one-door/invalid/response_upper_one_door_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> upperLiftUpValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_lift_up_height_too_low",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_height_too_low.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_height_too_low.json"),
                Arguments.of(
                        "upper_lift_up_width_too_high",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_width_too_high.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_width_too_high.json"),
                Arguments.of(
                        "upper_lift_up_depth_too_low",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_depth_too_low.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_depth_too_low.json"),
                Arguments.of(
                        "upper_lift_up_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_shelf_quantity_too_high.json"),
                Arguments.of(
                        "upper_lift_up_varnished_front_wrong_material",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_varnished_front_wrong_material.json"),
                Arguments.of(
                        "upper_lift_up_hf_asymmetry_wrong_mechanism",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_hf_asymmetry_wrong_mechanism.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_hf_asymmetry_wrong_mechanism.json"),
                Arguments.of(
                        "upper_lift_up_hf_asymmetry_out_of_range",
                        "contracts/kitchen/add/upper-lift-up/invalid/request_upper_lift_up_hf_asymmetry_out_of_range.json",
                        "contracts/kitchen/add/upper-lift-up/invalid/response_upper_lift_up_hf_asymmetry_out_of_range.json"));
    }

    private static Stream<Arguments> upperTwoDoorValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_two_door_height_too_high",
                        "contracts/kitchen/add/upper-two-door/invalid/request_upper_two_door_height_too_high.json",
                        "contracts/kitchen/add/upper-two-door/invalid/response_upper_two_door_height_too_high.json"),
                Arguments.of(
                        "upper_two_door_width_too_low",
                        "contracts/kitchen/add/upper-two-door/invalid/request_upper_two_door_width_too_low.json",
                        "contracts/kitchen/add/upper-two-door/invalid/response_upper_two_door_width_too_low.json"),
                Arguments.of(
                        "upper_two_door_depth_too_high",
                        "contracts/kitchen/add/upper-two-door/invalid/request_upper_two_door_depth_too_high.json",
                        "contracts/kitchen/add/upper-two-door/invalid/response_upper_two_door_depth_too_high.json"),
                Arguments.of(
                        "upper_two_door_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-two-door/invalid/request_upper_two_door_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-two-door/invalid/response_upper_two_door_shelf_quantity_too_high.json"),
                Arguments.of(
                        "upper_two_door_varnished_front_wrong_material",
                        "contracts/kitchen/add/upper-two-door/invalid/request_upper_two_door_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/upper-two-door/invalid/response_upper_two_door_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> upperOpenShelfValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_open_shelf_height_too_low",
                        "contracts/kitchen/add/upper-open-shelf/invalid/request_upper_open_shelf_height_too_low.json",
                        "contracts/kitchen/add/upper-open-shelf/invalid/response_upper_open_shelf_height_too_low.json"),
                Arguments.of(
                        "upper_open_shelf_width_too_high",
                        "contracts/kitchen/add/upper-open-shelf/invalid/request_upper_open_shelf_width_too_high.json",
                        "contracts/kitchen/add/upper-open-shelf/invalid/response_upper_open_shelf_width_too_high.json"),
                Arguments.of(
                        "upper_open_shelf_depth_too_low",
                        "contracts/kitchen/add/upper-open-shelf/invalid/request_upper_open_shelf_depth_too_low.json",
                        "contracts/kitchen/add/upper-open-shelf/invalid/response_upper_open_shelf_depth_too_low.json"),
                Arguments.of(
                        "upper_open_shelf_shelf_quantity_too_low",
                        "contracts/kitchen/add/upper-open-shelf/invalid/request_upper_open_shelf_shelf_quantity_too_low.json",
                        "contracts/kitchen/add/upper-open-shelf/invalid/response_upper_open_shelf_shelf_quantity_too_low.json"),
                Arguments.of(
                        "upper_open_shelf_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-open-shelf/invalid/request_upper_open_shelf_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-open-shelf/invalid/response_upper_open_shelf_shelf_quantity_too_high.json"));
    }

    private static Stream<Arguments> upperCascadeValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_cascade_height_too_low",
                        "contracts/kitchen/add/upper-cascade/invalid/request_upper_cascade_height_too_low.json",
                        "contracts/kitchen/add/upper-cascade/invalid/response_upper_cascade_height_too_low.json"),
                Arguments.of(
                        "upper_cascade_shelf_quantity_too_high",
                        "contracts/kitchen/add/upper-cascade/invalid/request_upper_cascade_shelf_quantity_too_high.json",
                        "contracts/kitchen/add/upper-cascade/invalid/response_upper_cascade_shelf_quantity_too_high.json"),
                Arguments.of(
                        "upper_cascade_varnished_front_wrong_material",
                        "contracts/kitchen/add/upper-cascade/invalid/request_upper_cascade_varnished_front_wrong_material.json",
                        "contracts/kitchen/add/upper-cascade/invalid/response_upper_cascade_varnished_front_wrong_material.json"));
    }

    private static Stream<Arguments> upperHoodValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_hood_width_too_low",
                        "contracts/kitchen/add/upper-hood/invalid/request_upper_hood_width_too_low.json",
                        "contracts/kitchen/add/upper-hood/invalid/response_upper_hood_width_too_low.json"),
                Arguments.of(
                        "upper_hood_screen_height_too_low",
                        "contracts/kitchen/add/upper-hood/invalid/request_upper_hood_screen_height_too_low.json",
                        "contracts/kitchen/add/upper-hood/invalid/response_upper_hood_screen_height_too_low.json"));
    }

    private static Stream<Arguments> upperDrainerValidationContracts() {
        return Stream.of(
                Arguments.of(
                        "upper_drainer_width_non_standard",
                        "contracts/kitchen/add/upper-drainer/invalid/request_upper_drainer_width_non_standard.json",
                        "contracts/kitchen/add/upper-drainer/invalid/response_upper_drainer_width_non_standard.json"),
                Arguments.of(
                        "upper_drainer_depth_too_high",
                        "contracts/kitchen/add/upper-drainer/invalid/request_upper_drainer_depth_too_high.json",
                        "contracts/kitchen/add/upper-drainer/invalid/response_upper_drainer_depth_too_high.json"));
    }
}
