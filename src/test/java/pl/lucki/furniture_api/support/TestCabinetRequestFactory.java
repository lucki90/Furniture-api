package pl.lucki.furniture_api.support;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Factory methods for CabinetRequest in tests. Provides standard configurations for common cabinet types to reduce
 * boilerplate.
 *
 * <p>Usage example:
 * <pre>
 *   CabinetRequest request = TestCabinetRequestFactory.baseOneDoor();
 *   CabinetRequest request = TestCabinetRequestFactory.baseOneDoor(600, 720, 560);
 * </pre>
 * </p>
 */
public final class TestCabinetRequestFactory {

    private TestCabinetRequestFactory() {
        // utility class
    }

    /**
     * Standard BASE_ONE_DOOR: 600×720×560mm, 1 shelf, CHIPBOARD+MDF materials.
     */
    public static CabinetRequest baseOneDoor() {
        return baseOneDoor(600, 720, 560);
    }

    /**
     * BASE_ONE_DOOR with custom dimensions, 1 shelf, standard materials.
     */
    public static CabinetRequest baseOneDoor(int width, int height, int depth) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .shelfQuantity(1)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    /**
     * Standard TALL_CABINET: 600×2400×560mm, standard materials.
     */
    public static CabinetRequest tallCabinet() {
        return tallCabinet(600, 2400);
    }

    /**
     * TALL_CABINET with custom width and height, standard depth 560mm.
     */
    public static CabinetRequest tallCabinet(int width, int height) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(560)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    /**
     * BASE cabinet with custom dimensions and explicit needBacks/backInGroove flags. Suitable for CalcFormula tests
     * that need precise control over these options.
     */
    public static CabinetRequest withFlags(int height, int width, int depth,
            boolean needBacks, boolean backInGroove) {
        return CabinetRequest.builder()
                .height(height)
                .width(width)
                .depth(depth)
                .needBacks(needBacks)
                .isBackInGroove(backInGroove)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }
}
