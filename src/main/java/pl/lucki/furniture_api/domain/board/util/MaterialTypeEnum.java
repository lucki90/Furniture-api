package pl.lucki.furniture_api.domain.board.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public enum MaterialTypeEnum {
    /**
     * PŁYTA_WIÓROWA
     */
    CHIPBOARD(new BigDecimal("0.7")),
    /**
     * MDF
     */
    MDF(new BigDecimal("0.9")),
    /**
     * SKLEJKA
     */
    PLYWOOD(new BigDecimal("0.45")),
    /**
     * PŁYTA_STOLARSKA
     */
    CARPENTER_BOARD(new BigDecimal("0.45")),
    /**
     * DREWNO_MIEKKIE_ŚWIERK
     */
    SOFTWOOD(new BigDecimal("0.5")),
    /**
     * DREWNO_TWARDE_BUK
     */
    HARDWOOD(new BigDecimal("0.8")),
    /**
     * PLYTA_PILŚNIOWA_TWARDA
     */
    FIBERBOARD(new BigDecimal("1.0")),
    /**
     * TWORZYWO_SZTUCZNE
     */
    PLASTIC(new BigDecimal("1.5")),
    /**
     * SZKŁO
     */
    GLASS(new BigDecimal("2.6")),
    /**
     * ALUMINIUM
     */
    ALUMINIUM(new BigDecimal("2.7")),
    /**
     * HDF
     */
    HDF(new BigDecimal("0.8"));
    /**
     * kg/dm3
     */
    private final BigDecimal density;

    public static BigDecimal getDensityByName(final MaterialTypeEnum type) {
        for (MaterialTypeEnum value : MaterialTypeEnum.values()) {
            if (value == type) {
                return value.getDensity();
            }
        }
        return CHIPBOARD.getDensity();
    }

}
