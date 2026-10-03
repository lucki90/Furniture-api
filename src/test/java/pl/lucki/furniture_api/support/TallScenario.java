package pl.lucki.furniture_api.support;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DishwasherTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.MicrowaveTypeEnum;

/**
 * Builder słupka ({@code TALL_CABINET}) do testów: wymiary i segmenty od góry. Przypadki wzorcowe T1–T12 z planu
 * {@code _docs/plan-slupek.md} mają tu nazwane fabryki, żeby testy backendu i frontu opisywały te same słupki.
 *
 * <p>Wysokość segmentu to jego część wysokości słupka (suma = wysokość korpusu), nie światło wnęki.</p>
 */
public final class TallScenario {

    private final int width;
    private final int height;
    private final int depth;
    private final List<SegmentRequest> segments = new ArrayList<>();

    private TallScenario(int width, int height, int depth) {
        this.width = width;
        this.height = height;
        this.depth = depth;
    }

    public static TallScenario tall(int width, int height, int depth) {
        return new TallScenario(width, height, depth);
    }

    /** T1: 600×2000×560 — drzwi 1400 u góry, 3 szuflady 600 na dole. */
    public static TallScenario t1DoorAndDrawers() {
        return tall(600, 2000, 560).door(1400, FrontTypeEnum.ONE_DOOR, 2).drawers(600, 3);
    }

    /** T2: 600×2100×560 — drzwi 800, piekarnik standard 618, szuflady 682. */
    public static TallScenario t2Oven() {
        return tall(600, 2100, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(682, 3);
    }

    /** T3: jak T2, ale segment piekarnika 600 — światło 582 mm, za małe na piekarnik standard. */
    public static TallScenario t3OvenSegmentTooLow() {
        return tall(600, 2100, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .oven(600, OvenHeightTypeEnum.STANDARD)
                .drawers(700, 3);
    }

    /** T4: słupek 450 z piekarnikiem — szerokość w świetle 414 mm. */
    public static TallScenario t4NarrowOven() {
        return tall(450, 2100, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(682, 3);
    }

    /** T5: 600×2200×560 — drzwi 600, mikrofala 473, piekarnik 618, szuflady 509. */
    public static TallScenario t5MicrowaveAndOven() {
        return tall(600, 2200, 560).door(600, FrontTypeEnum.ONE_DOOR, 1)
                .microwave(473)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(509, 2);
    }

    /** T6: 636×2200×560 — dwoje drzwi 600, zmywarka 60 w segmencie 878 (światło 860), szuflady 722. */
    public static TallScenario t6Dishwasher() {
        return tall(636, 2200, 560).door(600, FrontTypeEnum.TWO_DOORS, 1)
                .dishwasher(878, DishwasherTypeEnum.W60)
                .drawers(722, 3);
    }

    /** T7: zmywarka 60 w słupku 600 — szerokość w świetle 564. */
    public static TallScenario t7DishwasherTooNarrow() {
        return tall(600, 2200, 560).door(600, FrontTypeEnum.ONE_DOOR, 1)
                .dishwasher(878, DishwasherTypeEnum.W60)
                .drawers(722, 3);
    }

    /** T9: 600×2200×560 — klapa do góry (GTV) 600 u góry, piekarnik 618, szuflady 982. */
    public static TallScenario t9FlapUpOnTop() {
        return tall(600, 2200, 560).flapUp(600, LiftMechanismTypeEnum.GAS_GTV, 1)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(982, 3);
    }

    /** T10: klapa do góry w środkowym segmencie — niedozwolona (zahacza o front powyżej). */
    public static TallScenario t10FlapUpInMiddle() {
        return tall(600, 2200, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .flapUp(600, LiftMechanismTypeEnum.GAS_GTV, 1)
                .drawers(800, 3);
    }

    /** T13: 600×2200×560 — drzwi 800, klapa w dół 600 w środkowym segmencie, szuflady 800. */
    public static TallScenario t13FlapDownInMiddle() {
        return tall(600, 2200, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .flapDown(600, 1)
                .drawers(800, 3);
    }

    /** Segment drzwi otwieranych w dół (klapa opadająca) — siłowniki dobiera backend. */
    public TallScenario flapDown(int segmentHeight, int shelves) {
        return flapDown(segmentHeight, null, shelves);
    }

    /** Klapa w dół z jawnie podanym podnośnikiem (dozwolony tylko GTV albo brak). */
    public TallScenario flapDown(int segmentHeight, LiftMechanismTypeEnum mechanism, int shelves) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.DOOR)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.DOWNWARDS)
                .liftMechanismType(mechanism)
                .shelfQuantity(shelves));
    }

    /** Segment drzwi otwieranych do góry (klapa) z wybranym podnośnikiem. */
    public TallScenario flapUp(int segmentHeight, LiftMechanismTypeEnum mechanism, int shelves) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.DOOR)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.UPWARDS)
                .liftMechanismType(mechanism)
                .shelfQuantity(shelves));
    }

    public TallScenario door(int segmentHeight, FrontTypeEnum frontType, int shelves) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.DOOR)
                .height(segmentHeight)
                .frontType(frontType)
                .shelfQuantity(shelves));
    }

    public TallScenario drawers(int segmentHeight, int quantity) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.DRAWER)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.DRAWER)
                .drawerRequest(DrawerRequest.builder()
                        .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                        .drawerQuantity(quantity)
                        .drawerBaseHdf(false)
                        .build()));
    }

    public TallScenario openShelf(int segmentHeight, int shelves) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.OPEN_SHELF)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.OPEN)
                .shelfQuantity(shelves));
    }

    public TallScenario oven(int segmentHeight, OvenHeightTypeEnum ovenHeightType) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.OVEN)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.OPEN)
                .shelfQuantity(0)
                .ovenHeightType(ovenHeightType));
    }

    public TallScenario microwave(int segmentHeight) {
        return microwave(segmentHeight, null);
    }

    public TallScenario microwave(int segmentHeight, MicrowaveTypeEnum microwaveType) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.MICROWAVE)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.OPEN)
                .shelfQuantity(0)
                .microwaveType(microwaveType));
    }

    public TallScenario dishwasher(int segmentHeight, DishwasherTypeEnum dishwasherType) {
        return add(SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.DISHWASHER)
                .height(segmentHeight)
                .frontType(FrontTypeEnum.ONE_DOOR)
                .shelfQuantity(0)
                .dishwasherType(dishwasherType));
    }

    /** Request słupka z materiałami domyślnymi testów (korpus wiórowa 18, front MDF 18). */
    public CabinetRequest request() {
        return CabinetRequest.builder()
                .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                .width(width)
                .height(height)
                .depth(depth)
                .shelfQuantity(0)
                .segments(new ArrayList<>(segments))
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    public List<SegmentRequest> segments() {
        return List.copyOf(segments);
    }

    private TallScenario add(SegmentRequest.SegmentRequestBuilder segment) {
        segments.add(segment.orderIndex(segments.size()).build());
        return this;
    }
}
