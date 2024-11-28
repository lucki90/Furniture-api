package pl.lucki.furniture_api.domain.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BoardNameEnum {
    SIDE_NAME("Płyta boczna"),
    WREATH_NAME("Wieniec"),
    FRONT_NAME("Front"),
    FRONT_DRAWER_NAME("Front szuflady"),
    BASE_DRAWER_NAME("Podstawa szuflady"),
    BACK_DRAWER_NAME("Tył szuflady"),
    SHELF_NAME("Półka"),
    HDF_NAME("Plecki HDF");

    private final String name;

}
