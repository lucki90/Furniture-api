package pl.lucki.furniture_api.api.dictionary;

import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.dictionary.dto.AllDictionariesResponse;
import pl.lucki.furniture_api.api.dictionary.dto.DictionaryItemResponse;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Serwis słowników dla formularza szafek kuchennych. Używa #TranslationService (tabela translation w DB) jako jedynego
 * źródła etykiet. Kategorie kluczy: COOKTOP_TYPE, SINK_FRONT_TYPE, HOOD_FRONT_TYPE, itd. (changeset 22)
 */
@Service
@RequiredArgsConstructor
public class CabinetDictionaryService {

    private static final String ONE_DOOR = "ONE_DOOR";
    private static final String TWO_DOORS = "TWO_DOORS";

    private final TranslationService translationService;

    public AllDictionariesResponse buildAll(String lang) {
        String normalizedLang = normalizeLang(lang);
        return AllDictionariesResponse.builder()
                .cooktopTypes(items("COOKTOP_TYPE", normalizedLang, "INDUCTION", "GAS"))
                .cooktopFrontTypes(items("COOKTOP_FRONT_TYPE", normalizedLang, "DRAWERS", TWO_DOORS, ONE_DOOR))
                .sinkFrontTypes(items("SINK_FRONT_TYPE", normalizedLang, ONE_DOOR, TWO_DOORS, "DRAWER"))
                .hoodFrontTypes(items("HOOD_FRONT_TYPE", normalizedLang, "FLAP", TWO_DOORS, "OPEN"))
                .ovenHeightTypes(items("OVEN_HEIGHT_TYPE", normalizedLang, "STANDARD", "COMPACT"))
                .ovenLowerSectionTypes(
                        items("OVEN_LOWER_SECTION_TYPE", normalizedLang, "LOW_DRAWER", "HINGED_DOOR", "NONE"))
                .fridgeSectionTypes(items("FRIDGE_SECTION_TYPE", normalizedLang, ONE_DOOR, TWO_DOORS))
                .fridgeFreestandingTypes(
                        items("FRIDGE_FREESTANDING_TYPE", normalizedLang, "SINGLE_DOOR", TWO_DOORS, "SIDE_BY_SIDE"))
                .drawerModels(items("DRAWER_MODEL", normalizedLang, "ANTARO_TANDEMBOX", "SEVROLL_BALL"))
                .openingTypes(items("OPENING_MODEL", normalizedLang, "HANDLE", "CLICK", "MILLED", "NONE"))
                .frontMountingTypes(items("FRONT_MOUNTING_TYPE", normalizedLang, "OVERLAY", "INSET"))
                .countertopMaterials(items("COUNTERTOP_MATERIAL", normalizedLang, "LAMINATE", "SOLID_WOOD", "STONE",
                        "QUARTZ_COMPOSITE", "COMPACT"))
                .countertopJoints(
                        items("COUNTERTOP_JOINT", normalizedLang, "NONE", "ALUMINUM_STRIP", "MITER_JOINT", "SEAMLESS"))
                .countertopEdges(
                        items("COUNTERTOP_EDGE", normalizedLang, "NONE", "ABS_EDGE", "WOOD_EDGE", "ALUMINUM_EDGE",
                                "POSTFORMED", "PROFILED"))
                .countertopThicknesses(items("COUNTERTOP_THICKNESS", normalizedLang, "28", "38", "40", "60"))
                .plinthMaterials(
                        items("PLINTH_MATERIAL", normalizedLang, "PVC", "MDF_LAMINATED", "ALUMINUM", "CHIPBOARD"))
                .feetTypes(items("FEET_TYPE", normalizedLang, "FEET_100", "FEET_120", "FEET_150"))
                .cornerMechanisms(
                        items("CORNER_MECHANISM", normalizedLang, "FIXED_SHELVES", "CAROUSEL_270", "CAROUSEL_360",
                                "MAGIC_CORNER_COMFORT", "MAGIC_CORNER_STANDARD", "LE_MANS_I", "LE_MANS_II",
                                "BLIND_CORNER", "NONE"))
                .segmentTypes(
                        items("SEGMENT_TYPE", normalizedLang, "DRAWER", "DOOR", "OPEN_SHELF", "OVEN", "MICROWAVE"))
                .enclosureTypes(
                        items("ENCLOSURE_TYPE", normalizedLang, "NONE", "SIDE_PLATE_WITH_PLINTH", "SIDE_PLATE_TO_FLOOR",
                                "PARALLEL_FILLER_STRIP"))
                .liftMechanismTypes(
                        items("LIFT_MECHANISM_TYPE", normalizedLang, "GAS_GTV", "AVENTOS_HK_TOP", "AVENTOS_HK_S",
                                "AVENTOS_HF_TOP"))
                .build();
    }

    private List<DictionaryItemResponse> items(String category, String lang, String... codes) {
        return Arrays.stream(codes)
                .map(code -> new DictionaryItemResponse(
                        code,
                        translationService.translate(category + "." + code, lang)
                ))
                .toList();
    }

    /**
     * Normalizuje lang do formatu używanego w bazie danych (uppercase: "PL", "EN"). Frontend wysyła lowercase ("pl",
     * "en"), DB przechowuje uppercase.
     */
    private String normalizeLang(String lang) {
        if (lang == null || lang.isBlank()) {
            return "PL";
        }
        return lang.toUpperCase();
    }
}
