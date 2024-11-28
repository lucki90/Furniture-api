package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum FrontTypeEnum {
    OPEN("Otwarta"),
    ONE_FRONT("Jeden front"),
    TWO_FRONTS("Dwa fronty"),
    DRAWER("Szuflady");
    //TODO tutaj dodac strategie zaleznie od enuma
    private final String name;

}
