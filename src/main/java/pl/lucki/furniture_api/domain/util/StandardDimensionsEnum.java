package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
public enum StandardDimensionsEnum {//wartosci w cm
    STANDARD_BOARD_THICKNESS(new BigDecimal("1.8")),
    FRONT_SHIFT(new BigDecimal("2")),
    OKLEINA(new BigDecimal("0.05")), //pytanie czy zaokrąglac w gore czy w dol
    SPACE_BETWEEN_SIDE_AND_FRONT(new BigDecimal("0.3")),
    SPACE_BETWEEN_TWO_FRONTS(new BigDecimal("0.2")),
    WCIECIE_POLKA_SZEROKOSC(new BigDecimal("0.1")),// bo zawsze z dwóch stron
    WCIECIE_POLKA_GLEBOKOSC(new BigDecimal("0.2"));


    @Getter
    private final BigDecimal distance;


}
