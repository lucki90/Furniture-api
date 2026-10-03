package pl.lucki.furniture_api.kitchen.domain.cabinet.tall;

import java.util.Optional;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DishwasherTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.MicrowaveTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;

/**
 * Wymagane światło wnęki AGD w segmencie słupka — jedyne miejsce tych wartości (plan {@code _docs/plan-slupek.md}).
 * Segment bez zapisanego typu sprzętu (projekty sprzed pola) dostaje typ domyślny: piekarnik standardowy, mikrofala
 * 38 cm, zmywarka 60 cm.
 *
 * @param applianceType      typ sprzętu w komunikatach (np. {@code STANDARD}, {@code M45}, {@code W60})
 * @param minOpeningHeightMm minimalne światło wnęki w pionie
 * @param maxOpeningHeightMm maksymalne światło wnęki w pionie albo {@code null} (bez górnej granicy)
 * @param minOpeningWidthMm  minimalne światło wnęki w poziomie
 * @param maxOpeningWidthMm  maksymalne światło wnęki w poziomie albo {@code null}
 */
public record ApplianceNicheSpec(String applianceType, int minOpeningHeightMm, Integer maxOpeningHeightMm,
                                 int minOpeningWidthMm, Integer maxOpeningWidthMm) {

    /** Szerokość w świetle dla sprzętu do zabudowy 60 cm (piekarnik, mikrofala). */
    static final int BUILT_IN_60_MIN_OPENING_WIDTH_MM = 560;
    static final int MICROWAVE_38_MIN_OPENING_HEIGHT_MM = 380;
    static final int MICROWAVE_45_MIN_OPENING_HEIGHT_MM = 455;
    /** Zmywarka do pełnej zabudowy: wnęka 815–875 mm, szerokość 450–460 albo 600–610 mm. */
    static final int DISHWASHER_MIN_OPENING_HEIGHT_MM = 815;
    static final int DISHWASHER_MAX_OPENING_HEIGHT_MM = 875;
    static final int DISHWASHER_WIDTH_TOLERANCE_MM = 10;

    /**
     * Specyfikacja wnęki dla segmentu AGD; pusta dla segmentów bez sprzętu.
     */
    public static Optional<ApplianceNicheSpec> forSegment(SegmentRequest segment) {
        if (segment == null || segment.getSegmentType() == null) {
            return Optional.empty();
        }
        return switch (segment.getSegmentType()) {
            case OVEN -> Optional.of(oven(segment.getOvenHeightType()));
            case MICROWAVE -> Optional.of(microwave(segment.getMicrowaveType()));
            case DISHWASHER -> Optional.of(dishwasher(segment.getDishwasherType()));
            default -> Optional.empty();
        };
    }

    private static ApplianceNicheSpec oven(OvenHeightTypeEnum ovenHeightType) {
        OvenHeightTypeEnum type = ovenHeightType != null ? ovenHeightType : OvenHeightTypeEnum.STANDARD;
        int minHeight = type == OvenHeightTypeEnum.COMPACT
                ? OvenCabinetCalcFormula.OVEN_SLOT_COMPACT_MM
                : OvenCabinetCalcFormula.OVEN_SLOT_STANDARD_MM;
        return new ApplianceNicheSpec(type.name(), minHeight, null, BUILT_IN_60_MIN_OPENING_WIDTH_MM, null);
    }

    private static ApplianceNicheSpec microwave(MicrowaveTypeEnum microwaveType) {
        MicrowaveTypeEnum type = microwaveType != null ? microwaveType : MicrowaveTypeEnum.M38;
        int minHeight = type == MicrowaveTypeEnum.M45
                ? MICROWAVE_45_MIN_OPENING_HEIGHT_MM
                : MICROWAVE_38_MIN_OPENING_HEIGHT_MM;
        return new ApplianceNicheSpec(type.name(), minHeight, null, BUILT_IN_60_MIN_OPENING_WIDTH_MM, null);
    }

    private static ApplianceNicheSpec dishwasher(DishwasherTypeEnum dishwasherType) {
        DishwasherTypeEnum type = dishwasherType != null ? dishwasherType : DishwasherTypeEnum.W60;
        int nominalWidth = type == DishwasherTypeEnum.W45 ? 450 : 600;
        return new ApplianceNicheSpec(type.name(), DISHWASHER_MIN_OPENING_HEIGHT_MM, DISHWASHER_MAX_OPENING_HEIGHT_MM,
                nominalWidth, nominalWidth + DISHWASHER_WIDTH_TOLERANCE_MM);
    }
}
