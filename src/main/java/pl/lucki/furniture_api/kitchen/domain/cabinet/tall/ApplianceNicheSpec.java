package pl.lucki.furniture_api.kitchen.domain.cabinet.tall;

import java.util.Optional;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.cabinet.MicrowaveTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;

/**
 * Wymagane światło wnęki AGD w segmencie słupka — jedyne miejsce tych wartości (plan {@code _docs/plan-slupek.md}).
 * Segment bez zapisanego typu sprzętu (projekty sprzed pola) dostaje typ domyślny: piekarnik standardowy, mikrofala
 * 38 cm.
 *
 * @param applianceType     typ sprzętu w komunikatach (np. {@code STANDARD}, {@code M45})
 * @param minOpeningHeightMm minimalne światło wnęki w pionie
 * @param minOpeningWidthMm  minimalne światło wnęki w poziomie
 */
public record ApplianceNicheSpec(String applianceType, int minOpeningHeightMm, int minOpeningWidthMm) {

    /** Szerokość w świetle dla sprzętu do zabudowy 60 cm (piekarnik, mikrofala). */
    static final int BUILT_IN_60_MIN_OPENING_WIDTH_MM = 560;
    static final int MICROWAVE_38_MIN_OPENING_HEIGHT_MM = 380;
    static final int MICROWAVE_45_MIN_OPENING_HEIGHT_MM = 455;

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
            default -> Optional.empty();
        };
    }

    private static ApplianceNicheSpec oven(OvenHeightTypeEnum ovenHeightType) {
        OvenHeightTypeEnum type = ovenHeightType != null ? ovenHeightType : OvenHeightTypeEnum.STANDARD;
        int minHeight = type == OvenHeightTypeEnum.COMPACT
                ? OvenCabinetCalcFormula.OVEN_SLOT_COMPACT_MM
                : OvenCabinetCalcFormula.OVEN_SLOT_STANDARD_MM;
        return new ApplianceNicheSpec(type.name(), minHeight, BUILT_IN_60_MIN_OPENING_WIDTH_MM);
    }

    private static ApplianceNicheSpec microwave(MicrowaveTypeEnum microwaveType) {
        MicrowaveTypeEnum type = microwaveType != null ? microwaveType : MicrowaveTypeEnum.M38;
        int minHeight = type == MicrowaveTypeEnum.M45
                ? MICROWAVE_45_MIN_OPENING_HEIGHT_MM
                : MICROWAVE_38_MIN_OPENING_HEIGHT_MM;
        return new ApplianceNicheSpec(type.name(), minHeight, BUILT_IN_60_MIN_OPENING_WIDTH_MM);
    }
}
