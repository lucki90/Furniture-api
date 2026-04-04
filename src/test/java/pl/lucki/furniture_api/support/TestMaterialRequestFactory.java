package pl.lucki.furniture_api.support;

import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Factory methods for MaterialRequest in tests. Eliminates duplicated private createMaterialRequest() helpers across
 * test classes.
 *
 * <p>Usage: {@code TestMaterialRequestFactory.defaults()} — CHIPBOARD box + MDF front, 18mm, WHITE</p>
 */
public final class TestMaterialRequestFactory {

    private TestMaterialRequestFactory() {
        // utility class
    }

    /**
     * Default MaterialRequest: CHIPBOARD box 18mm WHITE + MDF front 18mm WHITE. Matches the standard pattern used in
     * most CalcFormula tests.
     */
    public static MaterialRequest defaults() {
        return MaterialRequest.builder()
                .boxMaterial("CHIPBOARD")
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .frontMaterial("MDF")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .build();
    }

}
