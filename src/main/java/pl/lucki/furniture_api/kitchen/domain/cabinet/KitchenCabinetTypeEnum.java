package pl.lucki.furniture_api.kitchen.domain.cabinet;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseCargoKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseCooktopKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseDishwasherFreestandingKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseDishwasherKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseFridgeFreestandingKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseFridgeKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOpenKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOvenFreestandingKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOvenKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseSinkKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseWithDrawersKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.CornerCabinetKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.KitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.PantryPassageKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.TallCabinetKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperCascadeKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperDrainerKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperHoodKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperLiftUpKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperOneDoorKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperOpenShelfKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.UpperTwoDoorsKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseCargoKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseCooktopKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseDishwasherFreestandingKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseDishwasherKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseFridgeFreestandingKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseFridgeKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOpenKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOvenFreestandingKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseOvenKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseSinkKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseTwoDoorsKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.BaseWithDrawersKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.CornerCabinetKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.KitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.PantryPassageKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.TallCabinetKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperCascadeKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperDrainerKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperHoodKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperLiftUpKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperOneDoorKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperOpenShelfKitchenCabinetValidator;
import pl.lucki.furniture_api.kitchen.domain.cabinet.validator.UpperTwoDoorsKitchenCabinetValidator;

@AllArgsConstructor
@Getter
public enum KitchenCabinetTypeEnum {
    BASE_ONE_DOOR(new BaseOneDoorKitchenCabinetPreparer(), new BaseOneDoorKitchenCabinetValidator()),
    BASE_TWO_DOOR(new BaseTwoDoorsKitchenCabinetPreparer(), new BaseTwoDoorsKitchenCabinetValidator()),
    BASE_OPEN(new BaseOpenKitchenCabinetPreparer(), new BaseOpenKitchenCabinetValidator()),
    BASE_WITH_DRAWERS(new BaseWithDrawersKitchenCabinetPreparer(), new BaseWithDrawersKitchenCabinetValidator()),
    BASE_CARGO(new BaseCargoKitchenCabinetPreparer(), new BaseCargoKitchenCabinetValidator()),
    BASE_SINK(new BaseSinkKitchenCabinetPreparer(), new BaseSinkKitchenCabinetValidator()),
    BASE_COOKTOP(new BaseCooktopKitchenCabinetPreparer(), new BaseCooktopKitchenCabinetValidator()),
    BASE_DISHWASHER(new BaseDishwasherKitchenCabinetPreparer(), new BaseDishwasherKitchenCabinetValidator()),
    BASE_DISHWASHER_FREESTANDING(new BaseDishwasherFreestandingKitchenCabinetPreparer(),
            new BaseDishwasherFreestandingKitchenCabinetValidator()),
    BASE_OVEN(new BaseOvenKitchenCabinetPreparer(), new BaseOvenKitchenCabinetValidator()),
    BASE_OVEN_FREESTANDING(new BaseOvenFreestandingKitchenCabinetPreparer(),
            new BaseOvenFreestandingKitchenCabinetValidator()),
    BASE_FRIDGE(new BaseFridgeKitchenCabinetPreparer(), new BaseFridgeKitchenCabinetValidator()),
    BASE_FRIDGE_FREESTANDING(new BaseFridgeFreestandingKitchenCabinetPreparer(),
            new BaseFridgeFreestandingKitchenCabinetValidator()),
    TALL_CABINET(new TallCabinetKitchenCabinetPreparer(), new TallCabinetKitchenCabinetValidator()),
    PANTRY_PASSAGE(new PantryPassageKitchenCabinetPreparer(), new PantryPassageKitchenCabinetValidator()),
    CORNER_CABINET(new CornerCabinetKitchenCabinetPreparer(), new CornerCabinetKitchenCabinetValidator()),
    UPPER_ONE_DOOR(new UpperOneDoorKitchenCabinetPreparer(), new UpperOneDoorKitchenCabinetValidator()),
    UPPER_LIFT_UP(new UpperLiftUpKitchenCabinetPreparer(), new UpperLiftUpKitchenCabinetValidator()),
    UPPER_TWO_DOOR(new UpperTwoDoorsKitchenCabinetPreparer(), new UpperTwoDoorsKitchenCabinetValidator()),
    UPPER_OPEN_SHELF(new UpperOpenShelfKitchenCabinetPreparer(), new UpperOpenShelfKitchenCabinetValidator()),
    UPPER_CASCADE(new UpperCascadeKitchenCabinetPreparer(), new UpperCascadeKitchenCabinetValidator()),
    UPPER_HOOD(new UpperHoodKitchenCabinetPreparer(), new UpperHoodKitchenCabinetValidator()),
    UPPER_DRAINER(new UpperDrainerKitchenCabinetPreparer(), new UpperDrainerKitchenCabinetValidator());

    private final KitchenCabinetPreparer preparer;
    private final KitchenCabinetValidator validator;

    /**
     * Sprawdza czy typ szafki jest szafką wiszącą (górną). Szafki wiszące montowane są na ścianie powyżej ciągu
     * dolnego.
     */
    public boolean isUpperCabinet() {
        return this.name().startsWith("UPPER_");
    }

    /**
     * Sprawdza czy typ szafki jest szafką dolną (stojącą na podłodze). Obejmuje szafki dolne i narożne (ale nie
     * słupki).
     */
    public boolean isBaseCabinet() {
        return this.name().startsWith("BASE_") || this == CORNER_CABINET;
    }

    /**
     * Sprawdza czy typ szafki jest słupkiem (pełna wysokość).
     */
    public boolean isTallCabinet() {
        return this == TALL_CABINET;
    }

