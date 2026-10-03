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

@DisplayName("POST /kitchen/add contract")
class KitchenAddCabinetContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();

    @ParameterizedTest(name = "{0}")
    @MethodSource("cabinetContracts")
    void shouldMatchAddCabinetContract(String caseName, String requestFixture, String responseFixture)
            throws Exception {
        String actualResponse = SUPPORT.mockMvc()
                .perform(post("/kitchen/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SUPPORT.readFixture(requestFixture)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        SUPPORT.assertResponseMatchesFixture(responseFixture, actualResponse);
    }

    private static Stream<Arguments> cabinetContracts() {
        return Stream.of(
                //base-one-door
                Arguments.of(
                        "base_one_door_standard",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_standard.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_standard.json"),
                Arguments.of(
                        "base_one_door_min_dimensions_no_shelves_click",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_min_dimensions_no_shelves_click.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_min_dimensions_no_shelves_click.json"),
                Arguments.of(
                        "base_one_door_max_dimensions_four_shelves_milled",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_max_dimensions_four_shelves_milled.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_max_dimensions_four_shelves_milled.json"),
                Arguments.of(
                        "base_one_door_varnished_front_mdf_no_opening",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_varnished_front_mdf_no_opening.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_varnished_front_mdf_no_opening.json"),
                Arguments.of(
                        "base_one_door_requested_materials_are_normalized",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_requested_materials_are_normalized.json"),
                Arguments.of(
                        "base_one_door_bottom_wreath_on_floor_click",
                        "contracts/kitchen/add/base-one-door/request_base_one_door_bottom_wreath_on_floor_click.json",
                        "contracts/kitchen/add/base-one-door/response_base_one_door_bottom_wreath_on_floor_click.json"),

                //base-two-door
                Arguments.of(
                        "base_two_door_standard",
                        "contracts/kitchen/add/base-two-door/request_base_two_door_standard.json",
                        "contracts/kitchen/add/base-two-door/response_base_two_door_standard.json"),
                Arguments.of(
                        "base_two_door_min_dimensions_no_shelves_click",
                        "contracts/kitchen/add/base-two-door/request_base_two_door_min_dimensions_no_shelves_click.json",
                        "contracts/kitchen/add/base-two-door/response_base_two_door_min_dimensions_no_shelves_click.json"),
                Arguments.of(
                        "base_two_door_max_dimensions_four_shelves_milled",
                        "contracts/kitchen/add/base-two-door/request_base_two_door_max_dimensions_four_shelves_milled.json",
                        "contracts/kitchen/add/base-two-door/response_base_two_door_max_dimensions_four_shelves_milled.json"),
                Arguments.of(
                        "base_two_door_varnished_front_mdf_no_opening",
                        "contracts/kitchen/add/base-two-door/request_base_two_door_varnished_front_mdf_no_opening.json",
                        "contracts/kitchen/add/base-two-door/response_base_two_door_varnished_front_mdf_no_opening.json"),
                Arguments.of(
                        "base_two_door_bottom_wreath_on_floor_requested_materials_are_normalized",
                        "contracts/kitchen/add/base-two-door/request_base_two_door_bottom_wreath_on_floor_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/base-two-door/response_base_two_door_bottom_wreath_on_floor_requested_materials_are_normalized.json"),

                //base-open
                Arguments.of(
                        "base_open_standard",
                        "contracts/kitchen/add/base-open/request_base_open_standard.json",
                        "contracts/kitchen/add/base-open/response_base_open_standard.json"),
                Arguments.of(
                        "base_open_min_dimensions_no_shelves",
                        "contracts/kitchen/add/base-open/request_base_open_min_dimensions_no_shelves.json",
                        "contracts/kitchen/add/base-open/response_base_open_min_dimensions_no_shelves.json"),
                Arguments.of(
                        "base_open_max_dimensions_four_shelves",
                        "contracts/kitchen/add/base-open/request_base_open_max_dimensions_four_shelves.json",
                        "contracts/kitchen/add/base-open/response_base_open_max_dimensions_four_shelves.json"),
                Arguments.of(
                        "base_open_bottom_wreath_on_floor_requested_materials_are_normalized",
                        "contracts/kitchen/add/base-open/request_base_open_bottom_wreath_on_floor_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/base-open/response_base_open_bottom_wreath_on_floor_requested_materials_are_normalized.json"),
                Arguments.of(
                        "base_open_no_front_even_when_varnished",
                        "contracts/kitchen/add/base-open/request_base_open_no_front_even_when_varnished.json",
                        "contracts/kitchen/add/base-open/response_base_open_no_front_even_when_varnished.json"),
                Arguments.of(
                        "base_open_three_shelves_walnut_veneer",
                        "contracts/kitchen/add/base-open/request_base_open_three_shelves_walnut_veneer.json",
                        "contracts/kitchen/add/base-open/response_base_open_three_shelves_walnut_veneer.json"),
                Arguments.of(
                        "base_open_zero_shelves_terracotta_narrow",
                        "contracts/kitchen/add/base-open/request_base_open_zero_shelves_terracotta_narrow.json",
                        "contracts/kitchen/add/base-open/response_base_open_zero_shelves_terracotta_narrow.json"),

                //base-drawers
                Arguments.of(
                        "base_with_drawers_antaro_equal",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_antaro_equal.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_antaro_equal.json"),
                Arguments.of(
                        "base_with_drawers_min_dimensions_two_antaro_click",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_min_dimensions_two_antaro_click.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_min_dimensions_two_antaro_click.json"),
                Arguments.of(
                        "base_with_drawers_four_mixed_low_top_antaro",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_four_mixed_low_top_antaro.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_four_mixed_low_top_antaro.json"),
                Arguments.of(
                        "base_with_drawers_five_custom_varnished_antaro",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_five_custom_varnished_antaro.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_five_custom_varnished_antaro.json"),
                Arguments.of(
                        "base_with_drawers_max_dimensions_six_sevroll_hdf_milled",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_max_dimensions_six_sevroll_hdf_milled.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_max_dimensions_six_sevroll_hdf_milled.json"),
                Arguments.of(
                        "base_with_drawers_bottom_wreath_on_floor_sevroll_handle",
                        "contracts/kitchen/add/base-drawers/request_base_with_drawers_bottom_wreath_on_floor_sevroll_handle.json",
                        "contracts/kitchen/add/base-drawers/response_base_with_drawers_bottom_wreath_on_floor_sevroll_handle.json"),

                //tall
                Arguments.of(
                        "tall_cabinet_segmented",
                        "contracts/kitchen/add/tall/request_tall_cabinet_segmented.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_segmented.json"),
                Arguments.of(
                        "tall_cabinet_min_single_door_click",
                        "contracts/kitchen/add/tall/request_tall_cabinet_min_single_door_click.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_min_single_door_click.json"),
                Arguments.of(
                        "tall_cabinet_max_mixed_segments_milled",
                        "contracts/kitchen/add/tall/request_tall_cabinet_max_mixed_segments_milled.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_max_mixed_segments_milled.json"),
                Arguments.of(
                        "tall_cabinet_varnished_two_door_and_drawers",
                        "contracts/kitchen/add/tall/request_tall_cabinet_varnished_two_door_and_drawers.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_varnished_two_door_and_drawers.json"),
                // Przypadki T2 i T5 planu słupka (_docs/plan-slupek.md)
                Arguments.of(
                        "tall_cabinet_oven_door_and_drawers",
                        "contracts/kitchen/add/tall/request_tall_cabinet_oven_door_and_drawers.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_oven_door_and_drawers.json"),
                Arguments.of(
                        "tall_cabinet_dishwasher",
                        "contracts/kitchen/add/tall/request_tall_cabinet_dishwasher.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_dishwasher.json"),
                Arguments.of(
                        "tall_cabinet_flap_down",
                        "contracts/kitchen/add/tall/request_tall_cabinet_flap_down.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_flap_down.json"),
                Arguments.of(
                        "tall_cabinet_microwave_and_oven",
                        "contracts/kitchen/add/tall/request_tall_cabinet_microwave_and_oven.json",
                        "contracts/kitchen/add/tall/response_tall_cabinet_microwave_and_oven.json"),

                //base-corner-L-shape
                Arguments.of(
                        "corner_cabinet_l_shape_fixed_shelves",
                        "contracts/kitchen/add/base-corner-L-shape/request_corner_cabinet_l_shape_fixed_shelves.json",
                        "contracts/kitchen/add/base-corner-L-shape/response_corner_cabinet_l_shape_fixed_shelves.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_min_none_blind_click",
                        "contracts/kitchen/add/base-corner-L-shape/request_corner_cabinet_l_shape_min_none_blind_click.json",
                        "contracts/kitchen/add/base-corner-L-shape/response_corner_cabinet_l_shape_min_none_blind_click.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_carousel_bifold_varnished",
                        "contracts/kitchen/add/base-corner-L-shape/request_corner_cabinet_l_shape_carousel_bifold_varnished.json",
                        "contracts/kitchen/add/base-corner-L-shape/response_corner_cabinet_l_shape_carousel_bifold_varnished.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_cnc_asymmetric_four_shelves",
                        "contracts/kitchen/add/base-corner-L-shape/request_corner_cabinet_l_shape_cnc_asymmetric_four_shelves.json",
                        "contracts/kitchen/add/base-corner-L-shape/response_corner_cabinet_l_shape_cnc_asymmetric_four_shelves.json"),
                Arguments.of(
                        "corner_cabinet_l_shape_carousel_360_split_rectangles",
                        "contracts/kitchen/add/base-corner-L-shape/request_corner_cabinet_l_shape_carousel_360_split_rectangles.json",
                        "contracts/kitchen/add/base-corner-L-shape/response_corner_cabinet_l_shape_carousel_360_split_rectangles.json"),

                //upper-corner-L-shape
                Arguments.of(
                        "corner_cabinet_upper_l_shape_fixed_shelves_cnc",
                        "contracts/kitchen/add/upper-corner-L-shape/request_corner_cabinet_upper_l_shape_fixed_shelves_cnc.json",
                        "contracts/kitchen/add/upper-corner-L-shape/response_corner_cabinet_upper_l_shape_fixed_shelves_cnc.json"),
                Arguments.of(
                        "corner_cabinet_upper_l_shape_none_blind_click",
                        "contracts/kitchen/add/upper-corner-L-shape/request_corner_cabinet_upper_l_shape_none_blind_click.json",
                        "contracts/kitchen/add/upper-corner-L-shape/response_corner_cabinet_upper_l_shape_none_blind_click.json"),

                //base-corner-blind
                Arguments.of(
                        "corner_cabinet_blind_base_screwed_split_panel_two_shelves",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_blind_base_screwed_split_panel_two_shelves.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_blind_base_screwed_split_panel_two_shelves.json"),
                Arguments.of(
                        "corner_cabinet_blind_base_push_to_open_no_split",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_blind_base_push_to_open_no_split.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_blind_base_push_to_open_no_split.json"),
                Arguments.of(
                        "corner_cabinet_upper_blind_milled_front_extended",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_upper_blind_milled_front_extended.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_upper_blind_milled_front_extended.json"),
                Arguments.of(
                        "corner_cabinet_magic_comfort_line_450_left",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_magic_comfort_line_450_left.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_magic_comfort_line_450_left.json"),
                Arguments.of(
                        "corner_cabinet_magic_standard_line_400_right",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_magic_standard_line_400_right.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_magic_standard_line_400_right.json"),
                Arguments.of(
                        "corner_cabinet_le_mans_i_line_400_milled",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_le_mans_i_line_400_milled.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_le_mans_i_line_400_milled.json"),
                Arguments.of(
                        "corner_cabinet_le_mans_ii_line_550_varnished",
                        "contracts/kitchen/add/base-corner-blind/request_corner_cabinet_le_mans_ii_line_550_varnished.json",
                        "contracts/kitchen/add/base-corner-blind/response_corner_cabinet_le_mans_ii_line_550_varnished.json"),

                //base-sink
                Arguments.of(
                        "base_sink_two_doors_apron_standard",
                        "contracts/kitchen/add/base-sink/request_base_sink_two_doors_apron_standard.json",
                        "contracts/kitchen/add/base-sink/response_base_sink_two_doors_apron_standard.json"),
                Arguments.of(
                        "base_sink_one_door_no_apron_min_click",
                        "contracts/kitchen/add/base-sink/request_base_sink_one_door_no_apron_min_click.json",
                        "contracts/kitchen/add/base-sink/response_base_sink_one_door_no_apron_min_click.json"),
                Arguments.of(
                        "base_sink_drawer_apron_antaro_varnished",
                        "contracts/kitchen/add/base-sink/request_base_sink_drawer_apron_antaro_varnished.json",
                        "contracts/kitchen/add/base-sink/response_base_sink_drawer_apron_antaro_varnished.json"),
                Arguments.of(
                        "base_sink_bottom_wreath_on_floor_two_doors_milled",
                        "contracts/kitchen/add/base-sink/request_base_sink_bottom_wreath_on_floor_two_doors_milled.json",
                        "contracts/kitchen/add/base-sink/response_base_sink_bottom_wreath_on_floor_two_doors_milled.json"),
                Arguments.of(
                        "base_sink_null_front_type_defaults_to_two_doors_apron",
                        "contracts/kitchen/add/base-sink/request_base_sink_null_front_type_defaults_to_two_doors_apron.json",
                        "contracts/kitchen/add/base-sink/response_base_sink_null_front_type_defaults_to_two_doors_apron.json"),

                //base-dishwasher
                Arguments.of(
                        "base_dishwasher_600_standard",
                        "contracts/kitchen/add/base-dishwasher/request_base_dishwasher_600_standard.json",
                        "contracts/kitchen/add/base-dishwasher/response_base_dishwasher_600_standard.json"),
                Arguments.of(
                        "base_dishwasher_450_min_dimensions_click",
                        "contracts/kitchen/add/base-dishwasher/request_base_dishwasher_450_min_dimensions_click.json",
                        "contracts/kitchen/add/base-dishwasher/response_base_dishwasher_450_min_dimensions_click.json"),
                Arguments.of(
                        "base_dishwasher_max_height_depth_varnished",
                        "contracts/kitchen/add/base-dishwasher/request_base_dishwasher_max_height_depth_varnished.json",
                        "contracts/kitchen/add/base-dishwasher/response_base_dishwasher_max_height_depth_varnished.json"),
                Arguments.of(
                        "base_dishwasher_requested_materials_are_normalized",
                        "contracts/kitchen/add/base-dishwasher/request_base_dishwasher_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/base-dishwasher/response_base_dishwasher_requested_materials_are_normalized.json"),

                //base-oven
                Arguments.of(
                        "base_oven_standard_hinged_door",
                        "contracts/kitchen/add/base-oven/request_base_oven_standard_hinged_door.json",
                        "contracts/kitchen/add/base-oven/response_base_oven_standard_hinged_door.json"),
                Arguments.of(
                        "base_oven_compact_low_drawer_antaro",
                        "contracts/kitchen/add/base-oven/request_base_oven_compact_low_drawer_antaro.json",
                        "contracts/kitchen/add/base-oven/response_base_oven_compact_low_drawer_antaro.json"),
                Arguments.of(
                        "base_oven_compact_none_with_apron",
                        "contracts/kitchen/add/base-oven/request_base_oven_compact_none_with_apron.json",
                        "contracts/kitchen/add/base-oven/response_base_oven_compact_none_with_apron.json"),
                Arguments.of(
                        "base_oven_standard_apron_requested_materials_are_normalized",
                        "contracts/kitchen/add/base-oven/request_base_oven_standard_apron_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/base-oven/response_base_oven_standard_apron_requested_materials_are_normalized.json"),

                //base-fridge
                Arguments.of(
                        "base_fridge_two_doors_standard",
                        "contracts/kitchen/add/base-fridge/request_base_fridge_two_doors_standard.json",
                        "contracts/kitchen/add/base-fridge/response_base_fridge_two_doors_standard.json"),
                Arguments.of(
                        "base_fridge_one_door_with_shelf_varnished",
                        "contracts/kitchen/add/base-fridge/request_base_fridge_one_door_with_shelf_varnished.json",
                        "contracts/kitchen/add/base-fridge/response_base_fridge_one_door_with_shelf_varnished.json"),
                Arguments.of(
                        "base_fridge_min_dimensions_two_doors_click",
                        "contracts/kitchen/add/base-fridge/request_base_fridge_min_dimensions_two_doors_click.json",
                        "contracts/kitchen/add/base-fridge/response_base_fridge_min_dimensions_two_doors_click.json"),
                Arguments.of(
                        "base_fridge_with_upper_open_section",
                        "contracts/kitchen/add/base-fridge/request_base_fridge_with_upper_open_section.json",
                        "contracts/kitchen/add/base-fridge/response_base_fridge_with_upper_open_section.json"),

                //base-cargo
                Arguments.of(
                        "base_cargo_mechanism_blum_standard",
                        "contracts/kitchen/add/base-cargo/request_base_cargo_mechanism_blum_standard.json",
                        "contracts/kitchen/add/base-cargo/response_base_cargo_mechanism_blum_standard.json"),
                Arguments.of(
                        "base_cargo_drawers_antaro_varnished",
                        "contracts/kitchen/add/base-cargo/request_base_cargo_drawers_antaro_varnished.json",
                        "contracts/kitchen/add/base-cargo/response_base_cargo_drawers_antaro_varnished.json"),

                //base-cooktop
                Arguments.of(
                        "base_cooktop_gas_drawers_standard",
                        "contracts/kitchen/add/base-cooktop/request_base_cooktop_gas_drawers_standard.json",
                        "contracts/kitchen/add/base-cooktop/response_base_cooktop_gas_drawers_standard.json"),
                Arguments.of(
                        "base_cooktop_induction_two_doors_varnished",
                        "contracts/kitchen/add/base-cooktop/request_base_cooktop_induction_two_doors_varnished.json",
                        "contracts/kitchen/add/base-cooktop/response_base_cooktop_induction_two_doors_varnished.json"),

                //base-dishwasher-freestanding
                Arguments.of(
                        "base_dishwasher_freestanding_standard",
                        "contracts/kitchen/add/base-dishwasher-freestanding/request_base_dishwasher_freestanding_standard.json",
                        "contracts/kitchen/add/base-dishwasher-freestanding/response_base_dishwasher_freestanding_standard.json"),
                Arguments.of(
                        "base_dishwasher_freestanding_wide",
                        "contracts/kitchen/add/base-dishwasher-freestanding/request_base_dishwasher_freestanding_wide.json",
                        "contracts/kitchen/add/base-dishwasher-freestanding/response_base_dishwasher_freestanding_wide.json"),

                //base-oven-freestanding
                Arguments.of(
                        "base_oven_freestanding_standard",
                        "contracts/kitchen/add/base-oven-freestanding/request_base_oven_freestanding_standard.json",
                        "contracts/kitchen/add/base-oven-freestanding/response_base_oven_freestanding_standard.json"),
                Arguments.of(
                        "base_oven_freestanding_wide_range",
                        "contracts/kitchen/add/base-oven-freestanding/request_base_oven_freestanding_wide_range.json",
                        "contracts/kitchen/add/base-oven-freestanding/response_base_oven_freestanding_wide_range.json"),

                //base-fridge-freestanding
                Arguments.of(
                        "base_fridge_freestanding_single_door",
                        "contracts/kitchen/add/base-fridge-freestanding/request_base_fridge_freestanding_single_door.json",
                        "contracts/kitchen/add/base-fridge-freestanding/response_base_fridge_freestanding_single_door.json"),
                Arguments.of(
                        "base_fridge_freestanding_side_by_side",
                        "contracts/kitchen/add/base-fridge-freestanding/request_base_fridge_freestanding_side_by_side.json",
                        "contracts/kitchen/add/base-fridge-freestanding/response_base_fridge_freestanding_side_by_side.json"),

                //pantry-passage
                Arguments.of(
                        "pantry_passage_two_doors_standard",
                        "contracts/kitchen/add/pantry-passage/request_pantry_passage_two_doors_standard.json",
                        "contracts/kitchen/add/pantry-passage/response_pantry_passage_two_doors_standard.json"),
                Arguments.of(
                        "pantry_passage_one_door_varnished",
                        "contracts/kitchen/add/pantry-passage/request_pantry_passage_one_door_varnished.json",
                        "contracts/kitchen/add/pantry-passage/response_pantry_passage_one_door_varnished.json"),

                //upper-cascade
                Arguments.of(
                        "upper_cascade_segmented_standard",
                        "contracts/kitchen/add/upper-cascade/request_upper_cascade_segmented_standard.json",
                        "contracts/kitchen/add/upper-cascade/response_upper_cascade_segmented_standard.json"),
                Arguments.of(
                        "upper_cascade_lift_up_varnished",
                        "contracts/kitchen/add/upper-cascade/request_upper_cascade_lift_up_varnished.json",
                        "contracts/kitchen/add/upper-cascade/response_upper_cascade_lift_up_varnished.json"),

                //upper-hood
                Arguments.of(
                        "upper_hood_flap_screen_standard",
                        "contracts/kitchen/add/upper-hood/request_upper_hood_flap_screen_standard.json",
                        "contracts/kitchen/add/upper-hood/response_upper_hood_flap_screen_standard.json"),
                Arguments.of(
                        "upper_hood_two_doors_no_screen",
                        "contracts/kitchen/add/upper-hood/request_upper_hood_two_doors_no_screen.json",
                        "contracts/kitchen/add/upper-hood/response_upper_hood_two_doors_no_screen.json"),

                //upper-drainer
                Arguments.of(
                        "upper_drainer_open_standard",
                        "contracts/kitchen/add/upper-drainer/request_upper_drainer_open_standard.json",
                        "contracts/kitchen/add/upper-drainer/response_upper_drainer_open_standard.json"),
                Arguments.of(
                        "upper_drainer_two_doors_wide",
                        "contracts/kitchen/add/upper-drainer/request_upper_drainer_two_doors_wide.json",
                        "contracts/kitchen/add/upper-drainer/response_upper_drainer_two_doors_wide.json"),

                //upper-one-door
                Arguments.of(
                        "upper_one_door_standard",
                        "contracts/kitchen/add/upper-one-door/request_upper_one_door_standard.json",
                        "contracts/kitchen/add/upper-one-door/response_upper_one_door_standard.json"),
                Arguments.of(
                        "upper_one_door_min_dimensions_no_shelves_click",
                        "contracts/kitchen/add/upper-one-door/request_upper_one_door_min_dimensions_no_shelves_click.json",
                        "contracts/kitchen/add/upper-one-door/response_upper_one_door_min_dimensions_no_shelves_click.json"),
                Arguments.of(
                        "upper_one_door_max_dimensions_four_shelves_milled",
                        "contracts/kitchen/add/upper-one-door/request_upper_one_door_max_dimensions_four_shelves_milled.json",
                        "contracts/kitchen/add/upper-one-door/response_upper_one_door_max_dimensions_four_shelves_milled.json"),
                Arguments.of(
                        "upper_one_door_lift_up_varnished_mdf",
                        "contracts/kitchen/add/upper-one-door/request_upper_one_door_lift_up_varnished_mdf.json",
                        "contracts/kitchen/add/upper-one-door/response_upper_one_door_lift_up_varnished_mdf.json"),
                Arguments.of(
                        "upper_one_door_front_extended_requested_materials_are_normalized",
                        "contracts/kitchen/add/upper-one-door/request_upper_one_door_front_extended_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/upper-one-door/response_upper_one_door_front_extended_requested_materials_are_normalized.json"),

                //upper-lift-up
                Arguments.of(
                        "upper_lift_up_gas_standard",
                        "contracts/kitchen/add/upper-lift-up/request_upper_lift_up_gas_standard.json",
                        "contracts/kitchen/add/upper-lift-up/response_upper_lift_up_gas_standard.json"),
                Arguments.of(
                        "upper_lift_up_hk_top_click",
                        "contracts/kitchen/add/upper-lift-up/request_upper_lift_up_hk_top_click.json",
                        "contracts/kitchen/add/upper-lift-up/response_upper_lift_up_hk_top_click.json"),
                Arguments.of(
                        "upper_lift_up_hk_s_front_extended_requested_materials_are_normalized",
                        "contracts/kitchen/add/upper-lift-up/request_upper_lift_up_hk_s_front_extended_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/upper-lift-up/response_upper_lift_up_hk_s_front_extended_requested_materials_are_normalized.json"),
                Arguments.of(
                        "upper_lift_up_hf_top_asymmetric_varnished",
                        "contracts/kitchen/add/upper-lift-up/request_upper_lift_up_hf_top_asymmetric_varnished.json",
                        "contracts/kitchen/add/upper-lift-up/response_upper_lift_up_hf_top_asymmetric_varnished.json"),

                //upper-two-door
                Arguments.of(
                        "upper_two_door_standard",
                        "contracts/kitchen/add/upper-two-door/request_upper_two_door_standard.json",
                        "contracts/kitchen/add/upper-two-door/response_upper_two_door_standard.json"),
                Arguments.of(
                        "upper_two_door_min_dimensions_no_shelves_click",
                        "contracts/kitchen/add/upper-two-door/request_upper_two_door_min_dimensions_no_shelves_click.json",
                        "contracts/kitchen/add/upper-two-door/response_upper_two_door_min_dimensions_no_shelves_click.json"),
                Arguments.of(
                        "upper_two_door_max_dimensions_four_shelves_milled",
                        "contracts/kitchen/add/upper-two-door/request_upper_two_door_max_dimensions_four_shelves_milled.json",
                        "contracts/kitchen/add/upper-two-door/response_upper_two_door_max_dimensions_four_shelves_milled.json"),
                Arguments.of(
                        "upper_two_door_varnished_front_mdf_no_opening",
                        "contracts/kitchen/add/upper-two-door/request_upper_two_door_varnished_front_mdf_no_opening.json",
                        "contracts/kitchen/add/upper-two-door/response_upper_two_door_varnished_front_mdf_no_opening.json"),
                Arguments.of(
                        "upper_two_door_front_extended_requested_materials_are_normalized",
                        "contracts/kitchen/add/upper-two-door/request_upper_two_door_front_extended_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/upper-two-door/response_upper_two_door_front_extended_requested_materials_are_normalized.json"),

                //upper-open-shelf
                Arguments.of(
                        "upper_open_shelf_standard",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_standard.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_standard.json"),
                Arguments.of(
                        "upper_open_shelf_min_dimensions_one_shelf",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_min_dimensions_one_shelf.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_min_dimensions_one_shelf.json"),
                Arguments.of(
                        "upper_open_shelf_max_dimensions_eight_shelves",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_max_dimensions_eight_shelves.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_max_dimensions_eight_shelves.json"),
                Arguments.of(
                        "upper_open_shelf_requested_materials_are_normalized",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_requested_materials_are_normalized.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_requested_materials_are_normalized.json"),
                Arguments.of(
                        "upper_open_shelf_no_front_even_when_varnished",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_no_front_even_when_varnished.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_no_front_even_when_varnished.json"),
                Arguments.of(
                        "upper_open_shelf_seven_shelves_walnut_narrow",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_seven_shelves_walnut_narrow.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_seven_shelves_walnut_narrow.json"),
                Arguments.of(
                        "upper_open_shelf_wide_low_terracotta",
                        "contracts/kitchen/add/upper-open-shelf/request_upper_open_shelf_wide_low_terracotta.json",
                        "contracts/kitchen/add/upper-open-shelf/response_upper_open_shelf_wide_low_terracotta.json"));
    }
}
