package pl.lucki.furniture_api.domain.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.OKLEINA;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.STANDARD_BOARD_THICKNESS;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.WCIECIE_POLKA_GLEBOKOSC;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.WCIECIE_POLKA_SZEROKOSC;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardCalculator {
    //bok // szerokosc lub glebokosc
    public static BigDecimal calcSide(BigDecimal wymiarZewnetrzny, int ileOkleinProstopadleDoBoku) {
        return wymiarZewnetrzny.subtract(OKLEINA.getDistance()
                .multiply(BigDecimal.valueOf(ileOkleinProstopadleDoBoku)));
    }

    //wieniec -szerokosc - 2 * 1.8 - (l.oklein * 0.05)
    public static BigDecimal calcWreathWidth(BigDecimal wymiarZewnetrzny, int ileOkleinProstopadleDoBoku) {
        return wymiarZewnetrzny.subtract(STANDARD_BOARD_THICKNESS.getDistance().multiply(BigDecimal.valueOf(2)))
                .subtract(BigDecimal.valueOf(ileOkleinProstopadleDoBoku).multiply(OKLEINA.getDistance()));
    }

    //wieniec - glebokosc - (l.oklein * 0.05)
    public static BigDecimal calcWreathDepth(BigDecimal wymiarZewnetrzny, int ileOkleinProstopadleDoBoku) {
        return wymiarZewnetrzny.subtract(OKLEINA.getDistance()
                .multiply(BigDecimal.valueOf(ileOkleinProstopadleDoBoku)));
    }

    //szerokosc - 2 * 1.8 - (l.oklein * 0.05)-0.1
    public static BigDecimal calcInternalShelfWidth(BigDecimal zewSzerokosc, int ileOkleinProstopadleDoBoku) {
        return calcWreathWidth(zewSzerokosc, ileOkleinProstopadleDoBoku)
                .subtract(WCIECIE_POLKA_SZEROKOSC.getDistance());
    }

    public static BigDecimal calcInternalShelfDepth(BigDecimal zewGlebokosc, int ileOkleinProstopadleDoBoku) {
        return calcWreathDepth(zewGlebokosc, ileOkleinProstopadleDoBoku)
                .subtract(WCIECIE_POLKA_GLEBOKOSC.getDistance())
                .subtract(FRONT_SHIFT.getDistance());
    }

    public static BigDecimal calcInternalFrontHeight(BigDecimal zewWysokosc, int ileOkleinProstopadleDoBoku) {
        return zewWysokosc
                .subtract(BigDecimal.valueOf(2).multiply(STANDARD_BOARD_THICKNESS.getDistance()))
                .subtract(BigDecimal.valueOf(2).multiply(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance()))
                .subtract(BigDecimal.valueOf(ileOkleinProstopadleDoBoku).multiply(OKLEINA.getDistance()));
    }

    public static BigDecimal calcInternalSingleFrontWidth(BigDecimal zewSzerokosc, int ileOkleinProstopadleDoBoku) {
        return zewSzerokosc
                .subtract(BigDecimal.valueOf(2).multiply(STANDARD_BOARD_THICKNESS.getDistance()))
                .subtract(BigDecimal.valueOf(2).multiply(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance()))
                .subtract(BigDecimal.valueOf(ileOkleinProstopadleDoBoku).multiply(OKLEINA.getDistance()));
    }

    public static BigDecimal calcInternalDoubleFrontWidth(BigDecimal zewSzerokosc, int ileOkleinProstopadleDoBoku) {
        return zewSzerokosc
                .subtract(STANDARD_BOARD_THICKNESS.getDistance().multiply(BigDecimal.valueOf(2)))
                .divide(BigDecimal.valueOf(2), RoundingMode.HALF_DOWN)
                .subtract(SPACE_BETWEEN_SIDE_AND_FRONT.getDistance())
                .subtract(SPACE_BETWEEN_TWO_FRONTS.getDistance().divide(BigDecimal.valueOf(2), RoundingMode.HALF_DOWN))
                .subtract(BigDecimal.valueOf(ileOkleinProstopadleDoBoku).multiply(OKLEINA.getDistance()));
    }

}
