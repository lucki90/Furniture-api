package pl.lucki.furniture_api.api.dictionary.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AllDictionariesResponse {

    private List<DictionaryItemResponse> cooktopTypes;
    private List<DictionaryItemResponse> cooktopFrontTypes;
    private List<DictionaryItemResponse> sinkFrontTypes;
    private List<DictionaryItemResponse> hoodFrontTypes;
    private List<DictionaryItemResponse> ovenHeightTypes;
    private List<DictionaryItemResponse> ovenLowerSectionTypes;
    private List<DictionaryItemResponse> fridgeSectionTypes;
    private List<DictionaryItemResponse> fridgeFreestandingTypes;
    private List<DictionaryItemResponse> drawerModels;
    private List<DictionaryItemResponse> openingTypes;
    private List<DictionaryItemResponse> frontMountingTypes;
    private List<DictionaryItemResponse> countertopMaterials;
    private List<DictionaryItemResponse> countertopJoints;
    private List<DictionaryItemResponse> countertopEdges;
    private List<DictionaryItemResponse> countertopThicknesses;
    private List<DictionaryItemResponse> plinthMaterials;
    private List<DictionaryItemResponse> feetTypes;
    private List<DictionaryItemResponse> cornerMechanisms;
    private List<DictionaryItemResponse> segmentTypes;
    private List<DictionaryItemResponse> enclosureTypes;
    private List<DictionaryItemResponse> liftMechanismTypes;
}
