package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum BoardNameEnum {
    SIDE_NAME("Płyta boczna"),
    WREATH_NAME("Wieniec"),
    FRONT_NAME("Front"),
    SHELF_NAME("Półka");
    @Getter
    private final String name;


}