    /**
     * Sprawdza czy szafka jest pełnowysokową kotwicą dla szafek wiszących (UPPER nad nią).
     *
     * <p>Dotyczy typów w strefie FULL, które siedzą na cokole i mogą mieć nad sobą szafkę wiszącą:
     * <ul>
     *   <li>{@link #TALL_CABINET} — słupek od podłogi do sufitu</li>
     *   <li>{@link #BASE_FRIDGE} — lodówka w zabudowie (pełna wysokość, FULL zone)</li>
     * </ul>
     * Nie obejmuje {@link #BASE_FRIDGE_FREESTANDING} — strefa BOTTOM, nie jest kotwicą.
     * </p>
     *
     * <p>Spójne z frontendem: {@code isFullHeightAnchor()} w kitchen-state.model.ts.</p>
     */
    public boolean isFullHeightAnchor() {
        return this == TALL_CABINET || this == BASE_FRIDGE || this == PANTRY_PASSAGE;
    }

    /**
     * Sprawdza czy szafka wymaga cokołu (stoi na podłodze). Wolnostojące urządzenia (piekarnik wolnostojący) mają
     * własną podstawę — nie wymagają listwy cokołowej.
     */
    public boolean requiresPlinth() {
        if (this == BASE_OVEN_FREESTANDING || this == BASE_FRIDGE_FREESTANDING || this == PANTRY_PASSAGE) {
            return false; // wolnostojące AGD mają własną podstawę
        }
        return isBaseCabinet() || isTallCabinet();
    }

    /**
     * Sprawdza czy szafka jest przykryta blatem. Wolnostojące urządzenia nie mają blatu — stoją jako wolnostojące AGD.
     * Szafka na lodówkę (BASE_FRIDGE) to słupek — nie ma blatu roboczego.
     */
    public boolean requiresCountertop() {
        if (this == BASE_OVEN_FREESTANDING
                || this == BASE_FRIDGE_FREESTANDING
                || this == BASE_FRIDGE
                || this == PANTRY_PASSAGE) {
            return false; // wolnostojące AGD i lodówka w zabudowie (słupek) bez blatu
        }
        return isBaseCabinet();
    }

    /**
     * Sprawdza czy szafka jest wolnostojącym AGD (zmywarka/piekarnik/lodówka wolnostojąca).
     *
     * <p>Wolnostojące AGD charakteryzują się:
     * <ul>
     *   <li>0 obliczanych płyt (tylko wizualizacja — srebrny prostokąt w SVG)</li>
     *   <li>brakiem komponentów cokołowych (klamry, listwy)</li>
     *   <li>brakiem blendy bocznej (obudowy)</li>
     * </ul>
     */
    public boolean isFreestandingAppliance() {
        return this == BASE_DISHWASHER_FREESTANDING
                || this == BASE_OVEN_FREESTANDING
                || this == BASE_FRIDGE_FREESTANDING;
    }

    /**
     * Sprawdza czy szafka przerywa ciągłość blatu roboczego.
     *
     * <p>Blat jest dzielony przez:
     * <ul>
     *   <li>{@link #TALL_CABINET} — słupek od podłogi do sufitu (strefa FULL)</li>
     *   <li>{@link #BASE_FRIDGE} — lodówka w zabudowie (strefa FULL, {@code requiresCountertop()=false})</li>
     *   <li>{@link #BASE_FRIDGE_FREESTANDING} — lodówka wolnostojąca stojąca między szafkami dolnymi</li>
     * </ul>
     */
    public boolean interruptsCountertop() {
        return this == TALL_CABINET
                || this == BASE_FRIDGE
                || this == PANTRY_PASSAGE
                || this == BASE_FRIDGE_FREESTANDING;
    }

    /**
     * Zwraca przyjazną dla klienta nazwę typu szafki po polsku. Używana na liście szafek w ofercie PDF.
     */
    public String getClientDisplayName() {
        return switch (this) {
            case BASE_ONE_DOOR -> "Szafka dolna 1-drzwiowa";
            case BASE_TWO_DOOR -> "Szafka dolna 2-drzwiowa";
            case BASE_OPEN -> "Szafka dolna otwarta";
            case BASE_WITH_DRAWERS -> "Szafka dolna z szufladami";
            case BASE_CARGO -> "Szafka cargo";
            case BASE_SINK -> "Szafka pod zlew";
            case BASE_COOKTOP -> "Szafka pod płytę grzewczą";
            case BASE_DISHWASHER -> "Zmywarka w zabudowie";
            case BASE_DISHWASHER_FREESTANDING -> "Zmywarka wolnostojąca";
            case BASE_OVEN -> "Szafka na piekarnik";
            case BASE_OVEN_FREESTANDING -> "Piekarnik wolnostojący";
            case BASE_FRIDGE -> "Lodówka w zabudowie";
            case BASE_FRIDGE_FREESTANDING -> "Lodówka wolnostojąca";
            case TALL_CABINET -> "Szafka słupkowa";
            case PANTRY_PASSAGE -> "Przejście do spiżarni";
            case CORNER_CABINET -> "Szafka narożna";
            case UPPER_ONE_DOOR -> "Szafka wisząca 1-drzwiowa";
            case UPPER_LIFT_UP -> "Szafka wisząca z klapą do góry";
            case UPPER_TWO_DOOR -> "Szafka wisząca 2-drzwiowa";
            case UPPER_OPEN_SHELF -> "Szafka wisząca otwarta";
            case UPPER_CASCADE -> "Szafka wisząca kaskadowa";
            case UPPER_HOOD -> "Szafka na okap";
            case UPPER_DRAINER -> "Ociekacz";
        };
    }
}
