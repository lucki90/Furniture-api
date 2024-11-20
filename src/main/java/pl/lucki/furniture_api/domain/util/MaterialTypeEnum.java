package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public enum MaterialTypeEnum {
    //TODO docelowo tlumaczenia do bazy danych
    CHIPBOARD("PŁYTA_WIÓROWA", new BigDecimal("0.7")),
    MDF("MDF", new BigDecimal("0.9")),
    PLYWOOD("SKLEJKA", new BigDecimal("0.45")),
    CARPENTER_BOARD("PŁYTA_STOLARSKA", new BigDecimal("0.45")),
    SOFTWOOD("DREWNO_MIEKKIE_ŚWIERK", new BigDecimal("0.5")),
    HARDWOOD("DREWNO_TWARDE_BUK", new BigDecimal("0.8")),
    FIBERBOARD("PLYTA_PILŚNIOWA_TWARDA", new BigDecimal("1.0")),
    PLASTIC("TWORZYWO_SZTUCZNE", new BigDecimal("1.5")),
    GLASS("SZKŁO", new BigDecimal("2.6")),
    ALUMINIUM("ALUMINIUM", new BigDecimal("2.7"));

    private final String name;
    private final BigDecimal density;// kg/dm3

    public static BigDecimal getDensityByName(final MaterialTypeEnum type) {
        for (MaterialTypeEnum value : MaterialTypeEnum.values()) {
            if (value == type) {
                return value.getDensity();
            }
        }
        return CHIPBOARD.getDensity();
    }

}
